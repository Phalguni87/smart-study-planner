package com.smartstudy.planner.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class SpaController {
    @RequestMapping(value = {"/login", "/signup", "/timetable", "/assignments", "/attendance", "/goals"})
    public String forwardToReact() {
        return "forward:/index.html";
    }
}
