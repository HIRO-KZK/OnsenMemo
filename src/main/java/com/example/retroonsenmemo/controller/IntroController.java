package com.example.retroonsenmemo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IntroController {

    @GetMapping("/intro")
    public String intro() {
        return "intro"; // intro.html を表示
    }

//    @GetMapping("/home")
//    public String home() {
//        return "index"; // index.html を表示
//    }
}