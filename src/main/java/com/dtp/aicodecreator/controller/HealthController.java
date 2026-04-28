package com.dtp.aicodecreator.controller;

import com.dtp.aicodecreator.common.BaseResponse;
import com.dtp.aicodecreator.common.ResultUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 */
@RestController
@RequestMapping("/health")
public class HealthController {
    @GetMapping("/")
    public BaseResponse<String> health() {

        return ResultUtils.success("success");
    }
}
