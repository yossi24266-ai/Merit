// Merit's speed and pitch engine.
//
// Independent speed and pitch changes go through Rubber Band Library (R3 "finer" engine for the best
// sound, R2 "faster" engine to save battery). When pitch follows speed, like a record played faster or
// slower, the audio only needs a sample-rate change, so a windowed-sinc resampler does it without any
// time-stretching artifacts.
//
// Audio arrives and leaves as interleaved 16-bit PCM in direct ByteBuffers.

#include <jni.h>

#include <algorithm>
#include <cmath>
#include <cstdint>
#include <memory>
#include <vector>

#include "rubberband/rubberband/RubberBandStretcher.h"

namespace {

using RubberBand::RubberBandStretcher;

constexpr int kMaxBlock = 2048;
constexpr int kOutBlock = 8192;

inline float toFloat(int16_t s) { return s * (1.0f / 32768.0f); }

inline int16_t toShort(float v) {
    float x = v * 32768.0f;
    if (x > 32767.0f) x = 32767.0f;
    if (x < -32768.0f) x = -32768.0f;
    return static_cast<int16_t>(lrintf(x));
}

class Engine {
public:
    virtual ~Engine() = default;
    virtual void process(const int16_t* in, int frames, bool final) = 0;
    virtual int available() = 0;
    virtual int retrieve(int16_t* out, int maxFrames) = 0;
    virtual void setRatios(double speed, double pitch) = 0;
};

// A record-style rate change: reading the input `step` samples per output sample changes speed and
// pitch together. Kaiser-windowed sinc interpolation, low-passed when speeding up so nothing aliases.
class SincResampler : public Engine {
public:
    SincResampler(int channels, double step) : channels_(channels) {
        buffers_.assign(channels, std::vector<float>());
        setRatios(step, step);
        const int zeros = static_cast<int>(std::ceil(halfWidth_)) + 1;
        for (auto& b : buffers_) b.assign(zeros, 0.0f);
        pos_ = zeros;
    }

    void setRatios(double speed, double /*pitch*/) override {
        step_ = std::clamp(speed, 0.25, 4.0);
        cutoff_ = std::min(1.0, 1.0 / step_) * 0.97;
        halfWidth_ = kTaps / cutoff_;
        buildTable();
    }

    void process(const int16_t* in, int frames, bool final) override {
        for (int f = 0; f < frames; ++f) {
            for (int c = 0; c < channels_; ++c) buffers_[c].push_back(toFloat(in[f * channels_ + c]));
        }
        if (final && !final_) {
            final_ = true;
            const int zeros = static_cast<int>(std::ceil(halfWidth_)) + 2;
            for (auto& b : buffers_) b.insert(b.end(), zeros, 0.0f);
        }
    }

    int available() override {
        const double last = static_cast<double>(buffers_[0].size()) - halfWidth_ - 1.0;
        if (pos_ > last) return final_ ? -1 : 0;
        return static_cast<int>(std::floor((last - pos_) / step_)) + 1;
    }

    int retrieve(int16_t* out, int maxFrames) override {
        int n = std::min(std::max(available(), 0), maxFrames);
        for (int i = 0; i < n; ++i) {
            const double p = pos_;
            // After a ratio change the kernel can be wider than the history kept; missing samples are silence.
            const int k0 = std::max(0, static_cast<int>(std::ceil(p - halfWidth_)));
            const int k1 = static_cast<int>(std::floor(p + halfWidth_));
            weights_.resize(k1 - k0 + 1);
            for (int k = k0; k <= k1; ++k) weights_[k - k0] = static_cast<float>(kernel(std::fabs(p - k)));
            for (int c = 0; c < channels_; ++c) {
                const float* x = buffers_[c].data() + k0;
                float acc = 0.0f;
                for (size_t j = 0; j < weights_.size(); ++j) acc += x[j] * weights_[j];
                out[i * channels_ + c] = toShort(acc);
            }
            pos_ += step_;
        }
        compact();
        return n;
    }

private:
    static constexpr double kTaps = 24.0;
    static constexpr int kTableRes = 128;

