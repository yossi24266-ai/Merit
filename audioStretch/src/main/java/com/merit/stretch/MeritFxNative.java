package com.merit.stretch;

import java.nio.ByteBuffer;

/** JNI bindings for Merit's effects engine, which processes interleaved 16-bit PCM in place. */
public final class MeritFxNative {
    private MeritFxNative() {}

    /** Whether the native library loaded; it ships alongside the speed engine. */
    public static boolean isAvailable() {
        return StretchNative.isAvailable();
    }

    public static native long nCreate(int sampleRate, int channels);

    public static native void nDestroy(long handle);

    public static native void nSet(long handle, float[] values);

    public static native void nReset(long handle);

    public static native void nProcess(long handle, ByteBuffer buffer, int offset, int frames);

    /** The song's current tempo in beats per minute, or 0 while the beat is still unclear. */
    public static native float nBpm(long handle);
}
