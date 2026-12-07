package com.example.droneforge.utils;

import android.content.Context;

import com.example.droneforge.R;
import com.example.droneforge.model.Part;

import java.util.ArrayList;
import java.util.List;

public class DroneCalculator {

    private final Context context;
    private static final int MOTOR_COUNT = 4;
    private static final double ESTIMATED_AMPS_PER_THRUST_GRAM = 0.01;
    private static final double ASSUMED_BATTERY_DISCHARGE_C = 8.0;

    public DroneCalculator(Context context) {
        this.context = context.getApplicationContext();
    }

    public CalculationResult calculate(Part frame, Part motor, Part prop, Part battery,
                                       Part flightController, Part camera, int motorPowerPercent,
                                       boolean gpsEnabled, boolean fpvEnabled,
                                       boolean lightsEnabled, boolean nightModeEnabled,
                                       String frameType) {
        if (frame == null || motor == null || prop == null || battery == null
                || flightController == null) {
            throw new IllegalArgumentException(
                    context.getString(R.string.calculator_missing_parts));
        }

        double extraWeight = 0;
        double extraPrice = 0;
        if (gpsEnabled) {
            extraWeight += 15;
            extraPrice += 20;
        }
        if (fpvEnabled) {
            extraWeight += 20;
            extraPrice += 25;
        }
        if (lightsEnabled) {
            extraWeight += nightModeEnabled ? 10 : 8;
            extraPrice += nightModeEnabled ? 13 : 10;
        }

        double totalWeight = frame.getWeightG()
                + motor.getWeightG() * MOTOR_COUNT
                + prop.getWeightG()
                + battery.getWeightG()
                + flightController.getWeightG()
                + (camera == null ? 0 : camera.getWeightG())
                + extraWeight;

        double totalPrice = frame.getPrice()
                + motor.getPrice() * MOTOR_COUNT
                + prop.getPrice()
                + battery.getPrice()
                + flightController.getPrice()
                + (camera == null ? 0 : camera.getPrice())
                + extraPrice;

        double maximumThrust = motor.getThrustG() * MOTOR_COUNT;
        double thrustAtPower = maximumThrust * clampPower(motorPowerPercent) / 100.0;
        // Ток и время полёта оцениваются приближённо для учебного симулятора.
        double estimatedCurrentA = 0.4 + thrustAtPower * 0.004 + totalWeight * 0.0005;
        double flightTimeMin = battery.getCapacityMah() / 1000.0 / estimatedCurrentA * 60.0;

        List<String> compatibilityMessages = new ArrayList<>();
        if (thrustAtPower < totalWeight * 2.0) {
            compatibilityMessages.add(context.getString(R.string.compatibility_low_thrust));
        }

        double estimatedMotorCurrentA = maximumThrust * ESTIMATED_AMPS_PER_THRUST_GRAM;
        // В таблице нет C-rating батареи, поэтому для проверки принят условный разряд 8C.
        double estimatedBatteryLimitA =
                battery.getCapacityMah() / 1000.0 * ASSUMED_BATTERY_DISCHARGE_C;
        if (estimatedMotorCurrentA > estimatedBatteryLimitA) {
            compatibilityMessages.add(LanguageManager.getString(context,
                    R.string.compatibility_weak_battery,
                    estimatedBatteryLimitA,
                    estimatedMotorCurrentA));
        }

        if (compatibilityMessages.isEmpty()) {
            compatibilityMessages.add(context.getString(R.string.compatibility_ok));
        }

        return new CalculationResult(totalWeight, thrustAtPower, totalPrice,
                flightTimeMin, frameType, compatibilityMessages);
    }

    private int clampPower(int powerPercent) {
        return Math.max(0, Math.min(100, powerPercent));
    }

    public static class CalculationResult {
        private final double totalWeight;
        private final double totalThrust;
        private final double totalPrice;
        private final double flightTimeMin;
        private final String frameType;
        private final List<String> compatibilityMessages;

        public CalculationResult(double totalWeight, double totalThrust, double totalPrice,
                                 double flightTimeMin, String frameType,
                                 List<String> compatibilityMessages) {
            this.totalWeight = totalWeight;
            this.totalThrust = totalThrust;
            this.totalPrice = totalPrice;
            this.flightTimeMin = flightTimeMin;
            this.frameType = frameType;
            this.compatibilityMessages = compatibilityMessages;
        }

        public double getTotalWeight() {
            return totalWeight;
        }

        public double getTotalThrust() {
            return totalThrust;
        }

        public double getTotalPrice() {
            return totalPrice;
        }

        public double getFlightTimeMin() {
            return flightTimeMin;
        }

        public String getFrameType() {
            return frameType;
        }

        public List<String> getCompatibilityMessages() {
            return new ArrayList<>(compatibilityMessages);
        }
    }
}
