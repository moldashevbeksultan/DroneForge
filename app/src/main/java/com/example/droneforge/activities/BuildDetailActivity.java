package com.example.droneforge.activities;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.droneforge.R;
import com.example.droneforge.databinding.ActivityBuildDetailBinding;
import com.example.droneforge.model.Build;
import com.example.droneforge.utils.FileHelper;
import com.example.droneforge.utils.LanguageManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public class BuildDetailActivity extends AppCompatActivity {

    public static final String EXTRA_BUILD = "com.example.droneforge.extra.BUILD";

    private ActivityBuildDetailBinding binding;
    private Build build;
    private FileHelper fileHelper;
    private String reportFileName;
    private String reportText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBuildDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setTitle(R.string.build_detail_title);

        build = readBuildFromIntent();
        if (build == null) {
            Toast.makeText(this, R.string.invalid_build_data, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        fileHelper = new FileHelper(this);
        reportFileName = "drone_build_" + build.getId() + ".txt";
        reportText = createBuildReport();

        binding.textBuildDetailName.setText(build.getName());
        binding.textBuildDetail.setText(LanguageManager.getString(
                this,
                R.string.build_detail_format,
                build.getId(),
                build.getFrameId(),
                build.getMotorId(),
                build.getPropId(),
                build.getBatteryId(),
                build.getFcId(),
                build.getCameraId(),
                build.getTotalWeight(),
                build.getTotalPrice(),
                build.getFlightTimeMin(),
                LanguageManager.formatStoredDateTime(this, build.getCreatedAt())));

        binding.buttonExportReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                exportReport();
            }
        });
        binding.buttonOpenReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openReport();
            }
        });
        binding.buttonShareBuild.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareReport();
            }
        });
        binding.buttonOpenPartsStore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openPartsStore();
            }
        });
        binding.buttonBuildDetailBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private String createBuildReport() {
        return LanguageManager.getString(
                this,
                R.string.build_report_format,
                build.getName(),
                build.getId(),
                build.getFrameId(),
                build.getMotorId(),
                build.getPropId(),
                build.getBatteryId(),
                build.getFcId(),
                build.getCameraId(),
                build.getTotalWeight(),
                build.getTotalPrice(),
                build.getFlightTimeMin(),
                LanguageManager.formatStoredDateTime(this, build.getCreatedAt()));
    }

    private void exportReport() {
        try {
            File internalFile = fileHelper.writeInternalReport(reportFileName, reportText);
            try {
                File externalFile = fileHelper.saveExternalCopy(reportFileName, reportText);
                binding.textReportContent.setText(LanguageManager.getString(
                        this,
                        R.string.report_saved_both_details,
                        internalFile.getAbsolutePath(),
                        externalFile.getAbsolutePath()));
                Toast.makeText(this, R.string.report_saved_both, Toast.LENGTH_SHORT).show();
            } catch (IOException externalException) {
                Log.e("DroneFiles", "Внутренний отчёт сохранён, но внешняя копия не создана.",
                        externalException);
                binding.textReportContent.setText(LanguageManager.getString(
                        this,
                        R.string.report_external_save_failed,
                        internalFile.getAbsolutePath()));
                Toast.makeText(this, R.string.report_internal_copy_saved,
                        Toast.LENGTH_SHORT).show();
            }
        } catch (IOException internalException) {
            Log.e("DroneFiles", "Не удалось записать отчёт во внутреннюю память.",
                    internalException);
            binding.textReportContent.setText(R.string.report_export_error);
            Toast.makeText(this, R.string.report_export_error, Toast.LENGTH_LONG).show();
        }
    }

    private void openReport() {
        try {
            String savedReport = fileHelper.readInternalReport(reportFileName);
            binding.textReportContent.setText(savedReport);
            Toast.makeText(this, R.string.open_report, Toast.LENGTH_SHORT).show();
        } catch (FileNotFoundException exception) {
            Log.w("DroneFiles", "Внутренний отчёт ещё не создан.", exception);
            binding.textReportContent.setText(R.string.report_internal_missing);
            Toast.makeText(this, R.string.report_internal_missing, Toast.LENGTH_SHORT).show();
        } catch (IOException exception) {
            Log.e("DroneFiles", "Не удалось прочитать внутренний отчёт.", exception);
            binding.textReportContent.setText(R.string.report_open_error);
            Toast.makeText(this, R.string.report_open_error, Toast.LENGTH_LONG).show();
        }
    }

    private void shareReport() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, reportText);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)));
    }

    private void openPartsStore() {
        Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.getfpv.com/"));
        try {
            startActivity(viewIntent);
        } catch (ActivityNotFoundException exception) {
            Log.e("DroneFiles", "Не удалось открыть сайт магазина деталей.", exception);
            Toast.makeText(this, R.string.store_not_found, Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressWarnings("deprecation")
    private Build readBuildFromIntent() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            return getIntent().getSerializableExtra(EXTRA_BUILD, Build.class);
        }
        return (Build) getIntent().getSerializableExtra(EXTRA_BUILD);
    }

    @Override
    protected void onDestroy() {
        binding = null;
        super.onDestroy();
    }
}
