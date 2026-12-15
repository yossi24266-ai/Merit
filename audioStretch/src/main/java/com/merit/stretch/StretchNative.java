package com.merit.stretch;

import java.nio.ByteBuffer;

/**
 * JNI bindings for Merit's speed and pitch engine. Audio is interleaved 16-bit PCM in direct buffers.
 */
public final class StretchNative {
    private static final boolean LOADED = load();

    private StretchNative() {}

    private static boolean load() {
        try {
            System.loadLibrary("meritstretch");
            return true;
        } catch (Throwable error) {
            // Unsupported ABIs (x86 emulators) keep Media3's Sonic processor.
            return false;
        }
    }

    public static boolean isAvailable() {
        return LOADED;
    }

    /** Returns 0 when the engine cannot be created. Speed equal to pitch selects the resampler. */
    public static native long nCreate(int sampleRate, int channels, double speed, double pitch, boolean finer, boolean formant);

    public static native void nDestroy(long handle);

    public static native void nSetRatios(long handle, double speed, double pitch);

    public static native void nProcess(long handle, ByteBuffer buffer, int offset, int frames, boolean last);

    /** Frames ready to retrieve, or -1 once the final input has been fully played out. */
    public static native int nAvailable(long handle);

    public static native int nRetrieve(long handle, ByteBuffer buffer, int offset, int maxFrames);
}
