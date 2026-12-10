package com.salesdash.dto;

import java.util.List;

/** Response shapes for the analytics and forecast endpoints. */
public final class Dtos {
    private Dtos() {}

    public record Summary(double totalRevenue, int totalOrders, int totalUnits,
                          double averageOrderValue, String topProduct) {}

    public record ProductPerformance(String product, int unitsSold, int orders, double revenue) {}

    public record MonthlyRevenue(String month, double revenue, int orders) {}

    public record ForecastPoint(String month, double revenue) {}

    public record ForecastResult(List<MonthlyRevenue> history, List<ForecastPoint> forecast,
                                 double slope, double intercept, double rSquared, String trend) {}
}
