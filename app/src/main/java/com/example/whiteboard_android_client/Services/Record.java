package com.example.whiteboard_android_client.Services;

public class Record {
    String name;
    String message;

    public Record(String name, String message) {
        this.name = name;
        this.message = message;
    }

    public Record() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
