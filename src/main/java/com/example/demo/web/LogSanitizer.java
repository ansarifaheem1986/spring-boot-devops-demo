package com.example.demo.web;

/** Strips CR/LF and other control chars from user input before logging (prevents log forging). */
final class LogSanitizer {

    private LogSanitizer() {
    }

    static String clean(String value) {
        return value == null ? null : value.replaceAll("\\p{Cntrl}", "_");
    }
}
