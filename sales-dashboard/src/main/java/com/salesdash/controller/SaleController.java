package com.salesdash.controller;

import com.salesdash.model.Sale;
import com.salesdash.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService service;

    public SaleController(SaleService service) {
        this.service = service;
    }

    @GetMapping
    public List<Sale> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Sale get(@PathVariable String id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sale create(@Valid @RequestBody Sale sale) {
        return service.create(sale);
    }

    @PutMapping("/{id}")
    public Sale update(@PathVariable String id, @Valid @RequestBody Sale sale) {
        return service.update(id, sale);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }

    @PostMapping("/demo")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> loadDemoData() {
        return Map.of("inserted", service.seedDemoData());
    }
}
