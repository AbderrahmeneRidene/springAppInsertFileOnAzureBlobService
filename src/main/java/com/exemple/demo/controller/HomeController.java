package com.exemple.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // Redirige la racine vers la galerie
        return "redirect:/images/gallery";
    }
}
