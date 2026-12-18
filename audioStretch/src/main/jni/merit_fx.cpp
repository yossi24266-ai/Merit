// Merit's sound effects: reverb rooms, 8D spin, bass boost, karaoke vocal cut and beat-synced remix drums.
//
// One effect chain processes interleaved 16-bit PCM in place. A live beat tracker follows the song's tempo
// so remix drums land on the beat; its tempo estimate is also exposed for DJ-style transitions.

#include <jni.h>

#include <algorithm>
#include <array>
#include <cmath>
#include <cstdint>
#include <cstring>
#include <random>
#include <vector>

namespace {

constexpr float kPi = 3.14159265358979f;

// Parameter slots shared with Kotlin (MeritFxNative.Param).
enum Param {
    REVERB_MIX = 0,
    REVERB_SIZE,
    REVERB_DAMP,
    REVERB_PREDELAY_MS,
    LOWPASS_HZ,
    HIGHPASS_HZ,
    DRIVE,
    WIDTH,
    SPIN,
    SPIN_SECONDS,
    BASS_DB,
    VOCAL_CUT,
    REMIX,
    DRUM_LEVEL,
    NOISE,
    PARAM_COUNT,
};

enum Remix { REMIX_NONE = 0, REMIX_JERSEY = 1, REMIX_PHONK = 2 };

struct Biquad {
    float b0 = 1, b1 = 0, b2 = 0, a1 = 0, a2 = 0;
    float z1 = 0, z2 = 0;

    inline float run(float x) {
        float y = b0 * x + z1;
        z1 = b1 * x - a1 * y + z2;
        z2 = b2 * x - a2 * y;
        return y;
    }

    void reset() { z1 = z2 = 0; }

    void set(float nb0, float nb1, float nb2, float a0, float na1, float na2) {
        b0 = nb0 / a0;
        b1 = nb1 / a0;
        b2 = nb2 / a0;
        a1 = na1 / a0;
        a2 = na2 / a0;
    }

    void lowpass(float rate, float hz, float q = 0.7071f) {
        const float w = 2 * kPi * std::min(hz, rate * 0.45f) / rate, c = std::cos(w), a = std::sin(w) / (2 * q);
        set((1 - c) / 2, 1 - c, (1 - c) / 2, 1 + a, -2 * c, 1 - a);
    }

    void highpass(float rate, float hz, float q = 0.7071f) {
        const float w = 2 * kPi * std::min(hz, rate * 0.45f) / rate, c = std::cos(w), a = std::sin(w) / (2 * q);
        set((1 + c) / 2, -(1 + c), (1 + c) / 2, 1 + a, -2 * c, 1 - a);
    }

    void bandpass(float rate, float hz, float q) {
        const float w = 2 * kPi * hz / rate, c = std::cos(w), a = std::sin(w) / (2 * q);
        set(a, 0, -a, 1 + a, -2 * c, 1 - a);
    }

    void lowShelf(float rate, float hz, float db) {
        const float A = std::pow(10.0f, db / 40), w = 2 * kPi * hz / rate, c = std::cos(w), s = std::sin(w);
        const float alpha = s / 2 * std::sqrt(2.0f), sa = 2 * std::sqrt(A) * alpha;
        set(A * ((A + 1) - (A - 1) * c + sa), 2 * A * ((A - 1) - (A + 1) * c), A * ((A + 1) - (A - 1) * c - sa), (A + 1) + (A - 1) * c + sa,
            -2 * ((A - 1) + (A + 1) * c), (A + 1) + (A - 1) * c - sa);
    }
};

// Freeverb: parallel damped combs into series allpasses, with a second channel detuned for width.
class Reverb {
public:
    void init(float rate) {
        const float scale = rate / 44100.0f;
        static const int combTunings[8] = {1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617};
        static const int allpassTunings[4] = {556, 441, 341, 225};
        for (int ch = 0; ch < 2; ++ch) {
            const int spread = ch == 0 ? 0 : 23;
            for (int i = 0; i < 8; ++i) combs_[ch][i].assign(static_cast<size_t>((combTunings[i] + spread) * scale), 0.0f);
            for (int i = 0; i < 4; ++i) allpasses_[ch][i].assign(static_cast<size_t>((allpassTunings[i] + spread) * scale), 0.0f);
        }
        predelay_.assign(static_cast<size_t>(rate * 0.25f) + 1, 0.0f);
        rate_ = rate;
        clear();
    }

