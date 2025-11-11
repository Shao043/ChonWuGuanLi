package com.chonwuguanli.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

@Controller
public class WebController {

    /**
     * 处理favicon.ico请求
     * 
     * @return 图标资源
     */
    @GetMapping(value = "/favicon.ico", produces = "image/x-icon")
    @ResponseBody
    public Resource favicon() {
        return new ClassPathResource("/static/favicon/favicon.ico");
    }
} 