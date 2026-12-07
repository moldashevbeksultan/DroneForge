package com.example.droneforge.graphics;

import android.graphics.Bitmap;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.Log;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class DroneRenderer implements GLSurfaceView.Renderer {

    private static final String TAG = "DroneGL";
    private static final int CUBE_INDEX_COUNT = 36;
    private static final int[] MOTOR_SIGNS = {-1, 1};

    private static final String VERTEX_SHADER =
            "attribute vec3 aPosition;\n"
                    + "attribute vec3 aNormal;\n"
                    + "attribute vec2 aTexCoord;\n"
                    + "uniform mat4 uMvpMatrix;\n"
                    + "uniform mat4 uNormalMatrix;\n"
                    + "varying vec3 vNormal;\n"
                    + "varying vec2 vTexCoord;\n"
                    + "void main() {\n"
                    + "  gl_Position = uMvpMatrix * vec4(aPosition, 1.0);\n"
                    + "  vNormal = normalize((uNormalMatrix * vec4(aNormal, 0.0)).xyz);\n"
                    + "  vTexCoord = aTexCoord;\n"
                    + "}\n";

    private static final String FRAGMENT_SHADER =
            "precision mediump float;\n"
                    + "uniform vec3 uBaseColor;\n"
                    + "uniform vec3 uLightDirection;\n"
                    + "uniform sampler2D uTexture;\n"
                    + "uniform float uUseTexture;\n"
                    + "varying vec3 vNormal;\n"
                    + "varying vec2 vTexCoord;\n"
                    + "void main() {\n"
                    + "  vec3 normal = normalize(vNormal);\n"
                    + "  float diffuse = max(dot(normal, normalize(uLightDirection)), 0.0);\n"
                    + "  vec3 lighting = vec3(0.30) + vec3(0.70) * diffuse;\n"
                    + "  vec3 textureColor = texture2D(uTexture, vTexCoord).rgb;\n"
                    + "  vec3 surfaceColor = mix(uBaseColor, uBaseColor * textureColor, uUseTexture);\n"
                    + "  gl_FragColor = vec4(surfaceColor * lighting, 1.0);\n"
                    + "}\n";

    private final Object rotationLock = new Object();
    private final DroneModel droneModel = new DroneModel();
    private final float[] projectionMatrix = new float[16];
    private final float[] viewMatrix = new float[16];
    private final float[] orientationMatrix = new float[16];
    private final float[] localMatrix = new float[16];
    private final float[] modelMatrix = new float[16];
    private final float[] modelViewMatrix = new float[16];
    private final float[] inverseModelViewMatrix = new float[16];
    private final float[] normalMatrix = new float[16];
    private final float[] mvpMatrix = new float[16];
    private final FloatBuffer axisBuffer = ByteBuffer.allocateDirect(6 * Float.BYTES)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer();

    private int program;
    private int textureId;
    private int positionAttribute;
    private int normalAttribute;
    private int uvAttribute;
    private int mvpUniform;
    private int normalMatrixUniform;
    private int baseColorUniform;
    private int lightDirectionUniform;
    private int textureUniform;
    private int useTextureUniform;
    private int surfaceHeight;
    private volatile boolean axesVisible = true;
    private volatile boolean autoRotate;
    private float rotationX = 18f;
    private float rotationY = -24f;

    @Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        GLES20.glClearColor(0.77f, 0.84f, 0.91f, 1f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthFunc(GLES20.GL_LEQUAL);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        GLES20.glCullFace(GLES20.GL_BACK);

        program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER);
        positionAttribute = GLES20.glGetAttribLocation(program, "aPosition");
        normalAttribute = GLES20.glGetAttribLocation(program, "aNormal");
        uvAttribute = GLES20.glGetAttribLocation(program, "aTexCoord");
        mvpUniform = GLES20.glGetUniformLocation(program, "uMvpMatrix");
        normalMatrixUniform = GLES20.glGetUniformLocation(program, "uNormalMatrix");
        baseColorUniform = GLES20.glGetUniformLocation(program, "uBaseColor");
        lightDirectionUniform = GLES20.glGetUniformLocation(program, "uLightDirection");
        textureUniform = GLES20.glGetUniformLocation(program, "uTexture");
        useTextureUniform = GLES20.glGetUniformLocation(program, "uUseTexture");

        textureId = createCarbonTexture();
        GLES20.glUseProgram(program);
        GLES20.glUniform1i(textureUniform, 0);
        GLES20.glUniform3f(lightDirectionUniform, -0.4f, 0.8f, 0.6f);
        GLES20.glEnableVertexAttribArray(positionAttribute);
        GLES20.glEnableVertexAttribArray(normalAttribute);
        GLES20.glEnableVertexAttribArray(uvAttribute);
    }

    @Override
    public void onSurfaceChanged(GL10 unused, int width, int height) {
        width = Math.max(width, 1);
        surfaceHeight = Math.max(height, 1);
        GLES20.glViewport(0, 0, width, surfaceHeight);

        float aspectRatio = (float) width / surfaceHeight;
        if (aspectRatio >= 1f) {
            Matrix.frustumM(projectionMatrix, 0,
                    -aspectRatio, aspectRatio, -1f, 1f, 2f, 40f);
        } else {
            Matrix.frustumM(projectionMatrix, 0,
                    -1f, 1f, -1f / aspectRatio, 1f / aspectRatio, 2f, 40f);
        }
        Matrix.setLookAtM(viewMatrix, 0,
                0f, 4.1f, 7.6f,
                0f, 0f, 0f,
                0f, 1f, 0f);
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(program);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);

        synchronized (rotationLock) {
            if (autoRotate) {
                rotationY += 0.45f;
                if (rotationY >= 360f) {
                    rotationY -= 360f;
                }
            }
            Matrix.setIdentityM(orientationMatrix, 0);
            Matrix.rotateM(orientationMatrix, 0, rotationX, 1f, 0f, 0f);
            Matrix.rotateM(orientationMatrix, 0, rotationY, 0f, 1f, 0f);
        }

        drawDrone();
        if (axesVisible) {
            drawAxes();
        }
    }

    public void rotateBy(float deltaX, float deltaY) {
        synchronized (rotationLock) {
            rotationY += deltaX;
            rotationX = Math.max(-78f, Math.min(78f, rotationX + deltaY));
        }
    }

    public void resetRotation() {
        synchronized (rotationLock) {
            rotationX = 18f;
            rotationY = -24f;
        }
    }

    public void setAutoRotate(boolean enabled) {
        autoRotate = enabled;
    }

    public boolean isAutoRotate() {
        return autoRotate;
    }

    public void setAxesVisible(boolean visible) {
        axesVisible = visible;
    }

    public boolean areAxesVisible() {
        return axesVisible;
    }

    private void drawDrone() {
        drawCube(0f, 0f, 0f, 0f,
                0.54f, 0.22f, 0.42f, 0.20f, 0.34f, 0.52f, true);

        drawCube(0f, -0.04f, 0f, 45f,
                0.13f, 0.10f, 1.86f, 0.12f, 0.38f, 0.61f, true);
        drawCube(0f, -0.04f, 0f, -45f,
                0.13f, 0.10f, 1.86f, 0.12f, 0.38f, 0.61f, true);

        float motorOffset = 1.27f;
        for (int xSign : MOTOR_SIGNS) {
            for (int zSign : MOTOR_SIGNS) {
                float x = motorOffset * xSign;
                float z = motorOffset * zSign;
                drawCube(x, 0.03f, z, 0f,
                        0.21f, 0.16f, 0.21f, 0.12f, 0.13f, 0.16f, false);
                drawCube(x, 0.22f, z, 45f,
                        0.39f, 0.025f, 0.055f, 0.76f, 0.78f, 0.82f, false);
                drawCube(x, 0.225f, z, -45f,
                        0.39f, 0.025f, 0.055f, 0.76f, 0.78f, 0.82f, false);
            }
        }
    }

    private void drawCube(float x, float y, float z, float rotationY,
                          float scaleX, float scaleY, float scaleZ,
                          float red, float green, float blue, boolean textured) {
        Matrix.setIdentityM(localMatrix, 0);
        Matrix.translateM(localMatrix, 0, x, y, z);
        if (rotationY != 0f) {
            Matrix.rotateM(localMatrix, 0, rotationY, 0f, 1f, 0f);
        }
        Matrix.scaleM(localMatrix, 0, scaleX, scaleY, scaleZ);
        Matrix.multiplyMM(modelMatrix, 0, orientationMatrix, 0, localMatrix, 0);
        Matrix.multiplyMM(modelViewMatrix, 0, viewMatrix, 0, modelMatrix, 0);
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, modelViewMatrix, 0);

        if (!Matrix.invertM(inverseModelViewMatrix, 0, modelViewMatrix, 0)) {
            Log.e(TAG, "Не удалось инвертировать матрицу нормалей.");
            return;
        }
        Matrix.transposeM(normalMatrix, 0, inverseModelViewMatrix, 0);
        setMatrices();
        GLES20.glUniform3f(baseColorUniform, red, green, blue);
        GLES20.glUniform1f(useTextureUniform, textured ? 1f : 0f);

        droneModel.vertices.position(0);
        droneModel.normals.position(0);
        droneModel.uvCoordinates.position(0);
        droneModel.triangleIndices.position(0);
        GLES20.glEnableVertexAttribArray(positionAttribute);
        GLES20.glEnableVertexAttribArray(normalAttribute);
        GLES20.glEnableVertexAttribArray(uvAttribute);
        GLES20.glVertexAttribPointer(positionAttribute, 3, GLES20.GL_FLOAT,
                false, 0, droneModel.vertices);
        GLES20.glVertexAttribPointer(normalAttribute, 3, GLES20.GL_FLOAT,
                false, 0, droneModel.normals);
        GLES20.glVertexAttribPointer(uvAttribute, 2, GLES20.GL_FLOAT,
                false, 0, droneModel.uvCoordinates);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, CUBE_INDEX_COUNT,
                GLES20.GL_UNSIGNED_SHORT, droneModel.triangleIndices);
    }

    private void drawAxes() {
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        Matrix.setIdentityM(modelMatrix, 0);
        Matrix.multiplyMM(modelViewMatrix, 0, viewMatrix, 0, modelMatrix, 0);
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, modelViewMatrix, 0);
        Matrix.setIdentityM(normalMatrix, 0);
        GLES20.glUniformMatrix4fv(mvpUniform, 1, false, mvpMatrix, 0);
        GLES20.glUniformMatrix4fv(normalMatrixUniform, 1, false, normalMatrix, 0);
        GLES20.glUniform1f(useTextureUniform, 0f);
        GLES20.glLineWidth(3f);

        drawAxis(2.15f, 0f, 0f, 0.92f, 0.18f, 0.16f);
        drawAxis(0f, 2.15f, 0f, 0.18f, 0.72f, 0.28f);
        drawAxis(0f, 0f, 2.15f, 0.16f, 0.40f, 0.94f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
    }

    private void drawAxis(float x, float y, float z,
                          float red, float green, float blue) {
        axisBuffer.position(0);
        axisBuffer.put(0f);
        axisBuffer.put(0f);
        axisBuffer.put(0f);
        axisBuffer.put(x);
        axisBuffer.put(y);
        axisBuffer.put(z);
        axisBuffer.position(0);

        GLES20.glUniform3f(baseColorUniform, red, green, blue);
        GLES20.glVertexAttribPointer(positionAttribute, 3, GLES20.GL_FLOAT,
                false, 0, axisBuffer);
        GLES20.glDisableVertexAttribArray(normalAttribute);
        GLES20.glVertexAttrib3f(normalAttribute, 0f, 0f, 1f);
        GLES20.glDisableVertexAttribArray(uvAttribute);
        GLES20.glVertexAttrib2f(uvAttribute, 0f, 0f);
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, 2);
    }

    private void setMatrices() {
        GLES20.glUniformMatrix4fv(mvpUniform, 1, false, mvpMatrix, 0);
        GLES20.glUniformMatrix4fv(normalMatrixUniform, 1, false, normalMatrix, 0);
    }

    private int createCarbonTexture() {
        int size = 64;
        int cellSize = 8;
        int[] pixels = new int[size * size];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                boolean lightCell = ((x / cellSize) + (y / cellSize)) % 2 == 0;
                int shade = lightCell ? 76 : 42;
                if (y % cellSize == 0 || x % cellSize == 0) {
                    shade += 12;
                }
                pixels[y * size + x] = 0xff000000
                        | (shade << 16)
                        | ((shade + 4) << 8)
                        | (shade + 8);
            }
        }

        Bitmap bitmap = Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888);
        int[] textures = new int[1];
        GLES20.glGenTextures(1, textures, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT);
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0);
        bitmap.recycle();
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        return textures[0];
    }

    private int createProgram(String vertexSource, String fragmentSource) {
        int vertexShader = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource);
        int fragmentShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource);
        int shaderProgram = GLES20.glCreateProgram();
        if (shaderProgram == 0) {
            throw new IllegalStateException("Не удалось создать OpenGL program.");
        }

        GLES20.glAttachShader(shaderProgram, vertexShader);
        GLES20.glAttachShader(shaderProgram, fragmentShader);
        GLES20.glLinkProgram(shaderProgram);
        int[] linkStatus = new int[1];
        GLES20.glGetProgramiv(shaderProgram, GLES20.GL_LINK_STATUS, linkStatus, 0);
        GLES20.glDeleteShader(vertexShader);
        GLES20.glDeleteShader(fragmentShader);
        if (linkStatus[0] == 0) {
            String infoLog = GLES20.glGetProgramInfoLog(shaderProgram);
            Log.e(TAG, "Ошибка компоновки шейдеров: " + infoLog);
            GLES20.glDeleteProgram(shaderProgram);
            throw new IllegalStateException("Ошибка компоновки OpenGL program: " + infoLog);
        }
        return shaderProgram;
    }

    private int compileShader(int shaderType, String source) {
        int shader = GLES20.glCreateShader(shaderType);
        if (shader == 0) {
            throw new IllegalStateException("Не удалось создать OpenGL shader.");
        }

        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] compileStatus = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compileStatus, 0);
        if (compileStatus[0] == 0) {
            String infoLog = GLES20.glGetShaderInfoLog(shader);
            Log.e(TAG, "Ошибка компиляции шейдера: " + infoLog);
            GLES20.glDeleteShader(shader);
            throw new IllegalStateException("Ошибка компиляции OpenGL shader: " + infoLog);
        }
        return shader;
    }
}