    void clear() {
        for (auto& ch : combs_)
            for (auto& c : ch) std::fill(c.begin(), c.end(), 0.0f);
        for (auto& ch : allpasses_)
            for (auto& a : ch) std::fill(a.begin(), a.end(), 0.0f);
        std::fill(predelay_.begin(), predelay_.end(), 0.0f);
        combPos_.fill({});
        combStore_.fill({});
        allpassPos_.fill({});
        preWrite_ = 0;
    }

    void configure(float size, float damp, float predelayMs) {
        feedback_ = 0.7f + 0.28f * std::clamp(size, 0.0f, 1.0f);
        damp_ = 0.05f + 0.6f * std::clamp(damp, 0.0f, 1.0f);
        preDelay_ = std::clamp(static_cast<int>(predelayMs * rate_ / 1000.0f), 0, static_cast<int>(predelay_.size()) - 1);
    }

    // Mono send in, stereo wet out.
    inline void run(float in, float& outL, float& outR) {
        predelay_[preWrite_] = in;
        int read = preWrite_ - preDelay_;
        if (read < 0) read += static_cast<int>(predelay_.size());
        preWrite_ = (preWrite_ + 1) % static_cast<int>(predelay_.size());
        const float x = predelay_[read] * 0.015f;
        float out[2];
        for (int ch = 0; ch < 2; ++ch) {
            float acc = 0;
            for (int i = 0; i < 8; ++i) {
                auto& buf = combs_[ch][i];
                int& pos = combPos_[ch][i];
                const float y = buf[pos];
                combStore_[ch][i] = y * (1 - damp_) + combStore_[ch][i] * damp_;
                buf[pos] = x + combStore_[ch][i] * feedback_;
                if (++pos >= static_cast<int>(buf.size())) pos = 0;
                acc += y;
            }
            for (int i = 0; i < 4; ++i) {
                auto& buf = allpasses_[ch][i];
                int& pos = allpassPos_[ch][i];
                const float b = buf[pos];
                buf[pos] = acc + b * 0.5f;
                acc = b - acc;
                if (++pos >= static_cast<int>(buf.size())) pos = 0;
            }
            out[ch] = acc;
        }
        outL = out[0];
        outR = out[1];
    }

private:
    std::array<std::array<std::vector<float>, 8>, 2> combs_;
    std::array<std::array<std::vector<float>, 4>, 2> allpasses_;
    std::array<std::array<int, 8>, 2> combPos_{};
    std::array<std::array<float, 8>, 2> combStore_{};
    std::array<std::array<int, 4>, 2> allpassPos_{};
    std::vector<float> predelay_;
    int preWrite_ = 0, preDelay_ = 0;
    float feedback_ = 0.84f, damp_ = 0.2f, rate_ = 44100;
};

// Follows the beat from an onset envelope: autocorrelation finds the tempo, comb matching finds the phase,
// and a gently corrected clock predicts the next beats.
class BeatTracker {
public:
    void init(float rate) {
        rate_ = rate;
        hop_ = std::max(1, static_cast<int>(rate / 100));
        onset_.assign(kHistory, 0.0f);
        low_.lowpass(rate, 150);
        high_.highpass(rate, 2000);
        reset();
    }

    void reset() {
        std::fill(onset_.begin(), onset_.end(), 0.0f);
        write_ = filled_ = hopCount_ = 0;
        accLow_ = accHigh_ = 0;
        prevLow_ = prevHigh_ = 0;
        sampleClock_ = 0;
        nextBeat_ = -1;
        period_ = 0;
        confidence_ = 0;
        low_.reset();
        high_.reset();
    }

