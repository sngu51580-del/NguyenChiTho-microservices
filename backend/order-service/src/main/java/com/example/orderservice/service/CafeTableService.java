package com.example.orderservice.service;

import com.example.orderservice.entity.CafeTable;
import com.example.orderservice.repository.CafeTableRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CafeTableService {

    private final CafeTableRepository repository;

    public CafeTableService(CafeTableRepository repository) {
        this.repository = repository;
    }

    public List<CafeTable> getAll() {
        return repository.findAll();
    }

    public CafeTable getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bàn với ID: " + id));
    }

    public CafeTable create(CafeTable table) {
        if (table.getCapacity() == null) {
            table.setCapacity(4);
        }
        if (table.getStatus() == null || table.getStatus().isBlank()) {
            table.setStatus("AVAILABLE");
        }
        return repository.save(table);
    }

    public CafeTable update(Long id, CafeTable updatedTable) {
        CafeTable existing = getById(id);
        existing.setTableNumber(updatedTable.getTableNumber());
        if (updatedTable.getCapacity() != null) {
            existing.setCapacity(updatedTable.getCapacity());
        }
        if (updatedTable.getStatus() != null && !updatedTable.getStatus().isBlank()) {
            existing.setStatus(updatedTable.getStatus());
        }
        return repository.save(existing);
    }

    public void delete(Long id) {
        CafeTable existing = getById(id);
        repository.delete(existing);
    }
}
