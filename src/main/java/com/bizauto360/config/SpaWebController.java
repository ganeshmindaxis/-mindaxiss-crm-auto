package com.bizauto360.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaWebController {

    @GetMapping(value = {
        "/",
        "/login",
        "/onboard",
        "/dashboard",
        "/crm",
        "/calls",
        "/auto-message",
        "/devices",
        "/automation",
        "/messaging",
        "/ai",
        "/billing",
        "/team",
        "/settings"
    })
    public String forwardToSpa() {
        return "forward:/index.html";
    }
}
