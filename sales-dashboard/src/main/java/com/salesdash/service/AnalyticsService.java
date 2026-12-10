package com.salesdash.service;

import com.salesdash.dto.Dtos.MonthlyRevenue;
import com.salesdash.dto.Dtos.ProductPerformance;
import com.salesdash.dto.Dtos.Summary;
import com.salesdash.model.Sale;
import com.salesdash.repository.SaleRepository;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final SaleRepository repository;

    public AnalyticsService(SaleRepository repository) {
        this.repository = repository;
    }

    public Summary summary() {
        List<Sale> sales = repository.findAll();
        double revenue = sales.stream().mapToDouble(Sale::getTotal).sum();
        int orders = sales.size();
        int units = sales.stream().mapToInt(Sale::getQuantity).sum();
        String top = productPerformance(sales).stream()
                .findFirst().map(ProductPerformance::product).orElse("-");
        return new Summary(round(revenue), orders, units, orders == 0 ? 0 : round(revenue / orders), top);
    }

    public List<ProductPerformance> productPerformance() {
        return productPerformance(repository.findAll());
    }

    /** Monthly revenue and order counts, with empty months between first and last sale filled with zero. */
    public List<MonthlyRevenue> monthlyRevenue() {
        List<Sale> sales = repository.findAll();
        if (sales.isEmpty()) {
            return List.of();
        }
        TreeMap<YearMonth, double[]> byMonth = new TreeMap<>();
        for (Sale s : sales) {
            YearMonth ym = YearMonth.parse(s.getSaleDate().substring(0, 7));
            double[] agg = byMonth.computeIfAbsent(ym, k -> new double[2]);
            agg[0] += s.getTotal();
            agg[1] += 1;
        }
        YearMonth first = byMonth.firstKey();
        YearMonth last = byMonth.lastKey();
        List<MonthlyRevenue> result = new ArrayList<>();
        for (YearMonth ym = first; !ym.isAfter(last); ym = ym.plusMonths(1)) {
            double[] agg = byMonth.getOrDefault(ym, new double[2]);
            result.add(new MonthlyRevenue(ym.toString(), round(agg[0]), (int) agg[1]));
        }
        return result;
    }

    private List<ProductPerformance> productPerformance(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(Sale::getProductName))
                .entrySet().stream()
                .map(e -> new ProductPerformance(
                        e.getKey(),
                        e.getValue().stream().mapToInt(Sale::getQuantity).sum(),
                        e.getValue().size(),
                        round(e.getValue().stream().mapToDouble(Sale::getTotal).sum())))
                .sorted(Comparator.comparingDouble(ProductPerformance::revenue).reversed())
                .toList();
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
