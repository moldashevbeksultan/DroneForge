package com.example.droneforge.model;

import java.io.Serializable;

public class Build implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String name;
    private long frameId;
    private long motorId;
    private long propId;
    private long batteryId;
    private long fcId;
    private long cameraId;
    private double totalWeight;
    private double totalPrice;
    private double flightTimeMin;
    private String createdAt;

    public Build() {
    }

    public Build(long id, String name, long frameId, long motorId, long propId,
                 long batteryId, long fcId, long cameraId, double totalWeight,
                 double totalPrice, double flightTimeMin, String createdAt) {
        this.id = id;
        this.name = name;
        this.frameId = frameId;
        this.motorId = motorId;
        this.propId = propId;
        this.batteryId = batteryId;
        this.fcId = fcId;
        this.cameraId = cameraId;
        this.totalWeight = totalWeight;
        this.totalPrice = totalPrice;
        this.flightTimeMin = flightTimeMin;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getFrameId() {
        return frameId;
    }

    public void setFrameId(long frameId) {
        this.frameId = frameId;
    }

    public long getMotorId() {
        return motorId;
    }

    public void setMotorId(long motorId) {
        this.motorId = motorId;
    }

    public long getPropId() {
        return propId;
    }

    public void setPropId(long propId) {
        this.propId = propId;
    }

    public long getBatteryId() {
        return batteryId;
    }

    public void setBatteryId(long batteryId) {
        this.batteryId = batteryId;
    }

    public long getFcId() {
        return fcId;
    }

    public void setFcId(long fcId) {
        this.fcId = fcId;
    }

    public long getCameraId() {
        return cameraId;
    }

    public void setCameraId(long cameraId) {
        this.cameraId = cameraId;
    }

    public double getTotalWeight() {
        return totalWeight;
    }

    public void setTotalWeight(double totalWeight) {
        this.totalWeight = totalWeight;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getFlightTimeMin() {
        return flightTimeMin;
    }

    public void setFlightTimeMin(double flightTimeMin) {
        this.flightTimeMin = flightTimeMin;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return name == null ? "Без названия" : name;
    }
}
