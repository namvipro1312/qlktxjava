package com.qlktx.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String root() {
        return "redirect:/Dormitory/Index";
    }

    @GetMapping("/Home/Error")
    public String error() {
        return "error";
    }
}