    // Feeds one mono sample; returns true when a new estimate was made.
    inline void push(float x) {
        const float l = low_.run(x), h = high_.run(x);
        accLow_ += l * l;
        accHigh_ += h * h;
        ++sampleClock_;
        if (++hopCount_ < hop_) return;
        hopCount_ = 0;
        const float el = std::log(1e-6f + accLow_ / hop_), eh = std::log(1e-6f + accHigh_ / hop_);
        const float onset = std::max(0.0f, el - prevLow_) * 1.4f + std::max(0.0f, eh - prevHigh_);
        prevLow_ = el;
        prevHigh_ = eh;
        accLow_ = accHigh_ = 0;
        onset_[write_] = onset;
        write_ = (write_ + 1) % kHistory;
        filled_ = std::min(filled_ + 1, kHistory);
        if (++sinceEstimate_ >= 50 && filled_ >= 400) {
            sinceEstimate_ = 0;
            estimate();
        }
    }

    // Sample index (in this tracker's clock) of the next predicted beat, or -1 when unsure.
    long long nextBeat() const { return confidence_ > 0.25f ? nextBeat_ : -1; }
    double period() const { return period_; }
    long long clock() const { return sampleClock_; }
    float confidence() const { return confidence_; }

    void advanceBeat() {
        if (period_ > 0) nextBeat_ += static_cast<long long>(std::llround(period_));
    }

    float bpm() const { return period_ > 0 && confidence_ > 0.25f ? static_cast<float>(60.0 * rate_ / period_) : 0.0f; }

private:
    static constexpr int kHistory = 800;  // 8 seconds of onset frames

    float at(int ago) const { return onset_[(write_ - 1 - ago + 2 * kHistory) % kHistory]; }

