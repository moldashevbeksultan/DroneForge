package com.example.droneforge.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.droneforge.R;
import com.example.droneforge.databinding.FragmentBuilderContentBinding;
import com.example.droneforge.db.BuildDao;
import com.example.droneforge.db.PartDao;
import com.example.droneforge.dialogs.AssemblyProgressDialog;
import com.example.droneforge.dialogs.BuildNameDialog;
import com.example.droneforge.model.Build;
import com.example.droneforge.model.Part;
import com.example.droneforge.utils.DroneCalculator;
import com.example.droneforge.utils.LanguageManager;
import com.example.droneforge.utils.PilotProgress;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class BuilderFragment extends BasePlaceholderFragment {

    private static final String PREFERENCES_NAME = "DroneForgePrefs";
    private static final String MOTOR_POWER_KEY = "motorPowerPercent";
    private static final int DEFAULT_MOTOR_POWER = 70;

    private FragmentBuilderContentBinding builderBinding;
    private PartDao partDao;
    private DroneCalculator droneCalculator;
    private long scheduledFlightMillis = -1;

    @Override
    protected String getScreenName() {
        return getString(R.string.builder_screen_title);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.customContent.setVisibility(View.VISIBLE);
        builderBinding = FragmentBuilderContentBinding.inflate(
                getLayoutInflater(), binding.customContent, true);
        if (savedInstanceState != null) {
            scheduledFlightMillis = savedInstanceState.getLong(
                    "scheduledFlightMillis", -1);
        }

        partDao = new PartDao(requireContext());
        droneCalculator = new DroneCalculator(requireContext());
        SharedPreferences preferences = requireContext().getSharedPreferences(
                PREFERENCES_NAME, android.content.Context.MODE_PRIVATE);
        builderBinding.seekMotorPower.setProgress(
                preferences.getInt(MOTOR_POWER_KEY, DEFAULT_MOTOR_POWER));

        configurePartSpinners();
        configureControls();
        registerDialogResults();
        updateMotorPowerLabel();
        updateScheduledFlightLabel();
        recalculate();
    }

    private void configurePartSpinners() {
        setupSpinner(builderBinding.spinnerFrame, "frame", false);
        setupSpinner(builderBinding.spinnerMotor, "motor", false);
        setupSpinner(builderBinding.spinnerProp, "prop", false);
        setupSpinner(builderBinding.spinnerBattery, "battery", false);
        setupSpinner(builderBinding.spinnerFc, "fc", false);
        setupSpinner(builderBinding.spinnerCamera, "camera", true);
    }

    private void setupSpinner(Spinner spinner, String category, boolean optional) {
        List<Part> parts = new ArrayList<>(partDao.getByCategory(category));
        if (optional) {
            parts.add(0, new Part(
                    -1, getString(R.string.no_camera), category, 0, 0, 0, 0, ""));
        }

        ArrayAdapter<Part> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, parts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                recalculate();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                recalculate();
            }
        });
    }

    private void configureControls() {
        builderBinding.seekMotorPower.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateMotorPowerLabel();
                requireContext().getSharedPreferences(
                        PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
                        .edit()
                        .putInt(MOTOR_POWER_KEY, progress)
                        .apply();
                recalculate();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        CompoundButton.OnCheckedChangeListener moduleListener =
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        recalculate();
                    }
                };
        builderBinding.checkGps.setOnCheckedChangeListener(moduleListener);
        builderBinding.checkFpv.setOnCheckedChangeListener(moduleListener);
        builderBinding.checkLights.setOnCheckedChangeListener(moduleListener);
        builderBinding.toggleNightMode.setOnCheckedChangeListener(moduleListener);

        builderBinding.radioFrameType.setOnCheckedChangeListener(
                new android.widget.RadioGroup.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(android.widget.RadioGroup group, int checkedId) {
                        recalculate();
                    }
                });

        builderBinding.buttonScheduleFlight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePicker();
            }
        });
        builderBinding.buttonBuild.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startBuildNaming();
            }
        });
        builderBinding.buttonResetBuilder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmReset();
            }
        });
    }

    private void registerDialogResults() {
        getParentFragmentManager().setFragmentResultListener(
                BuildNameDialog.REQUEST_KEY, getViewLifecycleOwner(),
                new androidx.fragment.app.FragmentResultListener() {
                    @Override
                    public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                        String buildName = result.getString(BuildNameDialog.RESULT_NAME);
                        if (buildName != null && !buildName.trim().isEmpty()) {
                            Log.d("DroneBuilder", "Received build-name result.");
                            Build build = createBuild(buildName.trim());
                            AssemblyProgressDialog.newInstance(build).show(
                                    getParentFragmentManager(), "assembly_progress");
                            Toast.makeText(requireContext(), R.string.assembly_progress,
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        getParentFragmentManager().setFragmentResultListener(
                AssemblyProgressDialog.REQUEST_KEY, getViewLifecycleOwner(),
                new androidx.fragment.app.FragmentResultListener() {
                    @Override
                    public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                        Log.d("DroneBuilder", "Received assembly-complete result.");
                        Build build = readCompletedBuild(result);
                        saveBuild(build);
                    }
                });
    }

    @SuppressWarnings("deprecation")
    private Build readCompletedBuild(Bundle result) {
        Build build;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            build = result.getSerializable(AssemblyProgressDialog.RESULT_BUILD, Build.class);
        } else {
            build = (Build) result.getSerializable(AssemblyProgressDialog.RESULT_BUILD);
        }
        if (build == null) {
            throw new IllegalStateException("Диалог прогресса не вернул собранную модель.");
        }
        return build;
    }

    private void startBuildNaming() {
        if (!hasRequiredParts()) {
            Toast.makeText(requireContext(), R.string.builder_choose_required, Toast.LENGTH_LONG).show();
            return;
        }
        BuildNameDialog.newInstance("").show(getParentFragmentManager(), "build_name_dialog");
    }

    private boolean hasRequiredParts() {
        return selectedPart(builderBinding.spinnerFrame) != null
                && selectedPart(builderBinding.spinnerMotor) != null
                && selectedPart(builderBinding.spinnerProp) != null
                && selectedPart(builderBinding.spinnerBattery) != null
                && selectedPart(builderBinding.spinnerFc) != null;
    }

    private Build createBuild(String name) {
        Part frame = selectedPart(builderBinding.spinnerFrame);
        Part motor = selectedPart(builderBinding.spinnerMotor);
        Part prop = selectedPart(builderBinding.spinnerProp);
        Part battery = selectedPart(builderBinding.spinnerBattery);
        Part flightController = selectedPart(builderBinding.spinnerFc);
        Part camera = selectedCamera();
        DroneCalculator.CalculationResult calculation = calculateCurrentBuild();

        Build build = new Build();
        build.setName(name);
        build.setFrameId(frame.getId());
        build.setMotorId(motor.getId());
        build.setPropId(prop.getId());
        build.setBatteryId(battery.getId());
        build.setFcId(flightController.getId());
        build.setCameraId(camera == null ? 0 : camera.getId());
        build.setTotalWeight(calculation.getTotalWeight());
        build.setTotalPrice(calculation.getTotalPrice());
        build.setFlightTimeMin(calculation.getFlightTimeMin());
        build.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ROOT)
                .format(new Date()));
        return build;
    }

    private void saveBuild(Build build) {
        try {
            BuildDao buildDao = new BuildDao(requireContext());
            long insertedId = buildDao.insert(build);
            if (insertedId <= 0) {
                Log.e("DroneBuilder", "SQLite не вернула корректный ID для сохранённой сборки.");
                Toast.makeText(requireContext(), R.string.build_save_error, Toast.LENGTH_LONG).show();
                return;
            }
            build.setId(insertedId);
            Log.d("DroneBuilder", "Build saved with ID " + insertedId + ".");
            List<Integer> unlocked = PilotProgress.recordBuild(
                    requireContext(), buildDao.getAll().size());
            if (unlocked.isEmpty()) {
                Toast.makeText(requireContext(), R.string.build_saved, Toast.LENGTH_SHORT).show();
            } else {
                PilotProgress.showUnlockedToast(requireContext(), unlocked);
            }
        } catch (SQLiteException exception) {
            Log.e("DroneBuilder", "Ошибка сохранения сборки в SQLite.", exception);
            Toast.makeText(requireContext(), R.string.build_save_error, Toast.LENGTH_LONG).show();
        }
    }

    private void updateMotorPowerLabel() {
        builderBinding.textMotorPower.setText(LanguageManager.getString(
                requireContext(),
                R.string.motor_power_format, builderBinding.seekMotorPower.getProgress()));
    }

    private void recalculate() {
        if (builderBinding == null || !hasRequiredParts()) {
            return;
        }

        DroneCalculator.CalculationResult calculation = calculateCurrentBuild();
        String compatibility = android.text.TextUtils.join(
                "\n", calculation.getCompatibilityMessages());
        String summary = String.format(LanguageManager.getCurrentLocale(requireContext()),
                getString(R.string.build_summary_format),
                calculation.getTotalWeight(),
                calculation.getTotalThrust(),
                calculation.getFlightTimeMin(),
                calculation.getTotalPrice(),
                compatibility);
        builderBinding.textBuildSummary.setText(LanguageManager.getString(
                requireContext(),
                R.string.frame_type_summary_format, calculation.getFrameType(), summary));
    }

    private DroneCalculator.CalculationResult calculateCurrentBuild() {
        return droneCalculator.calculate(
                selectedPart(builderBinding.spinnerFrame),
                selectedPart(builderBinding.spinnerMotor),
                selectedPart(builderBinding.spinnerProp),
                selectedPart(builderBinding.spinnerBattery),
                selectedPart(builderBinding.spinnerFc),
                selectedCamera(),
                builderBinding.seekMotorPower.getProgress(),
                builderBinding.checkGps.isChecked(),
                builderBinding.checkFpv.isChecked(),
                builderBinding.checkLights.isChecked(),
                builderBinding.toggleNightMode.isChecked(),
                selectedFrameType());
    }

    private Part selectedCamera() {
        Part camera = selectedPart(builderBinding.spinnerCamera);
        return camera == null || camera.getId() < 0 ? null : camera;
    }

    private Part selectedPart(Spinner spinner) {
        Object selectedItem = spinner.getSelectedItem();
        return selectedItem instanceof Part ? (Part) selectedItem : null;
    }

    private String selectedFrameType() {
        int checkedId = builderBinding.radioFrameType.getCheckedRadioButtonId();
        if (checkedId == R.id.radioFrameH) {
            return getString(R.string.frame_type_h);
        }
        if (checkedId == R.id.radioFrameCinewhoop) {
            return getString(R.string.frame_type_cinewhoop);
        }
        return getString(R.string.frame_type_x);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker datePicker,
                                          int year, int month, int dayOfMonth) {
                        showTimePicker(year, month, dayOfMonth);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showTimePicker(final int year, final int month, final int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                requireContext(),
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker timePicker, int hourOfDay, int minute) {
                        Calendar selectedDate = Calendar.getInstance();
                        selectedDate.set(year, month, dayOfMonth, hourOfDay, minute, 0);
                        scheduledFlightMillis = selectedDate.getTimeInMillis();
                        updateScheduledFlightLabel();
                        Toast.makeText(requireContext(), R.string.schedule_flight,
                                Toast.LENGTH_SHORT).show();
                    }
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                android.text.format.DateFormat.is24HourFormat(requireContext()));
        timePickerDialog.show();
    }

    private void confirmReset() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.reset_builder_title)
                .setMessage(R.string.reset_builder_message)
                .setNegativeButton(R.string.cancel_button, null)
                .setPositiveButton(R.string.confirm_button, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        resetBuilder();
                    }
                })
                .show();
    }

    private void resetBuilder() {
        builderBinding.spinnerFrame.setSelection(0);
        builderBinding.spinnerMotor.setSelection(0);
        builderBinding.spinnerProp.setSelection(0);
        builderBinding.spinnerBattery.setSelection(0);
        builderBinding.spinnerFc.setSelection(0);
        builderBinding.spinnerCamera.setSelection(0);
        builderBinding.radioFrameX.setChecked(true);
        builderBinding.checkGps.setChecked(false);
        builderBinding.checkFpv.setChecked(false);
        builderBinding.checkLights.setChecked(false);
        builderBinding.toggleNightMode.setChecked(false);
        builderBinding.seekMotorPower.setProgress(70);
        scheduledFlightMillis = -1;
        builderBinding.textScheduledFlight.setText(R.string.flight_not_scheduled);
        recalculate();
        Toast.makeText(requireContext(), R.string.builder_reset_done, Toast.LENGTH_SHORT).show();
    }

    private void updateScheduledFlightLabel() {
        if (builderBinding == null) {
            return;
        }
        if (scheduledFlightMillis < 0) {
            builderBinding.textScheduledFlight.setText(R.string.flight_not_scheduled);
            return;
        }
        String formattedDateTime = java.text.DateFormat.getDateTimeInstance(
                java.text.DateFormat.SHORT,
                java.text.DateFormat.SHORT,
                LanguageManager.getCurrentLocale(requireContext()))
                .format(new Date(scheduledFlightMillis));
        builderBinding.textScheduledFlight.setText(LanguageManager.getString(
                requireContext(), R.string.scheduled_flight_format, formattedDateTime));
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putLong("scheduledFlightMillis", scheduledFlightMillis);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        builderBinding = null;
        super.onDestroyView();
    }
}
