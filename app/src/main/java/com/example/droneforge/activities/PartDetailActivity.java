package com.example.droneforge.activities;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.droneforge.R;
import com.example.droneforge.adapters.PartAdapter;
import com.example.droneforge.databinding.ActivityPartDetailBinding;
import com.example.droneforge.model.Part;
import com.example.droneforge.utils.LanguageManager;

public class PartDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PART = "com.example.droneforge.extra.PART";

    private ActivityPartDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPartDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Part part = readPartFromIntent();
        if (part == null) {
            Toast.makeText(this, R.string.invalid_part_data, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        binding.imageDetailPart.setImageResource(PartAdapter.getIconForCategory(part.getCategory()));
        binding.textDetailName.setText(part.getName());

        String details = LanguageManager.getString(this, R.string.part_id_format, part.getId()) + "\n"
                + LanguageManager.getString(this, R.string.part_category_line,
                PartAdapter.getCategoryLabel(this, part.getCategory())) + "\n"
                + LanguageManager.getString(this, R.string.price_format, part.getPrice()) + "\n"
                + LanguageManager.getString(this, R.string.weight_format, part.getWeightG()) + "\n"
                + LanguageManager.getString(this, R.string.thrust_format, part.getThrustG()) + "\n"
                + LanguageManager.getString(this, R.string.capacity_format, part.getCapacityMah()) + "\n"
                + LanguageManager.getString(
                        this, R.string.image_placeholder_format, String.valueOf(part.getImageRes()));
        binding.textDetailDescription.setText(details);

        binding.buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    @SuppressWarnings("deprecation")
    private Part readPartFromIntent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return getIntent().getParcelableExtra(EXTRA_PART, Part.class);
        }
        return getIntent().getParcelableExtra(EXTRA_PART);
    }

    @Override
    protected void onDestroy() {
        binding = null;
        super.onDestroy();
    }
}
