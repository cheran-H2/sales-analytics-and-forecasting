package com.salesdash.service;

import com.salesdash.model.Sale;
import com.salesdash.repository.SaleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

@Service
public class SaleService {

    private final SaleRepository repository;

    public SaleService(SaleRepository repository) {
        this.repository = repository;
    }

    public List<Sale> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Sale::getSaleDate).reversed())
                .toList();
    }

    public Sale findById(String id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    public Sale create(Sale sale) {
        sale.setId(null);
        return repository.save(sale);
    }

    public Sale update(String id, Sale sale) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        sale.setId(id);
        return repository.save(sale);
    }

    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
    }

    /** Inserts ~14 months of random sales with an upward trend so charts and forecasts have data. */
    public int seedDemoData() {
        String[][] products = {
                {"Wireless Mouse", "Accessories", "799"}, {"Mechanical Keyboard", "Accessories", "3499"},
                {"USB-C Hub", "Accessories", "1899"}, {"27\" Monitor", "Displays", "15999"},
                {"Laptop Stand", "Accessories", "1299"}, {"Webcam HD", "Video", "2799"}};
        String[] customers = {"Asha", "Ravi", "Meena", "Karthik", "Divya", "Imran", "Priya", "Suresh"};
        Random rnd = new Random(42);
        LocalDate start = LocalDate.now().minusMonths(13).withDayOfMonth(1);
        int count = 0;
        for (int m = 0; m < 14; m++) {
            int orders = 12 + m * 2 + rnd.nextInt(6);
            LocalDate monthStart = start.plusMonths(m);
            for (int i = 0; i < orders; i++) {
                String[] p = products[rnd.nextInt(products.length)];
                Sale s = new Sale();
                s.setProductName(p[0]);
                s.setCategory(p[1]);
                s.setUnitPrice(Double.parseDouble(p[2]));
                s.setQuantity(1 + rnd.nextInt(3));
                s.setCustomerName(customers[rnd.nextInt(customers.length)]);
                int day = 1 + rnd.nextInt(monthStart.lengthOfMonth());
                s.setSaleDate(monthStart.withDayOfMonth(day).toString());
                repository.save(s);
                count++;
            }
        }
        return count;
    }

    private ResponseStatusException notFound(String id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Sale " + id + " not found");
    }
}
