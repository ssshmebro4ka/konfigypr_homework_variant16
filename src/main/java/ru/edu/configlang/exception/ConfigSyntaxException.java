package ru.edu.configlang.exception;

public class ConfigSyntaxException extends RuntimeException {
    public ConfigSyntaxException(String message) {
        super(message);
    }
}