package com.recurrent.projectA.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request) {

        String uri = (String) request.getAttribute(
                RequestDispatcher.ERROR_REQUEST_URI);

        String adminPath = request.getContextPath() + "/admin";

        if (uri != null && (uri.equals(adminPath)
                || uri.startsWith(adminPath + "/"))) {
            return "admin/error";
        }

        return "error";
    }
}