    void buildTable() {
        const int size = static_cast<int>(std::ceil(halfWidth_ * kTableRes)) + 2;
        table_.assign(size, 0.0f);
        const double beta = 8.6;
        const double i0b = besselI0(beta);
        for (int i = 0; i < size; ++i) {
            const double x = static_cast<double>(i) / kTableRes;
            if (x >= halfWidth_) break;
            const double r = x / halfWidth_;
            const double window = besselI0(beta * std::sqrt(std::max(0.0, 1.0 - r * r))) / i0b;
            const double arg = M_PI * cutoff_ * x;
            const double sinc = x == 0.0 ? 1.0 : std::sin(arg) / arg;
            table_[i] = static_cast<float>(cutoff_ * sinc * window);
        }
    }

    inline double kernel(double x) const {
        const double t = x * kTableRes;
        const int i = static_cast<int>(t);
        if (i + 1 >= static_cast<int>(table_.size())) return 0.0;
        const double frac = t - i;
        return table_[i] + (table_[i + 1] - table_[i]) * frac;
    }

    static double besselI0(double x) {
        double sum = 1.0, term = 1.0;
        for (int k = 1; k < 40; ++k) {
            term *= (x / (2.0 * k)) * (x / (2.0 * k));
            sum += term;
            if (term < 1e-12 * sum) break;
        }
        return sum;
    }

    void compact() {
        const int drop = static_cast<int>(std::floor(pos_ - halfWidth_)) - 1;
        if (drop < 16384) return;
        for (auto& b : buffers_) b.erase(b.begin(), b.begin() + drop);
        pos_ -= drop;
    }

    int channels_;
    double step_ = 1.0, cutoff_ = 0.97, halfWidth_ = kTaps, pos_ = 0.0;
    bool final_ = false;
    std::vector<float> table_, weights_;
    std::vector<std::vector<float>> buffers_;
};

class RubberBandEngine : public Engine {
public:
    RubberBandEngine(int rate, int channels, double speed, double pitch, bool finer, bool formant) : channels_(channels) {
        int options = RubberBandStretcher::OptionProcessRealTime | RubberBandStretcher::OptionPitchHighConsistency |
            (finer ? RubberBandStretcher::OptionEngineFiner : RubberBandStretcher::OptionEngineFaster) |
            (formant ? RubberBandStretcher::OptionFormantPreserved : RubberBandStretcher::OptionFormantShifted);
        // Keeps stereo mixes mono-compatible and the centre (vocals) clear.
        if (channels == 2) options |= RubberBandStretcher::OptionChannelsTogether;
        speed_ = speed;
        stretcher_ = std::make_unique<RubberBandStretcher>(rate, channels, options, 1.0 / speed, pitch);
        stretcher_->setMaxProcessSize(kMaxBlock);
        in_.assign(channels, std::vector<float>(kMaxBlock));
        out_.assign(channels, std::vector<float>(kOutBlock));
        for (int c = 0; c < channels; ++c) {
            inPtr_.push_back(in_[c].data());
            outPtr_.push_back(out_[c].data());
        }
        // Prime with the preferred silence so the first real sample comes out clean, then drop the
        // engine's start delay so nothing is late.
        int pad = static_cast<int>(stretcher_->getPreferredStartPad());
        for (auto& v : in_) std::fill(v.begin(), v.end(), 0.0f);
        while (pad > 0) {
            const int n = std::min(pad, kMaxBlock);
            stretcher_->process(inPtr_.data(), n, false);
            pad -= n;
        }
        toDrop_ = static_cast<long>(stretcher_->getStartDelay());
    }

    void setRatios(double speed, double pitch) override {
        speed_ = speed;
        stretcher_->setTimeRatio(1.0 / speed);
        stretcher_->setPitchScale(pitch);
    }

    void process(const int16_t* in, int frames, bool final) override {
        expected_ += frames / speed_;
        final_ = final_ || final;
        int done = 0;
        do {
            const int n = std::min(frames - done, kMaxBlock);
            for (int f = 0; f < n; ++f) {
                for (int c = 0; c < channels_; ++c) in_[c][f] = toFloat(in[(done + f) * channels_ + c]);
            }
            done += n;
            stretcher_->process(inPtr_.data(), n, final && done >= frames);
        } while (done < frames);
        drain();
    }

