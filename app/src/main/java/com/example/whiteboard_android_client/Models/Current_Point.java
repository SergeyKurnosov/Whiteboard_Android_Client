package com.example.whiteboard_android_client.Models;

public class Current_Point {

    public double x = 0.0;
    public double y = 0.0;

    public Current_Point(double x, double y)
    {
        this.x = x;
        this.y = y;
    }

    public Current_Point() {
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }
}
