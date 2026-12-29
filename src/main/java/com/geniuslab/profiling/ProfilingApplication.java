package com.geniuslab.profiling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ProfilingApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProfilingApplication.class, args);
    }
}