    void estimate() {
        const int n = filled_;
        std::vector<float> o(n);
        float mean = 0;
        for (int i = 0; i < n; ++i) mean += (o[n - 1 - i] = at(i));
        mean /= n;
        for (auto& v : o) v = std::max(0.0f, v - mean);
        // Tempo: autocorrelation over 70..180 BPM, biased toward ~120 BPM like listeners tap.
        const int minLag = static_cast<int>(6000.0f / 180), maxLag = static_cast<int>(6000.0f / 70);
        std::vector<float> ac(maxLag + 2, 0.0f);
        float energy = 1e-9f;
        for (int i = 0; i < n; ++i) energy += o[i] * o[i];
        for (int lag = minLag - 1; lag <= maxLag + 1; ++lag) {
            float s = 0;
            for (int i = lag; i < n; ++i) s += o[i] * o[i - lag];
            ac[lag] = s / energy;
        }
        int best = 0;
        float bestScore = 0;
        for (int lag = minLag; lag <= maxLag; ++lag) {
            const float bpm = 6000.0f / lag;
            const float prior = std::exp(-0.5f * std::pow(std::log2(bpm / 120.0f) / 0.9f, 2.0f));
            // Reward lags whose double also correlates (true beat periods repeat).
            const float twice = 2 * lag <= maxLag + 1 ? ac[2 * lag] : 0.0f;
            const float score = (ac[lag] + 0.5f * twice) * prior;
            if (ac[lag] >= ac[lag - 1] && ac[lag] >= ac[lag + 1] && score > bestScore) {
                bestScore = score;
                best = lag;
            }
        }
        if (best == 0) {
            confidence_ *= 0.5f;
            return;
        }
        // Parabolic refinement for a fractional period.
        const float y0 = ac[best - 1], y1 = ac[best], y2 = ac[best + 1];
        const float denom = y0 - 2 * y1 + y2;
        const float frac = std::fabs(denom) > 1e-9f ? 0.5f * (y0 - y2) / denom : 0.0f;
        const double lagFrames = best + std::clamp(frac, -0.5f, 0.5f);
        // Phase: which offset collects the most onset energy on the beat grid (recent beats weigh more).
        int bestPhase = 0;
        float phaseScore = -1;
        for (int p = 0; p < best; ++p) {
            float s = 0, w = 1;
            for (double t = n - 1 - p; t >= 0; t -= lagFrames, w *= 0.9f) s += w * o[static_cast<int>(t)];
            if (s > phaseScore) {
                phaseScore = s;
                bestPhase = p;
            }
        }
        const float newConfidence = std::clamp(y1 * 2.0f, 0.0f, 1.0f);
        const double newPeriod = lagFrames * hop_;
        // Last onset frame on the grid, in samples; project forward to the first beat after now.
        // The onset envelope trails the true attack by about a hop and a half; compensate so drums land on it.
        const long long lastBeat = sampleClock_ - static_cast<long long>(bestPhase) * hop_ - static_cast<long long>(rate_ * 0.015f);
        long long predicted = lastBeat;
        while (predicted <= sampleClock_) predicted += static_cast<long long>(std::llround(newPeriod));
        // Half and double tempo look alike to autocorrelation; stay in the octave already locked unless the
        // new reading is clearly more confident.
        double candidate = newPeriod;
        if (period_ > 0 && newConfidence < confidence_ * 1.5f) {
            for (double k : {0.5, 2.0}) {
                if (std::fabs(newPeriod * k - period_) / period_ < 0.06) candidate = newPeriod * k;
            }
        }
        if (candidate != newPeriod) {
            predicted = lastBeat;
            while (predicted <= sampleClock_) predicted += static_cast<long long>(std::llround(candidate));
        }
        if (period_ <= 0 || std::fabs(candidate - period_) / period_ > 0.04 || nextBeat_ < sampleClock_) {
            period_ = candidate;
            nextBeat_ = predicted;
        } else {
            period_ = period_ * 0.8 + candidate * 0.2;
            // Nudge the running clock toward the measured grid without jumping.
            double error = static_cast<double>(predicted - nextBeat_);
            while (error > period_ / 2) error -= period_;
            while (error < -period_ / 2) error += period_;
            nextBeat_ += static_cast<long long>(error * 0.25);
        }
        confidence_ = confidence_ * 0.6f + newConfidence * 0.4f;
    }

    float rate_ = 44100;
    int hop_ = 441, hopCount_ = 0, write_ = 0, filled_ = 0, sinceEstimate_ = 0;
    float accLow_ = 0, accHigh_ = 0, prevLow_ = 0, prevHigh_ = 0;
    std::vector<float> onset_;
    Biquad low_, high_;
    long long sampleClock_ = 0, nextBeat_ = -1;
    double period_ = 0;
    float confidence_ = 0;
};

// Synthesised drum voices, so remixes need no sample files.
struct Voice {
    int kind = 0;  // 1 kick, 2 clap, 3 hat, 4 808, 5 cowbell
    float t = 0;   // seconds since trigger
    float gain = 1;
    float pitch = 1;
    float phase = 0, phase2 = 0;
    bool active = false;
};

class Drums {
public:
    void init(float rate) {
        rate_ = rate;
        clapBand_.bandpass(rate, 1500, 1.2f);
        hatBand_.highpass(rate, 7000);
        bellBand_.bandpass(rate, 800, 3.0f);
    }

    void trigger(int kind, float gain, float pitch = 1.0f) {
        Voice* slot = nullptr;
        for (auto& v : voices_)
            if (!v.active) {
                slot = &v;
                break;
            }
        if (slot == nullptr) slot = &voices_[0];
        *slot = Voice{kind, 0, gain, pitch, 0, 0, true};
    }

