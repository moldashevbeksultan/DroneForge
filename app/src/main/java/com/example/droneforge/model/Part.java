package com.example.droneforge.model;

import android.os.Parcel;
import android.os.Parcelable;

public class Part implements Parcelable {

    private long id;
    private String name;
    private String category;
    private double price;
    private double weightG;
    private double thrustG;
    private int capacityMah;
    private String imageRes;

    public Part() {
    }

    public Part(long id, String name, String category, double price, double weightG,
                double thrustG, int capacityMah, String imageRes) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.weightG = weightG;
        this.thrustG = thrustG;
        this.capacityMah = capacityMah;
        this.imageRes = imageRes;
    }

    protected Part(Parcel in) {
        id = in.readLong();
        name = in.readString();
        category = in.readString();
        price = in.readDouble();
        weightG = in.readDouble();
        thrustG = in.readDouble();
        capacityMah = in.readInt();
        imageRes = in.readString();
    }

    public static final Creator<Part> CREATOR = new Creator<Part>() {
        @Override
        public Part createFromParcel(Parcel in) {
            return new Part(in);
        }

        @Override
        public Part[] newArray(int size) {
            return new Part[size];
        }
    };

    @Override
    public void writeToParcel(Parcel destination, int flags) {
        destination.writeLong(id);
        destination.writeString(name);
        destination.writeString(category);
        destination.writeDouble(price);
        destination.writeDouble(weightG);
        destination.writeDouble(thrustG);
        destination.writeInt(capacityMah);
        destination.writeString(imageRes);
    }

    @Override
    public int describeContents() {
        return 0;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getWeightG() {
        return weightG;
    }

    public void setWeightG(double weightG) {
        this.weightG = weightG;
    }

    public double getThrustG() {
        return thrustG;
    }

    public void setThrustG(double thrustG) {
        this.thrustG = thrustG;
    }

    public int getCapacityMah() {
        return capacityMah;
    }

    public void setCapacityMah(int capacityMah) {
        this.capacityMah = capacityMah;
    }

    public String getImageRes() {
        return imageRes;
    }

    public void setImageRes(String imageRes) {
        this.imageRes = imageRes;
    }

    @Override
    public String toString() {
        return name == null ? "" : name;
    }
}
