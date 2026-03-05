package com.xixi.battle;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.LinearInterpolator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LooiFaceView extends View {
    // Eye colors from Figma
    private static final int EYE_COLOR = Color.parseColor("#61e6f9");
    private static final int EYE_GLOW_COLOR = Color.parseColor("#0100a5");
    private static final int BACKGROUND_COLOR = Color.parseColor("#111317");

    private Paint eyePaint;
    private Paint glowPaint;
    private Paint backgroundPaint;
    private Paint pupilPaint;
    private Paint highlightPaint;
    private Paint mouthPaint;
    private Paint browPaint;

    // Eye dimensions
    private float eyeWidth = 150f;
    private float eyeHeight = 150f;
    private float eyeSpacing = 80f;

    // Eye positions
    private float leftEyeX, leftEyeY;
    private float rightEyeX, rightEyeY;

    // Pupil positions
    private float leftPupilX = 0, leftPupilY = 0;
    private float rightPupilX = 0, rightPupilY = 0;

    // Animation values
    private float eyeScaleX = 1f;
    private float eyeScaleY = 1f;
    private float eyeSpacingFactor = 1f;
    private float blinkProgress = 0f;
    private float mouthOpenness = 0f;
    private float browRaise = 0f;
    private float eyeSquint = 0f;
    private float colorShift = 0f;
    private float shakeOffset = 0f;
    private float spiralAngle = 0f;

    // Current expression
    private int currentExpression = 0;
    private AnimatorSet currentAnimatorSet;
    private Random random = new Random();

    // Expression names
    public static final String[] EXPRESSION_NAMES = {
        "Normal", "Happy", "Sad", "Angry", "Surprised",
        "Sleepy", "Excited", "Confused", "Love", "Cool",
        "Silly", "Scared", "Tired", "Determined", "Playful",
        "Winking", "Dizzy", "Suspicious", "Shocked", "Peaceful",
        "Curious", "Grumpy", "Bored", "Hypnotized", "Glitch"
    };

    // Expression types
    public static final int EXPRESSION_NORMAL = 0;
    public static final int EXPRESSION_HAPPY = 1;
    public static final int EXPRESSION_SAD = 2;
    public static final int EXPRESSION_ANGRY = 3;
    public static final int EXPRESSION_SURPRISED = 4;
    public static final int EXPRESSION_SLEEPY = 5;
    public static final int EXPRESSION_EXCITED = 6;
    public static final int EXPRESSION_CONFUSED = 7;
    public static final int EXPRESSION_LOVE = 8;
    public static final int EXPRESSION_COOL = 9;
    public static final int EXPRESSION_SILLY = 10;
    public static final int EXPRESSION_SCARED = 11;
    public static final int EXPRESSION_TIRED = 12;
    public static final int EXPRESSION_DETERMINED = 13;
    public static final int EXPRESSION_PLAYFUL = 14;
    public static final int EXPRESSION_WINKING = 15;
    public static final int EXPRESSION_DIZZY = 16;
    public static final int EXPRESSION_SUSPICIOUS = 17;
    public static final int EXPRESSION_SHOCKED = 18;
    public static final int EXPRESSION_PEACEFUL = 19;
    public static final int EXPRESSION_CURIOUS = 20;
    public static final int EXPRESSION_GRUMPY = 21;
    public static final int EXPRESSION_BORED = 22;
    public static final int EXPRESSION_HYPNOTIZED = 23;
    public static final int EXPRESSION_GLITCH = 24;

    public LooiFaceView(Context context) {
        super(context);
        init();
    }

    public LooiFaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LooiFaceView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setColor(BACKGROUND_COLOR);

        eyePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        eyePaint.setStyle(Paint.Style.FILL);

        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setStyle(Paint.Style.FILL);

        pupilPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pupilPaint.setColor(EYE_GLOW_COLOR);
        pupilPaint.setStyle(Paint.Style.FILL);

        highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        highlightPaint.setColor(Color.WHITE);
        highlightPaint.setStyle(Paint.Style.FILL);

        mouthPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mouthPaint.setColor(EYE_COLOR);
        mouthPaint.setStyle(Paint.Style.STROKE);
        mouthPaint.setStrokeWidth(8f);
        mouthPaint.setStrokeCap(Paint.Cap.ROUND);

        browPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        browPaint.setColor(EYE_COLOR);
        browPaint.setStyle(Paint.Style.STROKE);
        browPaint.setStrokeWidth(5f);
        browPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float centerX = w / 2f;
        eyeSpacing = w * 0.15f;
        eyeWidth = w * 0.18f;
        eyeHeight = w * 0.18f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);

        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;

        leftEyeX = centerX - eyeSpacing * eyeSpacingFactor;
        rightEyeX = centerX + eyeSpacing * eyeSpacingFactor;
        leftEyeY = centerY - 50;
        rightEyeY = centerY - 50;

        // Apply shake
        if (shakeOffset != 0) {
            float shake = (float) (Math.sin(System.currentTimeMillis() / 20.0) * 5);
            leftEyeX += shake;
            rightEyeX += shake;
        }

        float effectiveEyeHeight = eyeHeight * eyeScaleY * (1f - blinkProgress);

        drawEye(canvas, leftEyeX + leftPupilX, leftEyeY + leftPupilY,
                eyeWidth * eyeScaleX, effectiveEyeHeight);

        drawEye(canvas, rightEyeX + rightPupilX, rightEyeY + rightPupilY,
                eyeWidth * eyeScaleX, effectiveEyeHeight);

        drawMouth(canvas, centerX, centerY + 120);
        drawEyebrows(canvas, centerX, centerY - 80);
    }

    private void drawEye(Canvas canvas, float x, float y, float width, float height) {
        // Eye glow
        glowPaint.setShader(new RadialGradient(x, y, width * 1.2f,
                new int[]{EYE_GLOW_COLOR, Color.TRANSPARENT},
                new float[]{0.3f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawOval(x - width * 0.6f, y - height * 0.6f,
                x + width * 0.6f, y + height * 0.6f, glowPaint);

        // Main eye with color shift
        int color = shiftColor(EYE_COLOR, colorShift);
        eyePaint.setShader(new RadialGradient(x, y - height * 0.2f, width,
                new int[]{lightenColor(color, 0.5f), color, darkenColor(color, 0.3f)},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawOval(x - width / 2f, y - height / 2f,
                x + width / 2f, y + height / 2f, eyePaint);

        // Squint effect
        if (eyeSquint > 0) {
            Paint squintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            squintPaint.setColor(BACKGROUND_COLOR);
            squintPaint.setStyle(Paint.Style.FILL);
            float squintHeight = height * eyeSquint * 0.3f;
            canvas.drawOval(x - width / 2f, y - squintHeight,
                    x + width / 2f, y + squintHeight, squintPaint);
        }

        // Pupil
        float pupilSize = Math.min(width, height) * 0.35f;
        canvas.drawCircle(x, y, pupilSize, pupilPaint);

        // Highlight
        float highlightSize = pupilSize * 0.4f;
        canvas.drawCircle(x - pupilSize * 0.3f, y - pupilSize * 0.3f, highlightSize, highlightPaint);
    }

    private void drawMouth(Canvas canvas, float centerX, float centerY) {
        mouthPaint.setStrokeWidth(6f + mouthOpenness * 4f);

        switch (currentExpression) {
            case EXPRESSION_HAPPY:
            case EXPRESSION_EXCITED:
            case EXPRESSION_LOVE:
                RectF smileRect = new RectF(centerX - 60, centerY - 40, centerX + 60, centerY + 40);
                canvas.drawArc(smileRect, 0, 180, false, mouthPaint);
                break;

            case EXPRESSION_SAD:
            case EXPRESSION_TIRED:
                RectF frownRect = new RectF(centerX - 50, centerY - 30, centerX + 50, centerY + 50);
                canvas.drawArc(frownRect, 180, 180, false, mouthPaint);
                break;

            case EXPRESSION_SURPRISED:
            case EXPRESSION_SHOCKED:
            case EXPRESSION_HYPNOTIZED:
                mouthPaint.setStyle(Paint.Style.FILL);
                float mouthRadius = 15f + mouthOpenness * 20f;
                canvas.drawCircle(centerX, centerY, mouthRadius, mouthPaint);
                mouthPaint.setStyle(Paint.Style.STROKE);
                break;

            case EXPRESSION_ANGRY:
            case EXPRESSION_GRUMPY:
                canvas.drawLine(centerX - 40, centerY + 10, centerX + 40, centerY + 10, mouthPaint);
                break;

            case EXPRESSION_CONFUSED:
            case EXPRESSION_SILLY:
                canvas.drawLine(centerX - 50, centerY - 10, centerX - 20, centerY + 10, mouthPaint);
                canvas.drawLine(centerX - 20, centerY + 10, centerX + 20, centerY - 10, mouthPaint);
                canvas.drawLine(centerX + 20, centerY - 10, centerX + 50, centerY + 10, mouthPaint);
                break;

            case EXPRESSION_COOL:
                canvas.drawLine(centerX - 40, centerY + 5, centerX + 30, centerY - 5, mouthPaint);
                break;

            case EXPRESSION_SCARED:
                float shakeOffset = (float) (Math.random() * 4 - 2);
                canvas.drawCircle(centerX + shakeOffset, centerY, 12f, mouthPaint);
                break;

            case EXPRESSION_DETERMINED:
                canvas.drawLine(centerX - 45, centerY, centerX + 45, centerY, mouthPaint);
                break;

            case EXPRESSION_PLAYFUL:
                mouthPaint.setStyle(Paint.Style.FILL);
                canvas.drawRect(centerX - 30, centerY - 5, centerX + 30, centerY + 25, mouthPaint);
                mouthPaint.setStyle(Paint.Style.STROKE);
                canvas.drawLine(centerX - 30, centerY - 5, centerX + 30, centerY - 5, mouthPaint);
                break;

            case EXPRESSION_WINKING:
                if (blinkProgress < 0.5f) {
                    RectF winkRect = new RectF(centerX - 35, centerY - 25, centerX + 35, centerY + 25);
                    canvas.drawArc(winkRect, 0, 180, false, mouthPaint);
                }
                break;

            case EXPRESSION_DIZZY:
                for (int i = 0; i < 3; i++) {
                    float offset = (float) (Math.sin(System.currentTimeMillis() / 100.0 + i) * 10);
                    canvas.drawCircle(centerX + offset, centerY, 8f + i * 5, mouthPaint);
                }
                break;

            case EXPRESSION_PEACEFUL:
            case EXPRESSION_SLEEPY:
                RectF peacefulRect = new RectF(centerX - 25, centerY - 15, centerX + 25, centerY + 15);
                canvas.drawArc(peacefulRect, 0, 180, false, mouthPaint);
                break;

            case EXPRESSION_CURIOUS:
                mouthPaint.setStyle(Paint.Style.STROKE);
                canvas.drawCircle(centerX, centerY, 10f, mouthPaint);
                break;

            case EXPRESSION_BORED:
                canvas.drawLine(centerX - 40, centerY + 5, centerX + 40, centerY + 5, mouthPaint);
                break;

            case EXPRESSION_GLITCH:
                float glitchOffset = random.nextInt(20) - 10;
                mouthPaint.setColor(shiftColor(EYE_COLOR, (float) random.nextDouble()));
                canvas.drawLine(centerX - 40 + glitchOffset, centerY,
                        centerX + 40 + glitchOffset, centerY, mouthPaint);
                mouthPaint.setColor(EYE_COLOR);
                break;

            default:
                RectF defaultRect = new RectF(centerX - 40, centerY - 25, centerX + 40, centerY + 25);
                canvas.drawArc(defaultRect, 0, 180, false, mouthPaint);
                break;
        }
    }

    private void drawEyebrows(Canvas canvas, float centerX, float y) {
        float browY = y - 40 + browRaise * 30;

        switch (currentExpression) {
            case EXPRESSION_ANGRY:
            case EXPRESSION_GRUMPY:
                canvas.drawLine(leftEyeX - 30, browY + 10, leftEyeX + 30, browY - 5, browPaint);
                canvas.drawLine(rightEyeX - 30, browY - 5, rightEyeX + 30, browY + 10, browPaint);
                break;

            case EXPRESSION_SURPRISED:
            case EXPRESSION_SHOCKED:
            case EXPRESSION_HYPNOTIZED:
                canvas.drawLine(leftEyeX - 35, browY - 20, leftEyeX + 35, browY - 20, browPaint);
                canvas.drawLine(rightEyeX - 35, browY - 20, rightEyeX + 35, browY - 20, browPaint);
                break;

            case EXPRESSION_SAD:
            case EXPRESSION_TIRED:
                canvas.drawLine(leftEyeX - 30, browY + 5, leftEyeX + 30, browY - 10, browPaint);
                canvas.drawLine(rightEyeX - 30, browY - 10, rightEyeX + 30, browY + 5, browPaint);
                break;

            case EXPRESSION_CURIOUS:
                canvas.drawLine(leftEyeX - 30, browY, leftEyeX + 30, browY, browPaint);
                canvas.drawLine(rightEyeX - 30, browY - 15, rightEyeX + 30, browY - 15, browPaint);
                break;

            case EXPRESSION_COOL:
                canvas.drawLine(leftEyeX - 30, browY, leftEyeX + 30, browY, browPaint);
                canvas.drawLine(rightEyeX - 35, browY - 20, rightEyeX + 25, browY - 20, browPaint);
                break;

            default:
                if (browRaise != 0) {
                    canvas.drawLine(leftEyeX - 35, browY, leftEyeX + 35, browY, browPaint);
                    canvas.drawLine(rightEyeX - 35, browY, rightEyeX + 35, browY, browPaint);
                }
                break;
        }
    }

    private int shiftColor(int color, float amount) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[0] = (hsv[0] + amount * 360) % 360;
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    private int lightenColor(int color, float amount) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] = Math.min(1f, hsv[2] + amount);
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    private int darkenColor(int color, float amount) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] = Math.max(0, hsv[2] - amount);
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    public void setExpression(int expression) {
        if (currentAnimatorSet != null) {
            currentAnimatorSet.cancel();
        }

        currentExpression = expression;
        currentAnimatorSet = new AnimatorSet();
        List<android.animation.Animator> animators = new ArrayList<>();

        resetValues();

        switch (expression) {
            case EXPRESSION_NORMAL:
                animators.add(createScaleXAnim(1f, 3000, true, 0.05f));
                animators.add(createScaleYAnim(1f, 3000, true, 0.05f));
                animators.add(createBlinkAnim(4000));
                break;

            case EXPRESSION_HAPPY:
                animators.add(createScaleXAnim(1.1f, 500, false, 0));
                animators.add(createScaleYAnim(1.1f, 500, false, 0));
                animators.add(createSquintAnim(0.3f, 800));
                animators.add(createBlinkAnim(3000));
                animators.add(createPupilYAnim(-10, 1000));
                break;

            case EXPRESSION_SAD:
                animators.add(createScaleYAnim(0.85f, 600, false, 0));
                animators.add(createBrowAnim(-0.5f, 1000));
                animators.add(createPupilYAnim(15, 1000));
                animators.add(createBlinkAnim(5000));
                break;

            case EXPRESSION_ANGRY:
                animators.add(createScaleXAnim(0.7f, 400, false, 0));
                animators.add(createScaleYAnim(0.9f, 400, false, 0));
                animators.add(createBrowAnim(0.8f, 500));
                animators.add(createPupilYAnim(5, 500));
                animators.add(createBlinkAnim(6000));
                break;

            case EXPRESSION_SURPRISED:
                animators.add(createScaleXAnim(1.3f, 300, false, 0));
                animators.add(createScaleYAnim(1.4f, 300, false, 0));
                animators.add(createBrowAnim(1f, 300));
                animators.add(createMouthAnim(1f, 500));
                animators.add(createBlinkAnim(7000));
                break;

            case EXPRESSION_SLEEPY:
                animators.add(createBlinkAnim(0.7f, 2000));
                animators.add(createScaleYAnim(0.6f, 1000, false, 0));
                animators.add(createBrowAnim(-0.3f, 1000));
                animators.add(createPupilYAnim(20, 2000));
                break;

            case EXPRESSION_EXCITED:
                animators.add(createBounceAnim());
                animators.add(createScaleXAnim(1.15f, 300, false, 0));
                animators.add(createScaleYAnim(1.2f, 300, false, 0));
                animators.add(createPupilYAnim(-15, 200));
                animators.add(createColorShiftAnim(0.1f));
                animators.add(createBlinkAnim(2000));
                break;

            case EXPRESSION_CONFUSED:
                animators.add(createSpacingAnim(1.2f, 500));
                animators.add(createSquintAnim(0.2f, 600));
                animators.add(createPupilXAnim(-20, 400));
                animators.add(createBlinkAnim(4000));
                break;

            case EXPRESSION_LOVE:
                animators.add(createScaleXAnim(1.1f, 500, false, 0));
                animators.add(createScaleYAnim(1.1f, 500, false, 0));
                animators.add(createSquintAnim(0.5f, 500));
                animators.add(createPupilYAnim(-8, 500));
                animators.add(createColorShiftAnim(0.15f));
                animators.add(createBlinkAnim(3500));
                break;

            case EXPRESSION_COOL:
                animators.add(createBrowAnim(0.5f, 500));
                animators.add(createPupilXAnim(15, 500));
                animators.add(createSpacingAnim(1.1f, 500));
                animators.add(createBlinkAnim(5000));
                break;

            case EXPRESSION_SILLY:
                animators.add(createScaleXAnim(0.9f, 300, false, 0));
                animators.add(createPupilMoveAnim(0, 0, 200));
                animators.add(createBlinkAnim(2500));
                break;

            case EXPRESSION_SCARED:
                animators.add(createScaleXAnim(1.25f, 200, false, 0));
                animators.add(createScaleYAnim(1.3f, 200, false, 0));
                animators.add(createShakeAnim());
                animators.add(createBlinkAnim(2000));
                break;

            case EXPRESSION_TIRED:
                animators.add(createScaleYAnim(0.7f, 800, false, 0));
                animators.add(createBlinkAnim(0.5f, 1500));
                animators.add(createBrowAnim(-0.4f, 800));
                animators.add(createPupilYAnim(10, 1000));
                animators.add(createBlinkAnim(8000));
                break;

            case EXPRESSION_DETERMINED:
                animators.add(createScaleXAnim(0.85f, 400, false, 0));
                animators.add(createBrowAnim(0.6f, 400));
                animators.add(createPupilYAnim(-5, 500));
                animators.add(createBlinkAnim(4500));
                break;

            case EXPRESSION_PLAYFUL:
                animators.add(createBounceAnim());
                animators.add(createBlinkAnim(0.8f, 200));
                animators.add(createPupilYAnim(-12, 300));
                animators.add(createBlinkAnim(2200));
                break;

            case EXPRESSION_WINKING:
                animators.add(createWinkAnim());
                animators.add(createPupilYAnim(-5, 500));
                animators.add(createBlinkAnim(3000));
                break;

            case EXPRESSION_DIZZY:
                animators.add(createSpiralAnim());
                animators.add(createScaleXAnim(1.1f, 500, false, 0));
                animators.add(createScaleYAnim(0.9f, 500, false, 0));
                break;

            case EXPRESSION_SUSPICIOUS:
                animators.add(createScaleXAnim(0.75f, 500, false, 0));
                animators.add(createSpacingAnim(0.9f, 500));
                animators.add(createPupilXAnim(-8, 500));
                animators.add(createBlinkAnim(5500));
                break;

            case EXPRESSION_SHOCKED:
                animators.add(createScaleXAnim(1.4f, 150, false, 0));
                animators.add(createScaleYAnim(1.5f, 150, false, 0));
                animators.add(createMouthAnim(1f, 200));
                animators.add(createShakeAnim());
                animators.add(createBlinkAnim(6000));
                break;

            case EXPRESSION_PEACEFUL:
                animators.add(createScaleYAnim(0.9f, 800, false, 0));
                animators.add(createBrowAnim(-0.2f, 800));
                animators.add(createPupilYAnim(5, 1000));
                animators.add(createScaleYAnim(1f, 4000, true, 0.03f));
                animators.add(createBlinkAnim(5000));
                break;

            case EXPRESSION_CURIOUS:
                animators.add(createScaleXAnim(1.1f, 400, false, 0));
                animators.add(createBrowAnim(0.3f, 500));
                animators.add(createSpacingAnim(1.15f, 400));
                animators.add(createPupilMoveAnim(10, -8, 400));
                animators.add(createBlinkAnim(3500));
                break;

            case EXPRESSION_GRUMPY:
                animators.add(createScaleXAnim(0.8f, 400, false, 0));
                animators.add(createScaleYAnim(0.85f, 400, false, 0));
                animators.add(createBrowAnim(0.9f, 400));
                animators.add(createSpacingAnim(0.95f, 400));
                animators.add(createBlinkAnim(5000));
                break;

            case EXPRESSION_BORED:
                animators.add(createScaleYAnim(0.75f, 600, false, 0));
                animators.add(createPupilYAnim(15, 500));
                animators.add(createEyeRollAnim());
                animators.add(createBlinkAnim(7000));
                break;

            case EXPRESSION_HYPNOTIZED:
                animators.add(createScaleXAnim(1.2f, 400, false, 0));
                animators.add(createScaleYAnim(1.1f, 400, false, 0));
                animators.add(createSpiralAnim());
                animators.add(createMouthAnim(1f, 400));
                break;

            case EXPRESSION_GLITCH:
                animators.add(createGlitchAnim());
                animators.add(createColorShiftAnim(0.3f));
                animators.add(createShakeAnim());
                break;
        }

        if (!animators.isEmpty()) {
            currentAnimatorSet.playTogether(animators);
            currentAnimatorSet.start();
        }

        invalidate();
    }

    private void resetValues() {
        eyeScaleX = 1f;
        eyeScaleY = 1f;
        eyeSpacingFactor = 1f;
        blinkProgress = 0f;
        browRaise = 0f;
        eyeSquint = 0f;
        colorShift = 0f;
        leftPupilX = 0;
        leftPupilY = 0;
        rightPupilX = 0;
        rightPupilY = 0;
        mouthOpenness = 0f;
        shakeOffset = 0f;
        spiralAngle = 0f;
    }

    // Animation creators
    private ObjectAnimator createScaleXAnim(float target, long duration, boolean repeat, float amplitude) {
        ObjectAnimator anim;
        if (repeat) {
            anim = ObjectAnimator.ofFloat(this, "eyeScaleX", 1f, 1f + amplitude, 1f);
            anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.setRepeatMode(ValueAnimator.REVERSE);
        } else {
            anim = ObjectAnimator.ofFloat(this, "eyeScaleX", eyeScaleX, target);
        }
        anim.setDuration(duration);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        return anim;
    }

    private ObjectAnimator createScaleYAnim(float target, long duration, boolean repeat, float amplitude) {
        ObjectAnimator anim;
        if (repeat) {
            anim = ObjectAnimator.ofFloat(this, "eyeScaleY", 1f, 1f + amplitude, 1f);
            anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.setRepeatMode(ValueAnimator.REVERSE);
        } else {
            anim = ObjectAnimator.ofFloat(this, "eyeScaleY", eyeScaleY, target);
        }
        anim.setDuration(duration);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        return anim;
    }

    private ObjectAnimator createBlinkAnim(long interval) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "blinkTemp", 0f);
        anim.setDuration(interval);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        return anim;
    }

    private ObjectAnimator createBlinkAnim(float target, long duration) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "blinkProgress", blinkProgress, target);
        anim.setDuration(duration);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        return anim;
    }

    private ObjectAnimator createSquintAnim(float target, long duration) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "eyeSquint", 0f, target);
        anim.setDuration(duration);
        return anim;
    }

    private ObjectAnimator createBrowAnim(float target, long duration) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "browRaise", browRaise, target);
        anim.setDuration(duration);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        return anim;
    }

    private ObjectAnimator createPupilXAnim(float target, long duration) {
        ObjectAnimator left = ObjectAnimator.ofFloat(this, "leftPupilX", leftPupilX, target);
        ObjectAnimator right = ObjectAnimator.ofFloat(this, "rightPupilX", rightPupilX, target * 0.8f);
        left.setDuration(duration);
        right.setDuration(duration);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(left, right);
        return left;
    }

    private ObjectAnimator createPupilYAnim(float target, long duration) {
        ObjectAnimator left = ObjectAnimator.ofFloat(this, "leftPupilY", leftPupilY, target);
        ObjectAnimator right = ObjectAnimator.ofFloat(this, "rightPupilY", rightPupilY, target * 0.8f);
        left.setDuration(duration);
        right.setDuration(duration);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(left, right);
        return left;
    }

    private ObjectAnimator createPupilMoveAnim(float targetX, float targetY, long duration) {
        ObjectAnimator leftX = ObjectAnimator.ofFloat(this, "leftPupilX", leftPupilX, targetX);
        ObjectAnimator leftY = ObjectAnimator.ofFloat(this, "leftPupilY", leftPupilY, targetY);
        ObjectAnimator rightX = ObjectAnimator.ofFloat(this, "rightPupilX", rightPupilX, targetX * 0.8f);
        ObjectAnimator rightY = ObjectAnimator.ofFloat(this, "rightPupilY", rightPupilY, targetY * 0.8f);
        leftX.setDuration(duration);
        leftY.setDuration(duration);
        rightX.setDuration(duration);
        rightY.setDuration(duration);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(leftX, leftY, rightX, rightY);
        return leftX;
    }

    private ObjectAnimator createMouthAnim(float target, long duration) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "mouthOpenness", mouthOpenness, target);
        anim.setDuration(duration);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        return anim;
    }

    private ObjectAnimator createSpacingAnim(float target, long duration) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "eyeSpacingFactor", eyeSpacingFactor, target);
        anim.setDuration(duration);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        return anim;
    }

    private ObjectAnimator createColorShiftAnim(float target) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "colorShift", 0f, target);
        anim.setDuration(800);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setRepeatMode(ValueAnimator.REVERSE);
        return anim;
    }

    private ObjectAnimator createShakeAnim() {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "shakeOffset", 0f, 1f);
        anim.setDuration(200);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        return anim;
    }

    private ObjectAnimator createSpiralAnim() {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "spiralAngle", 0f, 360f);
        anim.setDuration(2000);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setInterpolator(new LinearInterpolator());
        return anim;
    }

    private ObjectAnimator createBounceAnim() {
        AnimatorSet set = new AnimatorSet();
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(this, "eyeScaleX", 1f, 1.2f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(this, "eyeScaleY", 1f, 1.2f, 1f);
        scaleX.setDuration(400);
        scaleY.setDuration(400);
        scaleX.setInterpolator(new BounceInterpolator());
        scaleY.setInterpolator(new BounceInterpolator());
        set.playTogether(scaleX, scaleY);
        return scaleX;
    }

    private ObjectAnimator createWinkAnim() {
        ObjectAnimator left = ObjectAnimator.ofFloat(this, "blinkProgress", 0f, 1f, 0f);
        left.setDuration(600);
        return left;
    }

    private ObjectAnimator createEyeRollAnim() {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "pupilRollTemp", 0f, 1f);
        anim.setDuration(1500);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        return anim;
    }

    private ObjectAnimator createGlitchAnim() {
        ObjectAnimator anim = ObjectAnimator.ofFloat(this, "glitchTemp", 0f, 1f);
        anim.setDuration(50);
        anim.setRepeatCount(20);
        return anim;
    }

    // Property setters
    public void setEyeScaleX(float scale) {
        this.eyeScaleX = scale;
        invalidate();
    }

    public void setEyeScaleY(float scale) {
        this.eyeScaleY = scale;
        invalidate();
    }

    public void setEyeSpacingFactor(float factor) {
        this.eyeSpacingFactor = factor;
        invalidate();
    }

    public void setBlinkProgress(float progress) {
        this.blinkProgress = progress;
        invalidate();
    }

    public void setBrowRaise(float raise) {
        this.browRaise = raise;
        invalidate();
    }

    public void setEyeSquint(float squint) {
        this.eyeSquint = squint;
        invalidate();
    }

    public void setColorShift(float shift) {
        this.colorShift = shift;
        invalidate();
    }

    public void setLeftPupilX(float x) {
        this.leftPupilX = x;
        invalidate();
    }

    public void setLeftPupilY(float y) {
        this.leftPupilY = y;
        invalidate();
    }

    public void setRightPupilX(float x) {
        this.rightPupilX = x;
        invalidate();
    }

    public void setRightPupilY(float y) {
        this.rightPupilY = y;
        invalidate();
    }

    public void setMouthOpenness(float openness) {
        this.mouthOpenness = openness;
        invalidate();
    }

    public void setShakeOffset(float offset) {
        this.shakeOffset = offset;
        invalidate();
    }

    public void setSpiralAngle(float angle) {
        this.spiralAngle = angle;
        float radius = 15f;
        leftPupilX = (float) (Math.cos(Math.toRadians(angle)) * radius);
        leftPupilY = (float) (Math.sin(Math.toRadians(angle)) * radius);
        rightPupilX = (float) (Math.cos(Math.toRadians(angle + 180)) * radius);
        rightPupilY = (float) (Math.sin(Math.toRadians(angle + 180)) * radius);
        invalidate();
    }

    // Temp getters for animations
    public float getBlinkTemp() { return 0; }
    public void setBlinkTemp(float v) {
        if (v > 0.8f) {
            this.blinkProgress = (v - 0.8f) * 5;
        } else {
            this.blinkProgress = 0;
        }
        invalidate();
    }

    public float getPupilRollTemp() { return 0; }
    public void setPupilRollTemp(float v) {
        leftPupilY = -15f;
        rightPupilY = -15f;
        invalidate();
    }

    public float getGlitchTemp() { return 0; }
    public void setGlitchTemp(float v) {
        if (currentExpression == EXPRESSION_GLITCH) {
            leftPupilX = random.nextInt(30) - 15;
            rightPupilX = random.nextInt(30) - 15;
            leftPupilY = random.nextInt(20) - 10;
            rightPupilY = random.nextInt(20) - 10;
            eyeScaleX = 0.8f + random.nextFloat() * 0.4f;
            eyeScaleY = 0.8f + random.nextFloat() * 0.4f;
        }
        invalidate();
    }

    public int getCurrentExpression() {
        return currentExpression;
    }

    public String getCurrentExpressionName() {
        return EXPRESSION_NAMES[currentExpression];
    }

    public void nextExpression() {
        currentExpression = (currentExpression + 1) % EXPRESSION_NAMES.length;
        setExpression(currentExpression);
    }

    public void randomExpression() {
        currentExpression = random.nextInt(EXPRESSION_NAMES.length);
        setExpression(currentExpression);
    }
}