    // Returns the summed drum sample and how hard the kick is hitting (for ducking the music).
    inline float run(float& kickEnvelope) {
        float out = 0;
        kickEnvelope = 0;
        const float dt = 1.0f / rate_;
        for (auto& v : voices_) {
            if (!v.active) continue;
            float s = 0;
            switch (v.kind) {
                case 1: {  // Punchy kick: fast pitch sweep plus a short click.
                    const float f = 48 + 110 * std::exp(-v.t * 28);
                    v.phase += 2 * kPi * f * dt;
                    const float env = std::exp(-v.t * 9);
                    s = std::sin(v.phase) * env + noise() * std::exp(-v.t * 400) * 0.3f;
                    kickEnvelope = std::max(kickEnvelope, env * v.gain);
                    if (v.t > 0.5f) v.active = false;
                    break;
                }
                case 2: {  // Clap: three quick noise bursts and a tail.
                    float env = 0;
                    for (int k = 0; k < 3; ++k) {
                        const float tk = v.t - k * 0.011f;
                        if (tk >= 0) env += std::exp(-tk * 180);
                    }
                    env += 0.6f * std::exp(-v.t * 22);
                    s = clapBand_.run(noise()) * env * 2.2f;
                    if (v.t > 0.35f) v.active = false;
                    break;
                }
                case 3: {
                    s = hatBand_.run(noise()) * std::exp(-v.t * 55) * 0.7f;
                    if (v.t > 0.12f) v.active = false;
                    break;
                }
                case 4: {  // Distorted 808 with a long tail, the phonk low end.
                    const float f = 45 * v.pitch + 60 * std::exp(-v.t * 35);
                    v.phase += 2 * kPi * f * dt;
                    const float env = std::exp(-v.t * 2.2f);
                    s = std::tanh(std::sin(v.phase) * 2.5f) * env * 0.8f;
                    kickEnvelope = std::max(kickEnvelope, std::exp(-v.t * 8) * v.gain);
                    if (v.t > 1.4f) v.active = false;
                    break;
                }
                case 5: {  // Cowbell: two detuned square tones through a resonant band.
                    v.phase += 2 * kPi * 540 * v.pitch * dt;
                    v.phase2 += 2 * kPi * 800 * v.pitch * dt;
                    const float sq = (std::sin(v.phase) > 0 ? 1.f : -1.f) + (std::sin(v.phase2) > 0 ? 1.f : -1.f);
                    s = bellBand_.run(sq) * std::exp(-v.t * 14) * 0.9f;
                    if (v.t > 0.4f) v.active = false;
                    break;
                }
                default:
                    v.active = false;
            }
            out += s * v.gain;
            v.t += dt;
        }
        return out;
    }

private:
    inline float noise() { return dist_(rng_); }

    float rate_ = 44100;
    std::array<Voice, 16> voices_{};
    Biquad clapBand_, hatBand_, bellBand_;
    std::minstd_rand rng_{12345};
    std::uniform_real_distribution<float> dist_{-1.0f, 1.0f};
};

class Fx {
public:
    Fx(int rate, int channels) : rate_(static_cast<float>(rate)), channels_(channels) {
        reverb_.init(rate_);
        beats_.init(rate_);
        drums_.init(rate_);
        params_.fill(0.0f);
        params_[LOWPASS_HZ] = 0;
        params_[SPIN_SECONDS] = 8;
        params_[WIDTH] = 1;
        vocalLow_[0].lowpass(rate_, 180);
        vocalLow_[1].lowpass(rate_, 180);
        vocalHigh_.highpass(rate_, 9000);
        apply();
    }

    void set(const float* values, int count) {
        for (int i = 0; i < std::min(count, static_cast<int>(PARAM_COUNT)); ++i) params_[i] = values[i];
        apply();
    }

    void reset() {
        reverb_.clear();
        beats_.reset();
        for (int c = 0; c < 2; ++c) {
            bass_[c].reset();
            lp_[c].reset();
            hp_[c].reset();
            farEar_[c].reset();
        }
        step_ = 0;
        limiterGain_ = 1;
        spinPhase_ = 0;
        std::fill(itd_.begin(), itd_.end(), 0.0f);
    }

    float bpm() const { return beats_.bpm(); }

