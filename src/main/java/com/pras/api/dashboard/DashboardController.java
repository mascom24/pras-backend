package com.pras.api.dashboard;

import com.pras.api.common.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/admin/dashboard")
    public Object dashboard() {

        return ResponseUtil.ok(

                "Dashboard loaded successfully.",

                dashboardService.getDashboard()

        );

    }

}