package com.cybersabvpn.sabdevz.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import com.cybersabvpn.sabdevz.R;

public class RoundCornerLayout extends FrameLayout {
    private final static float CORNER_RADIUS_DEFAULT = 10.0f;

    private boolean mTopLeftEnabled = true;
    private boolean mTopRightEnabled = true;
    private boolean mBottomLeftEnabled = true;
    private boolean mBottomRightEnabled = true;
    private float mCornerRadius = CORNER_RADIUS_DEFAULT;

    // Reuse these objects to avoid memory allocations during draw passes
    private final Path mPath = new Path();
    private final RectF mRect = new RectF();
    private final float[] mRadii = new float[8];

    public RoundCornerLayout(Context context) {
        this(context, null);
    }

    public RoundCornerLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RoundCornerLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        setupAttributes(attrs);
        // Required for clipPath to work smoothly on all versions
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        // 1. Reset the path for the current frame
        mPath.reset();

        // 2. Set the rectangle bounds to the current view size
        mRect.set(0f, 0f, (float) getWidth(), (float) getHeight());

        // 3. Prepare the radii array based on enabled corners
        for (int i = 0; i < 8; i++) mRadii[i] = 0f;

        if (mTopLeftEnabled) {
            mRadii[0] = mCornerRadius;
            mRadii[1] = mCornerRadius;
        }
        if (mTopRightEnabled) {
            mRadii[2] = mCornerRadius;
            mRadii[3] = mCornerRadius;
        }
        if (mBottomRightEnabled) {
            mRadii[4] = mCornerRadius;
            mRadii[5] = mCornerRadius;
        }
        if (mBottomLeftEnabled) {
            mRadii[6] = mCornerRadius;
            mRadii[7] = mCornerRadius;
        }

        // 4. Build the rounded path
        mPath.addRoundRect(mRect, mRadii, Path.Direction.CW);

        // 5. Save canvas, clip, draw, and restore
        int count = canvas.save();
        try {
            canvas.clipPath(mPath);
            super.dispatchDraw(canvas);
        } finally {
            canvas.restoreToCount(count);
        }
    }

    public void setRadius(float radius) {
        mCornerRadius = radius;
        invalidate();
    }

    public float getRadius() {
        return mCornerRadius;
    }

    public void setCornerEnabled(boolean topLeft, boolean topRight, boolean bottomLeft, boolean bottomRight) {
        mTopLeftEnabled = topLeft;
        mTopRightEnabled = topRight;
        mBottomLeftEnabled = bottomLeft;
        mBottomRightEnabled = bottomRight;
        invalidate();
    }

    private void setupAttributes(AttributeSet attrs) {
        // Default radius sa pixels
        final float defaultRadiusPx = getPixelValue(CORNER_RADIUS_DEFAULT);

        if (attrs == null) {
            mCornerRadius = defaultRadiusPx;
            return;
        }

        TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.RoundCorner);
        try {
            mCornerRadius = a.getDimension(R.styleable.RoundCorner_cornerRadius, defaultRadiusPx);

            // Check kung ginamit ang simplified top/bottom enabled
            if (a.hasValue(R.styleable.RoundCorner_topEnabled)) {
                mTopLeftEnabled = a.getBoolean(R.styleable.RoundCorner_topEnabled, true);
                mTopRightEnabled = mTopLeftEnabled;
            } else {
                mTopLeftEnabled = a.getBoolean(R.styleable.RoundCorner_topLeftEnabled, true);
                mTopRightEnabled = a.getBoolean(R.styleable.RoundCorner_topRightEnabled, true);
            }

            if (a.hasValue(R.styleable.RoundCorner_bottomEnabled)) {
                mBottomLeftEnabled = a.getBoolean(R.styleable.RoundCorner_bottomEnabled, true);
                mBottomRightEnabled = mBottomLeftEnabled;
            } else {
                mBottomLeftEnabled = a.getBoolean(R.styleable.RoundCorner_bottomLeftEnabled, true);
                mBottomRightEnabled = a.getBoolean(R.styleable.RoundCorner_bottomRightEnabled, true);
            }
        } catch (Exception e) {
            // Iwas crash kung may error sa pag-read ng attributes
            e.printStackTrace();
        } finally {
            a.recycle();
        }
    }

    private float getPixelValue(float dip) {
        final DisplayMetrics metrics = getResources().getDisplayMetrics();
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dip, metrics);
    }
}
