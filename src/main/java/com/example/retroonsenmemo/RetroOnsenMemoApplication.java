package com.example.retroonsenmemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
	    "com.example.retroonsenmemo",
	    "com.example.onsenmemo"
	})
	public class RetroOnsenMemoApplication {
	    public static void main(String[] args) {
	        SpringApplication.run(RetroOnsenMemoApplication.class, args);
	    }
	}
