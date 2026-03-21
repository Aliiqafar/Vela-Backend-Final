package com.example.velabackend.config;


import com.cloudinary.Cloudinary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class CloudinaryConfig {


    @Bean
    public Cloudinary cloudinary() {
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "dbqd52jpq");
        config.put("api_key", "889224138837155");
        config.put("api_secret", "AXich8P6VdDp7ij88FAWzdANNSI");

        return new Cloudinary(config);
    }



}


