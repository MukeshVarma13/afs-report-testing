package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping
public class PageController {

    @GetMapping("/endface")
    public String getEndface(){
        return "endface";
    }

    @GetMapping("/geometry")
    public String getGeometry(){
        return "geometry";
    }

    @GetMapping("/edit endface")
    public String editEndface(){
        return "editEndface";
    }

    @GetMapping("/viavi endface")
    public String viaviEnface() {
        return "viaviEndface";
    }
}
