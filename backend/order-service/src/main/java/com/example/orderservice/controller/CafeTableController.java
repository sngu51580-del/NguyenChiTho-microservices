package com.example.orderservice.controller;

import com.example.orderservice.entity.CafeTable;
import com.example.orderservice.service.CafeTableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class CafeTableController {

    private final CafeTableService service;

    public CafeTableController(CafeTableService service) {
        this.service = service;
    }

    @GetMapping
    public List<CafeTable> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public CafeTable getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<CafeTable> create(@Valid @RequestBody CafeTable table) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(table));
    }

    @PutMapping("/{id}")
    public CafeTable update(@PathVariable Long id, @Valid @RequestBody CafeTable table) {
        return service.update(id, table);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
