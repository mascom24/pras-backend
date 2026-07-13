package com.pras.api.log.controller;

import com.pras.api.common.util.ResponseUtil;
import com.pras.api.log.service.ApiLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/logs")
@RequiredArgsConstructor
public class ApiLogController {

    private final ApiLogService service;

    @GetMapping
    public Object getAll(){

        return ResponseUtil.ok(

                "Logs retrieved successfully.",

                service.getAll()

        );

    }

    @GetMapping("/statistics")
    public Object statistics(){

        return ResponseUtil.ok(

                "Statistics retrieved successfully.",

                service.statistics()

        );

    }

    @GetMapping("/{id}")
    public Object details(

            @PathVariable UUID id

    ){

        return ResponseUtil.ok(

                "Log retrieved successfully.",

                service.getDetails(id)

        );

    }

}