package com.example.velabackend.mapper;

import org.springframework.stereotype.Component;

@Component
public class StringTrimmer {
    public String trim(String value) {
        return value != null ? value.trim() : null;
    }
}
