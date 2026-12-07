package com.example.droneforge.graphics;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.example.droneforge.utils.LanguageManager;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@SuppressLint("ViewConstructor")
public class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {

    private static final String STATE_SCORE = "game_score";
    private static final String STATE_ELAPSED = "game_elapsed";
    private static final String STATE_SPEED = "game_speed";
    private static final String STATE_DRONE_Y = "game_drone_y";
    private static final String STATE_VERTICAL_VELOCITY = "game_vertical_velocity";
    private static final String STATE_OBSTACLE_POSITIONS = "game_obstacle_positions";
    private static final String STATE_OBSTACLE_PASSED = "game_obstacle_passed";
    private static final String STATE_OVER = "game_over";

    public interface GameListener {
        void onGameOver(int score);
    }

    private static final long FRAME_DELAY_MS = 16L;
    private static final float BASE_SCROLL_SPEED_DP = 190f;
    private static final float GRAVITY_DP = 850f;
    private static final float OBSTACLE_WIDTH_DP = 48f;
    private static final float GAP_HEIGHT_DP = 190f;
    private static final float OBSTACLE_SPACING_DP = 310f;

    private final SurfaceHolder surfaceHolder;
    private final Object threadLock = new Object();
    private final Object stateLock = new Object();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint obstaclePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dronePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF restartButtonBounds = new RectF();
    private final Rect droneBounds = new Rect();
    private final Rect obstacleBounds = new Rect();
    private final List<Obstacle> obstacles = new ArrayList<>();
    private final Random random = new Random();
    private final GameListener gameListener;
    private final float density;
    private final int motorPowerPercent;
    private final float thrustFactor;

    private volatile boolean surfaceReady;
    private volatile boolean activityPaused = true;
    private volatile boolean loopRunning;
    private Thread gameThread;

    private int viewWidth;
    private int viewHeight;
    private float droneY;
    private float verticalVelocity;
    private float elapsedSeconds;
    private float obstacleSpeed;
    private int score;
    private boolean touching;
    private boolean gameOver;
    private boolean gameOverNotified;
    private Bundle pendingGameState;

    private final Runnable gameOverNotifier = new Runnable() {
        @Override
        public void run() {
            if (gameListener != null) {
                gameListener.onGameOver(score);
            }
        }
    };

    public GameView(Context context, int motorPowerPercent, float thrustFactor,
                    GameListener gameListener) {
        super(context);
        this.motorPowerPercent = Math.max(0, Math.min(100, motorPowerPercent));
        this.thrustFactor = Math.max(0.5f, Math.min(1.5f, thrustFactor));
        this.gameListener = gameListener;
        density = getResources().getDisplayMetrics().density;
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this);
        setFocusable(true);

