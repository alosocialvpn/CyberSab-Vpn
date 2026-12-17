package com.cybersabvpn.sabdevz.utils;

import android.view.View;
import android.view.Window;
import android.view.animation.OvershootInterpolator;

import com.cybersabvpn.sabdevz.R;


public class DialogAnimationHelper {

    public static void applyPopInAnimation(Window window) {
        if (window == null) return;
        
        View decorView = window.getDecorView();
        decorView.setScaleX(0.85f);
        decorView.setScaleY(0.85f);
        decorView.setAlpha(0f);
        decorView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(400)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();
    }

    public static void applySlideUpAnimation(Window window) {
        if (window == null) return;

        window.setWindowAnimations(R.style.PanelAnimation);
    }
}
