package com.example.areacalculator;

public class RectangleDimensionsV1 {
    private double length;
    private double width;

    public RectangleDimensionsV1() {}

    public RectangleDimensionsV1(double length, double width) {
        this.length = length;
        this.width = width;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }
}
