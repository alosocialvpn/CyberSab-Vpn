package com.cybersabvpn.sabdevz.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.LinearInterpolator;
import com.cybersabvpn.sabdevz.R;

/**
 * Optimized RotateLoading View
 * Fixed UI lag by removing Thread.sleep() from onDraw()
 */
public class RotateLoading extends View {

    private final int DEFAULT_COLOR = Color.WHITE;
    private final int DEFAULT_WIDTH = 6;
    private final int DEFAULT_SHADOW_POSITION = 2;
    private final boolean DEFAULT_VISIBLE = false; // Changed to false by default

    private int color = DEFAULT_COLOR;
    private int width = dpToPx(DEFAULT_WIDTH);
    private int shadowOffset = dpToPx(DEFAULT_SHADOW_POSITION);
    private boolean isStart = DEFAULT_VISIBLE;

    private final Paint mPaint = new Paint();
    private RectF loadingRectF;
    private RectF shadowRectF;

    private float rotateDegrees = 0;
    private float arc = 10;
    private boolean changeBigger = true;

    private ValueAnimator rotateAnimator;

    public RotateLoading(Context context) {
        this(context, null);
    }

    public RotateLoading(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RotateLoading(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        obtainStyleAttrs(attrs);
        initView();
    }

    private void obtainStyleAttrs(AttributeSet attrs) {
        TypedArray typedArray = getContext().obtainStyledAttributes(attrs, R.styleable.RotateLoading);
        color = typedArray.getColor(R.styleable.RotateLoading_loading_color, color);
        width = (int) typedArray.getDimension(R.styleable.RotateLoading_loading_width, width);
        shadowOffset = (int) typedArray.getDimension(R.styleable.RotateLoading_shadow_offset, shadowOffset);
        isStart = typedArray.getBoolean(R.styleable.RotateLoading_loading_visible, isStart);
        typedArray.recycle();
    }

    private void initView() {
        mPaint.setColor(color);
        mPaint.setAntiAlias(true);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeWidth(width);
        mPaint.setStrokeCap(Paint.Cap.ROUND);

        setupRotation();
    }

    private void setupRotation() {
        rotateAnimator = ValueAnimator.ofFloat(0, 360);
        rotateAnimator.setDuration(800);
        rotateAnimator.setInterpolator(new LinearInterpolator());
        rotateAnimator.setRepeatCount(ValueAnimator.INFINITE);
        rotateAnimator.addUpdateListener(animation -> {
            rotateDegrees = (float) animation.getAnimatedValue();
            updateArc();
            invalidate();
        });
    }

    private void updateArc() {
        if (changeBigger) {
            arc += 2f;
            if (arc >= 160) changeBigger = false;
        } else {
            arc -= 2f;
            if (arc <= 10) changeBigger = true;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (!isStart) {
            return;
        }

        // Draw Shadow
        mPaint.setColor(Color.parseColor("#1a000000"));
        canvas.drawArc(shadowRectF, rotateDegrees, arc, false, mPaint);
        canvas.drawArc(shadowRectF, rotateDegrees + 180, arc, false, mPaint);

        // Draw Loading Arcs
        mPaint.setColor(color);
        canvas.drawArc(loadingRectF, rotateDegrees, arc, false, mPaint);
        canvas.drawArc(loadingRectF, rotateDegrees + 180, arc, false, mPaint);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        loadingRectF = new RectF(2 * width, 2 * width, w - 2 * width, h - 2 * width);
        shadowRectF = new RectF(2 * width + shadowOffset, 2 * width + shadowOffset, w - 2 * width + shadowOffset, h - 2 * width + shadowOffset);
    }

    public void start() {
        if (isStart && rotateAnimator != null && rotateAnimator.isRunning()) return;
        isStart = true;
        if (rotateAnimator != null) {
            rotateAnimator.cancel();
            rotateAnimator.start();
        }
        startScaleAnimator(true);
    }

    public void stop() {
        if (!isStart) return;
        startScaleAnimator(false);
    }

    public boolean isStart() {
        return isStart;
    }

    private void startScaleAnimator(boolean start) {
        float from = start ? 0.0f : 1.0f;
        float to = start ? 1.0f : 0.0f;

        this.clearAnimation(); // Clear existing animation to prevent conflict
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(this, "scaleX", from, to);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(this, "scaleY", from, to);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(300);
        if (!start) {
            set.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    isStart = false;
                    if (rotateAnimator != null) rotateAnimator.cancel();
                }
            });
        }
        set.start();
    }

    public void setWidth(int width) {
        this.width = dpToPx(width);
        mPaint.setStrokeWidth(this.width);
    }

    public void setColor(int color) {
        this.color = color;
    }

    private int dpToPx(int dpVal) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dpVal, getResources().getDisplayMetrics());
    }
}
