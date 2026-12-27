package com.example.forumapp.models;

import java.io.Serializable;

public class Category implements Serializable {
    private long id;
    private String name;
    private String description;
    private int color;

    public Category() {
    }

    public Category(long id, String name, String description, int color) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.color = color;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    @Override
    public String toString() {
        return name;
    }
}