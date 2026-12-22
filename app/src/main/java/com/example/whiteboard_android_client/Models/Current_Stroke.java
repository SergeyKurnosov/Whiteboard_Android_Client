package com.example.whiteboard_android_client.Models;

import java.util.ArrayList;
import java.util.List;

public class Current_Stroke {
    public String color = "black";
    public int width = 5;
    public List<Current_Point> points = new ArrayList<>();

    public Current_Stroke()
    {
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public List<Current_Point> getPoints() {
        return points;
    }

    public void setPoints(List<Current_Point> currentPoints) {
        this.points = currentPoints;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
