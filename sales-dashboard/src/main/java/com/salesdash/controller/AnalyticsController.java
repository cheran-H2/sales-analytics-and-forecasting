package com.salesdash.controller;

import com.salesdash.dto.Dtos.ForecastResult;
import com.salesdash.dto.Dtos.MonthlyRevenue;
import com.salesdash.dto.Dtos.ProductPerformance;
import com.salesdash.dto.Dtos.Summary;
import com.salesdash.service.AnalyticsService;
import com.salesdash.service.ForecastService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analytics;
    private final ForecastService forecasts;

    public AnalyticsController(AnalyticsService analytics, ForecastService forecasts) {
        this.analytics = analytics;
        this.forecasts = forecasts;
    }

    @GetMapping("/summary")
    public Summary summary() {
        return analytics.summary();
    }

    @GetMapping("/products")
    public List<ProductPerformance> products() {
        return analytics.productPerformance();
    }

    @GetMapping("/monthly")
    public List<MonthlyRevenue> monthly() {
        return analytics.monthlyRevenue();
    }

    @GetMapping("/forecast")
    public ForecastResult forecast(@RequestParam(defaultValue = "3") int months) {
        return forecasts.forecast(months);
    }
}
