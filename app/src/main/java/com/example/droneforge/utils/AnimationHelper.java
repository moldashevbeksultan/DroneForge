package com.example.droneforge.utils;

import android.animation.ObjectAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import com.example.droneforge.R;

public final class AnimationHelper {

    private AnimationHelper() {
    }

    public static void addButtonPressScale(View button) {
        button.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    Animation scaleAnimation = AnimationUtils.loadAnimation(
                            view.getContext(), R.anim.anim_scale);
                    view.startAnimation(scaleAnimation);
                    return true;
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    view.clearAnimation();
                    animateScale(view, 1.0f);
                    view.performClick();
                    return true;
                }
                if (event.getAction() == MotionEvent.ACTION_CANCEL) {
                    view.clearAnimation();
                    animateScale(view, 1.0f);
                    return true;
                }
                return false;
            }
        });
    }

    private static void animateScale(View view, float targetScale) {
        ObjectAnimator scaleXAnimator =
                ObjectAnimator.ofFloat(view, View.SCALE_X, targetScale);
        ObjectAnimator scaleYAnimator =
                ObjectAnimator.ofFloat(view, View.SCALE_Y, targetScale);
        scaleXAnimator.setDuration(100);
        scaleYAnimator.setDuration(100);
        scaleXAnimator.start();
        scaleYAnimator.start();
    }
}
