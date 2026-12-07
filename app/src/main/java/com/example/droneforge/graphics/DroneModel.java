package com.example.droneforge.graphics;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

public final class DroneModel {

    private static final float[] VERTICES = {
            -1, -1, 1,   1, -1, 1,   1, 1, 1,   -1, 1, 1,
             1, -1, -1, -1, -1, -1, -1, 1, -1,   1, 1, -1,
             1, -1, 1,   1, -1, -1, 1, 1, -1,   1, 1, 1,
            -1, -1, -1, -1, -1, 1, -1, 1, 1,   -1, 1, -1,
            -1, 1, 1,   1, 1, 1,   1, 1, -1,  -1, 1, -1,
            -1, -1, -1, 1, -1, -1, 1, -1, 1,  -1, -1, 1
    };

    private static final float[] NORMALS = {
            0, 0, 1,   0, 0, 1,   0, 0, 1,   0, 0, 1,
            0, 0, -1,  0, 0, -1,  0, 0, -1,  0, 0, -1,
            1, 0, 0,   1, 0, 0,   1, 0, 0,   1, 0, 0,
            -1, 0, 0, -1, 0, 0,  -1, 0, 0,  -1, 0, 0,
            0, 1, 0,   0, 1, 0,   0, 1, 0,   0, 1, 0,
            0, -1, 0,  0, -1, 0,  0, -1, 0,  0, -1, 0
    };

    private static final float[] UV_COORDINATES = {
            0, 0,  1, 0,  1, 1,  0, 1,
            0, 0,  1, 0,  1, 1,  0, 1,
            0, 0,  1, 0,  1, 1,  0, 1,
            0, 0,  1, 0,  1, 1,  0, 1,
            0, 0,  1, 0,  1, 1,  0, 1,
            0, 0,  1, 0,  1, 1,  0, 1
    };

    private static final short[] TRIANGLE_INDICES = {
            0, 1, 2, 0, 2, 3,
            4, 5, 6, 4, 6, 7,
            8, 9, 10, 8, 10, 11,
            12, 13, 14, 12, 14, 15,
            16, 17, 18, 16, 18, 19,
            20, 21, 22, 20, 22, 23
    };

    public static final short[] EDGE_INDICES = {
            0, 1, 1, 2, 2, 3, 3, 0,
            4, 5, 5, 6, 6, 7, 7, 4,
            0, 5, 1, 4, 2, 7, 3, 6
    };

    public final FloatBuffer vertices;
    public final FloatBuffer normals;
    public final FloatBuffer uvCoordinates;
    public final ShortBuffer triangleIndices;

    public DroneModel() {
        vertices = toFloatBuffer(VERTICES);
        normals = toFloatBuffer(NORMALS);
        uvCoordinates = toFloatBuffer(UV_COORDINATES);
        triangleIndices = toShortBuffer(TRIANGLE_INDICES);
    }

    private static FloatBuffer toFloatBuffer(float[] values) {
        FloatBuffer buffer = ByteBuffer.allocateDirect(values.length * Float.BYTES)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        buffer.put(values).position(0);
        return buffer;
    }

    private static ShortBuffer toShortBuffer(short[] values) {
        ShortBuffer buffer = ByteBuffer.allocateDirect(values.length * Short.BYTES)
                .order(ByteOrder.nativeOrder())
                .asShortBuffer();
        buffer.put(values).position(0);
        return buffer;
    }
}