    void process(int16_t* data, int frames) {
        for (int f = 0; f < frames; ++f) {
            float l = data[f * channels_] / 32768.0f;
            float r = channels_ > 1 ? data[f * channels_ + 1] / 32768.0f : l;
            beats_.push(0.5f * (l + r));

            if (params_[VOCAL_CUT] > 0) {
                // Lead vocals sit in the centre: remove the middle above the bass, keep the sides.
                const float mid = 0.5f * (l + r), side = 0.5f * (l - r);
                const float lowMid = vocalLow_[0].run(mid);
                const float air = vocalHigh_.run(mid);
                const float keptMid = mid * (1 - params_[VOCAL_CUT]) + (lowMid + air * 0.5f) * params_[VOCAL_CUT];
                l = keptMid + side * (1 + 0.3f * params_[VOCAL_CUT]);
                r = keptMid - side * (1 + 0.3f * params_[VOCAL_CUT]);
            }

            if (params_[WIDTH] != 1.0f) {
                const float mid = 0.5f * (l + r), side = 0.5f * (l - r) * params_[WIDTH];
                l = mid + side;
                r = mid - side;
            }

            if (bassOn_) {
                l = bass_[0].run(l);
                r = bass_[1].run(r);
            }
            if (hpOn_) {
                l = hp_[0].run(l);
                r = hp_[1].run(r);
            }
            if (lpOn_) {
                l = lp_[0].run(l);
                r = lp_[1].run(r);
            }
            if (params_[DRIVE] > 0) {
                const float k = 1 + params_[DRIVE] * 8;
                l = std::tanh(l * k) / std::tanh(k) * 0.9f;
                r = std::tanh(r * k) / std::tanh(k) * 0.9f;
            }
            if (params_[NOISE] > 0) {
                const float hiss = noiseDist_(noiseRng_) * params_[NOISE] * 0.02f;
                l += hiss;
                r += hiss;
            }

            if (params_[SPIN] > 0) spin(l, r);

            if (params_[REMIX] > 0) remix(l, r);

            if (params_[REVERB_MIX] > 0) {
                float wl, wr;
                reverb_.run(0.5f * (l + r), wl, wr);
                const float wet = params_[REVERB_MIX];
                const float dry = 1 - 0.45f * wet;
                l = l * dry + wl * wet * 1.6f;
                r = r * dry + wr * wet * 1.6f;
            }

            // Peak limiter with a soft knee so boosts and drums never clip.
            const float peak = std::max(std::fabs(l), std::fabs(r));
            const float target = peak * limiterGain_ > 0.92f ? 0.92f / peak : 1.0f;
            limiterGain_ = target < limiterGain_ ? target : limiterGain_ + (1 - limiterGain_) * releaseCoeff_;
            l = softClip(l * limiterGain_);
            r = softClip(r * limiterGain_);

            data[f * channels_] = toShort(l);
            if (channels_ > 1) data[f * channels_ + 1] = toShort(r);
            for (int c = 2; c < channels_; ++c) data[f * channels_ + c] = toShort(0.5f * (l + r));
        }
    }

private:
    static inline float softClip(float x) { return std::fabs(x) < 0.9f ? x : std::copysign(0.9f + 0.1f * std::tanh((std::fabs(x) - 0.9f) * 10), x); }

    static inline int16_t toShort(float v) { return static_cast<int16_t>(std::lrint(std::clamp(v, -1.0f, 1.0f) * 32767.0f)); }

    void apply() {
        reverb_.configure(params_[REVERB_SIZE], params_[REVERB_DAMP], params_[REVERB_PREDELAY_MS]);
        bassOn_ = std::fabs(params_[BASS_DB]) > 0.05f;
        for (auto& b : bass_) b.lowShelf(rate_, 95, params_[BASS_DB]);
        lpOn_ = params_[LOWPASS_HZ] > 20 && params_[LOWPASS_HZ] < rate_ * 0.45f;
        hpOn_ = params_[HIGHPASS_HZ] > 20;
        for (auto& b : lp_) b.lowpass(rate_, std::max(20.0f, params_[LOWPASS_HZ]));
        for (auto& b : hp_) b.highpass(rate_, std::max(20.0f, params_[HIGHPASS_HZ]));
        releaseCoeff_ = 1 - std::exp(-1.0f / (0.08f * rate_));
        const size_t itdLen = static_cast<size_t>(rate_ * 0.001f) + 2;
        if (itd_.size() != itdLen * 2) itd_.assign(itdLen * 2, 0.0f);
    }

