package com.salesdash.service;

import com.salesdash.dto.Dtos.ForecastPoint;
import com.salesdash.dto.Dtos.ForecastResult;
import com.salesdash.dto.Dtos.MonthlyRevenue;
import com.salesdash.util.LinearRegression;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Forecasts monthly revenue by fitting a linear regression on month index vs. revenue. */
@Service
public class ForecastService {

    private final AnalyticsService analytics;

    public ForecastService(AnalyticsService analytics) {
        this.analytics = analytics;
    }

    public ForecastResult forecast(int months) {
        if (months < 1 || months > 24) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "months must be between 1 and 24");
        }
        List<MonthlyRevenue> history = analytics.monthlyRevenue();
        if (history.size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Add sales from at least two different months to see a forecast");
        }

        int n = history.size();
        double[] x = new double[n];
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = i;
            y[i] = history.get(i).revenue();
        }
        LinearRegression model = new LinearRegression(x, y);

        YearMonth last = YearMonth.parse(history.get(n - 1).month());
        List<ForecastPoint> forecast = new ArrayList<>();
        for (int i = 1; i <= months; i++) {
            double predicted = Math.max(0, model.predict(n - 1 + i));
            forecast.add(new ForecastPoint(last.plusMonths(i).toString(), round(predicted)));
        }

        String trend = model.getSlope() > 0 ? "up" : model.getSlope() < 0 ? "down" : "flat";
        return new ForecastResult(history, forecast, round(model.getSlope()),
                round(model.getIntercept()), Math.round(model.getRSquared() * 1000.0) / 1000.0, trend);
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
