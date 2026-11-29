package ru.edu.configlang.model;

public class ConstValue extends Value {
    private final String name;

    public ConstValue(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}