    // 8D: the song circles the listener's head, with level, timing and tone differences between the ears.
    void spin(float& l, float& r) {
        const float amount = std::clamp(params_[SPIN], 0.0f, 1.0f);
        const float seconds = std::max(2.0f, params_[SPIN_SECONDS]);
        spinPhase_ += 2 * kPi / (seconds * rate_);
        if (spinPhase_ > 2 * kPi) spinPhase_ -= 2 * kPi;
        const float az = std::sin(spinPhase_);   // -1 left .. 1 right
        const float front = std::cos(spinPhase_);  // behind the head sounds duller
        const float mono = 0.5f * (l + r);
        const int len = static_cast<int>(itd_.size() / 2);
        itd_[itdWrite_] = mono;
        const float maxDelay = rate_ * 0.0006f;
        auto delayed = [&](float d) {
            float pos = itdWrite_ - d;
            while (pos < 0) pos += len;
            const int i0 = static_cast<int>(pos), i1 = (i0 + 1) % len;
            const float frac = pos - i0;
            return itd_[i0] * (1 - frac) + itd_[i1] * frac;
        };
        const float leftSig = delayed(std::max(0.0f, az) * maxDelay);
        const float rightSig = delayed(std::max(0.0f, -az) * maxDelay);
        itdWrite_ = (itdWrite_ + 1) % len;
        const float gl = std::sqrt(0.5f * (1 - az * 0.85f)), gr = std::sqrt(0.5f * (1 + az * 0.85f));
        // The far ear is shadowed by the head.
        const float shadowL = 1 - std::max(0.0f, az) * 0.75f, shadowR = 1 - std::max(0.0f, -az) * 0.75f;
        farEarCoeff(0, shadowL * (front < 0 ? 0.75f : 1.0f));
        farEarCoeff(1, shadowR * (front < 0 ? 0.75f : 1.0f));
        const float sl = farEar_[0].run(leftSig) * gl * 1.35f, sr = farEar_[1].run(rightSig) * gr * 1.35f;
        l = l * (1 - amount) + sl * amount;
        r = r * (1 - amount) + sr * amount;
    }

    void farEarCoeff(int ear, float openness) {
        // One-pole lowpass from ~1.5 kHz (fully shadowed) to open.
        const float hz = 1500 + openness * openness * 18000;
        const float a = std::exp(-2 * kPi * hz / rate_);
        farEar_[ear].set(1 - a, 0, 0, 1, -a, 0);
    }

    // Beat-synced drum patterns on a 16-step bar; the music ducks under each kick for the remix pump.
    void remix(float& l, float& r) {
        const int style = static_cast<int>(params_[REMIX] + 0.5f);
        const long long beat = beats_.nextBeat();
        const long long now = beats_.clock();
        if (beat >= 0 && beats_.period() > 0) {
            const double sixteenth = beats_.period() / 4.0;
            const long long stepTime = beat - static_cast<long long>(sixteenth * (4 - subStep_));
            if (now >= stepTime && subStep_ < 4) {
                hit(style, step_);
                step_ = (step_ + 1) % 16;
                ++subStep_;
            }
            if (now >= beat) {
                beats_.advanceBeat();
                subStep_ = 0;
                // Re-anchor in case the clock jumped.
                if (beats_.nextBeat() >= 0 && beats_.nextBeat() <= now) subStep_ = 4;
            }
        }
        float kick = 0;
        const float d = drums_.run(kick) * params_[DRUM_LEVEL];
        const float duck = 1 - 0.45f * std::clamp(kick, 0.0f, 1.0f) * params_[DRUM_LEVEL];
        l = l * duck + d;
        r = r * duck + d;
    }