        paint.setColor(Color.rgb(220, 241, 252));
        obstaclePaint.setColor(Color.rgb(40, 130, 102));
        dronePaint.setColor(Color.rgb(30, 82, 140));
        textPaint.setColor(Color.rgb(25, 45, 65));
        textPaint.setTextSize(dp(24));
        textPaint.setTypeface(android.graphics.Typeface.create(
                android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD));
        overlayPaint.setColor(Color.argb(175, 8, 24, 38));
    }

    public void resumeGame() {
        activityPaused = false;
        startLoopIfReady();
    }

    public void pauseGame() {
        activityPaused = true;
        stopLoop();
    }

    public void restartGame() {
        synchronized (stateLock) {
            pendingGameState = null;
            resetGameState();
        }
    }

    public void saveGameState(Bundle outState) {
        synchronized (stateLock) {
            outState.putInt(STATE_SCORE, score);
            outState.putFloat(STATE_ELAPSED, elapsedSeconds);
            outState.putFloat(STATE_SPEED, obstacleSpeed);
            outState.putFloat(STATE_DRONE_Y,
                    viewHeight > 0 ? droneY / viewHeight : 0.48f);
            outState.putFloat(STATE_VERTICAL_VELOCITY, verticalVelocity);
            outState.putBoolean(STATE_OVER, gameOver);

            float[] obstaclePositions = new float[obstacles.size() * 2];
            boolean[] obstaclePassed = new boolean[obstacles.size()];
            for (int index = 0; index < obstacles.size(); index++) {
                Obstacle obstacle = obstacles.get(index);
                obstaclePositions[index * 2] =
                        viewWidth > 0 ? obstacle.x / viewWidth : 1f;
                obstaclePositions[index * 2 + 1] =
                        viewHeight > 0 ? obstacle.gapCenter / viewHeight : 0.5f;
                obstaclePassed[index] = obstacle.passed;
            }
            outState.putFloatArray(STATE_OBSTACLE_POSITIONS, obstaclePositions);
            outState.putBooleanArray(STATE_OBSTACLE_PASSED, obstaclePassed);
        }
    }

    public void restoreGameState(Bundle savedState) {
        synchronized (stateLock) {
            if (!savedState.containsKey(STATE_SCORE)) {
                return;
            }
            pendingGameState = new Bundle(savedState);
            if (viewWidth > 0 && viewHeight > 0) {
                applyPendingGameState();
            }
        }
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        surfaceReady = true;
        startLoopIfReady();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        synchronized (stateLock) {
            viewWidth = width;
            viewHeight = height;
            if (width > 0 && height > 0 && pendingGameState != null) {
                applyPendingGameState();
            } else if (obstacles.isEmpty() && width > 0 && height > 0) {
                resetGameState();
            }
        }
    }

    private void applyPendingGameState() {
        Bundle state = pendingGameState;
        if (state == null || viewWidth <= 0 || viewHeight <= 0) {
            return;
        }

        score = state.getInt(STATE_SCORE);
        elapsedSeconds = state.getFloat(STATE_ELAPSED);
        obstacleSpeed = state.getFloat(STATE_SPEED, dp(BASE_SCROLL_SPEED_DP));
        if (obstacleSpeed <= 0) {
            obstacleSpeed = dp(BASE_SCROLL_SPEED_DP);
        }
        droneY = state.getFloat(STATE_DRONE_Y, 0.48f) * viewHeight;
        verticalVelocity = state.getFloat(STATE_VERTICAL_VELOCITY);
        gameOver = state.getBoolean(STATE_OVER);
        gameOverNotified = false;
        touching = false;
        obstacles.clear();

        float[] positions = state.getFloatArray(STATE_OBSTACLE_POSITIONS);
        boolean[] passed = state.getBooleanArray(STATE_OBSTACLE_PASSED);
        if (positions != null) {
            for (int index = 0; index + 1 < positions.length; index += 2) {
                Obstacle obstacle = new Obstacle(
                        positions[index] * viewWidth,
                        positions[index + 1] * viewHeight);
                int obstacleIndex = index / 2;
                obstacle.passed = passed != null
                        && obstacleIndex < passed.length
                        && passed[obstacleIndex];
                obstacles.add(obstacle);
            }
        }
        pendingGameState = null;
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        surfaceReady = false;
        stopLoop();
    }

    private void startLoopIfReady() {
        synchronized (threadLock) {
            if (!surfaceReady || activityPaused || loopRunning) {
                return;
            }
            loopRunning = true;
            gameThread = new Thread(this, "DroneForgeGameLoop");
            gameThread.start();
        }
    }

    private void stopLoop() {
        Thread threadToJoin;
        synchronized (threadLock) {
            loopRunning = false;
            threadToJoin = gameThread;
            gameThread = null;
        }
        if (threadToJoin != null && threadToJoin != Thread.currentThread()) {
            threadToJoin.interrupt();
            try {
                threadToJoin.join();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void run() {
        long previousFrameTime = System.nanoTime();
        while (loopRunning && !Thread.currentThread().isInterrupted()) {
            long frameStart = System.nanoTime();
            float deltaSeconds = Math.min(
                    (frameStart - previousFrameTime) / 1_000_000_000f, 0.05f);
            previousFrameTime = frameStart;

            Canvas canvas = null;
            boolean notifyGameOver = false;
            if (surfaceHolder.getSurface().isValid()) {
                canvas = surfaceHolder.lockCanvas();
            }
            if (canvas != null) {
                try {
                    synchronized (stateLock) {
                        if (!gameOver) {
                            updateGame(deltaSeconds);
                        }
                        drawGame(canvas);
                        if (gameOver && !gameOverNotified) {
                            gameOverNotified = true;
                            notifyGameOver = true;
                        }
                    }
                } finally {
                    surfaceHolder.unlockCanvasAndPost(canvas);
                }
            }

            if (notifyGameOver) {
                mainHandler.post(gameOverNotifier);
            }

            long frameDurationMs = (System.nanoTime() - frameStart) / 1_000_000L;
            long sleepMs = FRAME_DELAY_MS - frameDurationMs;
            if (sleepMs > 0) {
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private void updateGame(float deltaSeconds) {
        if (viewWidth <= 0 || viewHeight <= 0) {
            return;
        }

        elapsedSeconds += deltaSeconds;
        float powerRatio = motorPowerPercent / 70f;
        float climbAcceleration = dp(1100f) * powerRatio * thrustFactor;
        float gravity = dp(GRAVITY_DP);
        if (touching) {
            verticalVelocity -= climbAcceleration * deltaSeconds;
        } else {
            verticalVelocity += gravity * deltaSeconds;
        }

        float maximumClimbSpeed = dp(170f + motorPowerPercent * 2.5f) * thrustFactor;
        verticalVelocity = Math.max(-maximumClimbSpeed,
                Math.min(dp(430f), verticalVelocity));
        droneY += verticalVelocity * deltaSeconds;

        float difficulty = 1f + Math.min(elapsedSeconds * 0.035f, 1.2f);
        obstacleSpeed = dp(BASE_SCROLL_SPEED_DP * difficulty);
        float obstacleWidth = dp(OBSTACLE_WIDTH_DP);
        float gapHeight = dp(GAP_HEIGHT_DP);
        for (Obstacle obstacle : obstacles) {
            obstacle.x -= obstacleSpeed * deltaSeconds;
            if (!obstacle.passed && obstacle.x + obstacleWidth < viewWidth * 0.27f - dp(30f)) {
                obstacle.passed = true;
                score++;
            }
        }

        while (!obstacles.isEmpty()
                && obstacles.get(0).x + obstacleWidth < 0) {
            obstacles.remove(0);
        }
        if (obstacles.isEmpty()
                || obstacles.get(obstacles.size() - 1).x
                < viewWidth - dp(OBSTACLE_SPACING_DP)) {
            float availableHeight = Math.max(0, viewHeight - gapHeight - dp(100f));
            float gapCenter = dp(50f) + gapHeight / 2f
                    + random.nextFloat() * availableHeight;
            obstacles.add(new Obstacle(viewWidth + dp(30f), gapCenter));
        }

        updateDroneBounds();
        float droneHeight = dp(44f);
        if (droneY - droneHeight / 2f < 0 || droneY + droneHeight / 2f > viewHeight) {
            endGame();
            return;
        }

        float gapTopOffset = gapHeight / 2f;
        for (Obstacle obstacle : obstacles) {
            int left = Math.round(obstacle.x);
            int right = Math.round(obstacle.x + obstacleWidth);
            int gapTop = Math.round(obstacle.gapCenter - gapTopOffset);
            int gapBottom = Math.round(obstacle.gapCenter + gapTopOffset);

            obstacleBounds.set(left, 0, right, gapTop);
            if (intersects(droneBounds, obstacleBounds)) {
                endGame();
                return;
            }
            obstacleBounds.set(left, gapBottom, right, viewHeight);
            if (intersects(droneBounds, obstacleBounds)) {
                endGame();
                return;
            }
        }
    }

    private boolean intersects(Rect first, Rect second) {
        Rect intersection = new Rect(first);
        return intersection.intersect(second);
    }

    private void updateDroneBounds() {
        float droneX = viewWidth * 0.27f;
        droneBounds.set(
                Math.round(droneX - dp(32f)),
                Math.round(droneY - dp(22f)),
                Math.round(droneX + dp(32f)),
                Math.round(droneY + dp(22f)));
    }

    private void drawGame(Canvas canvas) {
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        canvas.drawRect(0, 0, width, height, paint);

        float obstacleWidth = dp(OBSTACLE_WIDTH_DP);
        float gapHeight = dp(GAP_HEIGHT_DP);
        float gapTopOffset = gapHeight / 2f;
        for (Obstacle obstacle : obstacles) {
            float left = obstacle.x;
            float right = left + obstacleWidth;
            canvas.drawRect(left, 0, right,
                    obstacle.gapCenter - gapTopOffset, obstaclePaint);
            canvas.drawRect(left, obstacle.gapCenter + gapTopOffset,
                    right, height, obstaclePaint);
        }

        drawDrone(canvas, width * 0.27f, droneY);
        canvas.drawText(LanguageManager.getString(getContext(),
                com.example.droneforge.R.string.game_score, score),
                dp(16f), dp(36f), textPaint);
        canvas.drawText(LanguageManager.getString(getContext(),
                com.example.droneforge.R.string.game_motor_power, motorPowerPercent),
                dp(16f), dp(64f), textPaint);

        if (gameOver) {
            drawGameOver(canvas, width, height);
        }
    }

    private void drawDrone(Canvas canvas, float centerX, float centerY) {
        float armX = dp(31f);
        float armY = dp(20f);
        float motorRadius = dp(8f);
        float rotorHalfLength = dp(14f);

        dronePaint.setStrokeWidth(dp(5f));
        dronePaint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(centerX, centerY, centerX - armX, centerY - armY, dronePaint);
        canvas.drawLine(centerX, centerY, centerX + armX, centerY - armY, dronePaint);
        canvas.drawLine(centerX, centerY, centerX - armX, centerY + armY, dronePaint);
        canvas.drawLine(centerX, centerY, centerX + armX, centerY + armY, dronePaint);

        dronePaint.setStyle(Paint.Style.FILL);
        canvas.drawRect(centerX - dp(19f), centerY - dp(12f),
                centerX + dp(19f), centerY + dp(12f), dronePaint);
        drawPropeller(canvas, centerX - armX, centerY - armY, motorRadius, rotorHalfLength);
        drawPropeller(canvas, centerX + armX, centerY - armY, motorRadius, rotorHalfLength);
        drawPropeller(canvas, centerX - armX, centerY + armY, motorRadius, rotorHalfLength);
        drawPropeller(canvas, centerX + armX, centerY + armY, motorRadius, rotorHalfLength);
    }

    private void drawPropeller(Canvas canvas, float x, float y,
                               float motorRadius, float rotorHalfLength) {
        canvas.drawCircle(x, y, motorRadius, dronePaint);
        dronePaint.setStrokeWidth(dp(2f));
        canvas.drawLine(x - rotorHalfLength, y, x + rotorHalfLength, y, dronePaint);
        canvas.drawLine(x, y - rotorHalfLength, x, y + rotorHalfLength, dronePaint);
        dronePaint.setStrokeWidth(dp(5f));
    }

    private void drawGameOver(Canvas canvas, int width, int height) {
        canvas.drawRect(0, 0, width, height, overlayPaint);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(dp(34f));
        canvas.drawText(getResources().getString(
                com.example.droneforge.R.string.game_over), width / 2f, height * 0.42f, textPaint);
        textPaint.setTextSize(dp(24f));
        canvas.drawText(LanguageManager.getString(getContext(),
                com.example.droneforge.R.string.game_score, score),
                width / 2f, height * 0.49f, textPaint);

        float buttonWidth = dp(210f);
        float buttonHeight = dp(58f);
        float buttonLeft = (width - buttonWidth) / 2f;
        float buttonTop = height * 0.55f;
        restartButtonBounds.set(buttonLeft, buttonTop,
                buttonLeft + buttonWidth, buttonTop + buttonHeight);
        paint.setColor(Color.rgb(30, 120, 185));
        canvas.drawRoundRect(restartButtonBounds, dp(12f), dp(12f), paint);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(dp(21f));
        canvas.drawText(getResources().getString(
                com.example.droneforge.R.string.game_restart),
                width / 2f, buttonTop + buttonHeight * 0.64f, textPaint);
        textPaint.setColor(Color.rgb(25, 45, 65));
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTextSize(dp(24f));
        paint.setColor(Color.rgb(220, 241, 252));
    }

    private void endGame() {
        gameOver = true;
        touching = false;
        verticalVelocity = 0;
    }

    private void resetGameState() {
        score = 0;
        elapsedSeconds = 0;
        obstacleSpeed = dp(BASE_SCROLL_SPEED_DP);
        verticalVelocity = 0;
        touching = false;
        gameOver = false;
        gameOverNotified = false;
        obstacles.clear();
        if (viewWidth > 0 && viewHeight > 0) {
            droneY = viewHeight * 0.48f;
            obstacles.add(new Obstacle(viewWidth + dp(200f), viewHeight * 0.48f));
        }
    }

    private float dp(float value) {
        return value * density;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        synchronized (stateLock) {
            if (gameOver) {
                if (event.getAction() == MotionEvent.ACTION_DOWN
                        && restartButtonBounds.contains(event.getX(), event.getY())) {
                    resetGameState();
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    performClick();
                }
                return true;
            }

            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                touching = true;
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP
                    || event.getAction() == MotionEvent.ACTION_CANCEL) {
                touching = false;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    performClick();
                }
                return true;
            }
            return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private static class Obstacle {
        private float x;
        private final float gapCenter;
        private boolean passed;

        private Obstacle(float x, float gapCenter) {
            this.x = x;
            this.gapCenter = gapCenter;
        }
    }
}
