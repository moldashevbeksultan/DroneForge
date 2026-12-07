package com.example.droneforge.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.droneforge.R;
import com.example.droneforge.graphics.DroneGLSurfaceView;
import com.example.droneforge.graphics.DroneRenderer;
import com.example.droneforge.utils.AnimationHelper;
import com.google.android.material.button.MaterialButton;

public class Model3DActivity extends AppCompatActivity {

    private DroneGLSurfaceView droneGLSurfaceView;
    private DroneRenderer droneRenderer;
    private MaterialButton buttonAutoRotate;
    private MaterialButton buttonToggleAxes;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_model_3d);

        FrameLayout glContainer = findViewById(R.id.glContainer);
        buttonAutoRotate = findViewById(R.id.buttonAutoRotate);
        buttonToggleAxes = findViewById(R.id.buttonToggleAxes);
        MaterialButton buttonResetModel = findViewById(R.id.buttonResetModel);

        droneRenderer = new DroneRenderer();
        droneGLSurfaceView = new DroneGLSurfaceView(this, droneRenderer);
        glContainer.addView(droneGLSurfaceView, 0, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        AnimationHelper.addButtonPressScale(buttonAutoRotate);
        AnimationHelper.addButtonPressScale(buttonToggleAxes);
        AnimationHelper.addButtonPressScale(buttonResetModel);

        buttonAutoRotate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean enabled = !droneRenderer.isAutoRotate();
                droneRenderer.setAutoRotate(enabled);
                buttonAutoRotate.setText(enabled
                        ? R.string.model_auto_rotate_on
                        : R.string.model_auto_rotate);
            }
        });
        buttonResetModel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                droneRenderer.resetRotation();
                droneRenderer.setAutoRotate(false);
                buttonAutoRotate.setText(R.string.model_auto_rotate);
            }
        });
        buttonToggleAxes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean visible = !droneRenderer.areAxesVisible();
                droneRenderer.setAxesVisible(visible);
                buttonToggleAxes.setText(visible
                        ? R.string.model_hide_axes
                        : R.string.model_show_axes);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (droneGLSurfaceView != null) {
            droneGLSurfaceView.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (droneGLSurfaceView != null) {
            droneGLSurfaceView.onPause();
        }
        super.onPause();
    }
}