    void hit(int style, int s) {
#ifdef FX_TRACE
        if (s % 4 == 0) std::printf("step %d at %.4fs\n", s, beats_.clock() / rate_);
#endif
        if (style == REMIX_JERSEY) {
            // The jersey club bounce: kicks on 1, 2, 3, the "and-a" of 3 and 4, claps on 2 and 4.
            if (s == 0 || s == 4 || s == 8 || s == 11 || s == 14) drums_.trigger(1, 0.9f);
            if (s == 4 || s == 12) drums_.trigger(2, 0.55f);
            if (s % 2 == 1) drums_.trigger(3, 0.18f);
        } else if (style == REMIX_PHONK) {
            if (s == 0 || s == 7 || s == 10) drums_.trigger(4, 0.85f, s == 10 ? 1.2f : 1.0f);
            if (s == 4 || s == 12) drums_.trigger(2, 0.45f);
            static const float bell[16] = {1, 0, 0, 1.19f, 0, 0, 1, 0, 1.33f, 0, 0, 1.19f, 0, 0, 1, 0};
            if (bell[s] > 0) drums_.trigger(5, 0.32f, bell[s]);
            if (s % 2 == 0) drums_.trigger(3, 0.16f);
        }
    }

    float rate_;
    int channels_;
    std::array<float, PARAM_COUNT> params_{};
    Reverb reverb_;
    BeatTracker beats_;
    Drums drums_;
    Biquad bass_[2], lp_[2], hp_[2], farEar_[2], vocalLow_[2], vocalHigh_;
    bool bassOn_ = false, lpOn_ = false, hpOn_ = false;
    float limiterGain_ = 1, releaseCoeff_ = 0.001f, spinPhase_ = 0;
    std::vector<float> itd_;
    int itdWrite_ = 0, step_ = 0, subStep_ = 0;
    std::minstd_rand noiseRng_{777};
    std::uniform_real_distribution<float> noiseDist_{-1.0f, 1.0f};
};

Fx* fx(jlong handle) { return reinterpret_cast<Fx*>(handle); }

}  // namespace

extern "C" {

JNIEXPORT jlong JNICALL Java_com_merit_stretch_MeritFxNative_nCreate(JNIEnv*, jclass, jint rate, jint channels) {
    if (rate <= 0 || channels <= 0) return 0;
    try {
        return reinterpret_cast<jlong>(new Fx(rate, channels));
    } catch (...) {
        return 0;
    }
}

JNIEXPORT void JNICALL Java_com_merit_stretch_MeritFxNative_nDestroy(JNIEnv*, jclass, jlong handle) { delete fx(handle); }

JNIEXPORT void JNICALL Java_com_merit_stretch_MeritFxNative_nSet(JNIEnv* env, jclass, jlong handle, jfloatArray values) {
    const jsize count = env->GetArrayLength(values);
    std::vector<float> copy(count);
    env->GetFloatArrayRegion(values, 0, count, copy.data());
    fx(handle)->set(copy.data(), count);
}

JNIEXPORT void JNICALL Java_com_merit_stretch_MeritFxNative_nReset(JNIEnv*, jclass, jlong handle) { fx(handle)->reset(); }

JNIEXPORT void JNICALL Java_com_merit_stretch_MeritFxNative_nProcess(JNIEnv* env, jclass, jlong handle, jobject buffer, jint offset, jint frames) {
    auto* base = static_cast<uint8_t*>(env->GetDirectBufferAddress(buffer));
    if (base == nullptr || frames <= 0) return;
    fx(handle)->process(reinterpret_cast<int16_t*>(base + offset), frames);
}

JNIEXPORT jfloat JNICALL Java_com_merit_stretch_MeritFxNative_nBpm(JNIEnv*, jclass, jlong handle) { return fx(handle)->bpm(); }

}  // extern "C"