    int available() override {
        drain();
        if (final_ && emitted_ >= std::lround(expected_)) pending_.clear();
        if (!pending_.empty()) return static_cast<int>(pending_.size() / channels_);
        return stretcher_->available() < 0 || (final_ && emitted_ >= std::lround(expected_)) ? -1 : 0;
    }

    int retrieve(int16_t* out, int maxFrames) override {
        drain();
        int frames = std::min(static_cast<int>(pending_.size() / channels_), maxFrames);
        // The engine flushes its analysis window at the end; keep the song exactly as long as it should be.
        if (final_) {
            frames = static_cast<int>(std::max(0L, std::min<long>(frames, std::lround(expected_) - emitted_)));
            if (frames == 0) pending_.clear();
        }
        emitted_ += frames;
        std::copy(pending_.begin(), pending_.begin() + frames * channels_, out);
        pending_.erase(pending_.begin(), pending_.begin() + frames * channels_);
        return frames;
    }

private:
    void drain() {
        int got;
        while ((got = stretcher_->available()) > 0) {
            got = static_cast<int>(stretcher_->retrieve(outPtr_.data(), std::min(got, kOutBlock)));
            for (int f = 0; f < got; ++f) {
                if (toDrop_ > 0) {
                    --toDrop_;
                    continue;
                }
                for (int c = 0; c < channels_; ++c) pending_.push_back(toShort(out_[c][f]));
            }
        }
    }

    int channels_;
    long toDrop_ = 0, emitted_ = 0;
    double speed_ = 1.0, expected_ = 0.0;
    bool final_ = false;
    std::unique_ptr<RubberBandStretcher> stretcher_;
    std::vector<std::vector<float>> in_, out_;
    std::vector<float*> inPtr_, outPtr_;
    std::vector<int16_t> pending_;
};

Engine* engine(jlong handle) { return reinterpret_cast<Engine*>(handle); }

}  // namespace

extern "C" {

JNIEXPORT jlong JNICALL Java_com_merit_stretch_StretchNative_nCreate(JNIEnv*, jclass, jint rate, jint channels, jdouble speed, jdouble pitch,
                                                                    jboolean finer, jboolean formant) {
    if (rate <= 0 || channels <= 0 || !(speed > 0) || !(pitch > 0)) return 0;
    try {
        Engine* e;
        if (std::fabs(speed - pitch) < 1e-4) e = new SincResampler(channels, speed);
        else e = new RubberBandEngine(rate, channels, speed, pitch, finer, formant);
        return reinterpret_cast<jlong>(e);
    } catch (...) {
        return 0;
    }
}

JNIEXPORT void JNICALL Java_com_merit_stretch_StretchNative_nDestroy(JNIEnv*, jclass, jlong handle) { delete engine(handle); }

JNIEXPORT void JNICALL Java_com_merit_stretch_StretchNative_nSetRatios(JNIEnv*, jclass, jlong handle, jdouble speed, jdouble pitch) {
    engine(handle)->setRatios(speed, pitch);
}

JNIEXPORT void JNICALL Java_com_merit_stretch_StretchNative_nProcess(JNIEnv* env, jclass, jlong handle, jobject buffer, jint offset, jint frames,
                                                                    jboolean final) {
    const int16_t* data = nullptr;
    if (frames > 0) {
        auto* base = static_cast<uint8_t*>(env->GetDirectBufferAddress(buffer));
        if (base == nullptr) return;
        data = reinterpret_cast<const int16_t*>(base + offset);
    }
    engine(handle)->process(data, frames, final);
}

JNIEXPORT jint JNICALL Java_com_merit_stretch_StretchNative_nAvailable(JNIEnv*, jclass, jlong handle) { return engine(handle)->available(); }

JNIEXPORT jint JNICALL Java_com_merit_stretch_StretchNative_nRetrieve(JNIEnv* env, jclass, jlong handle, jobject buffer, jint offset, jint maxFrames) {
    auto* base = static_cast<uint8_t*>(env->GetDirectBufferAddress(buffer));
    if (base == nullptr) return 0;
    return engine(handle)->retrieve(reinterpret_cast<int16_t*>(base + offset), maxFrames);
}

}  // extern "C"
