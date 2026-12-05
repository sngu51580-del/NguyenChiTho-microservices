package com.example.orderservice.service;

import com.example.orderservice.dto.TableRequest;
import com.example.orderservice.dto.TableResponse;
import com.example.orderservice.entity.CafeTable;
import com.example.orderservice.exception.BadRequestException;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.CafeTableRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CafeTableService {

    private final CafeTableRepository cafeTableRepository;
    private final OrderRepository orderRepository;

    public CafeTableService(CafeTableRepository cafeTableRepository, OrderRepository orderRepository) {
        this.cafeTableRepository = cafeTableRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<TableResponse> getAll() {
        return cafeTableRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TableResponse getById(Long id) {
        CafeTable table = cafeTableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn có id: " + id));
        return toResponse(table);
    }

    @Transactional
    public TableResponse create(TableRequest request) {
        CafeTable table = new CafeTable();
        table.setTableNumber(request.tableNumber().trim());
        table.setCapacity(request.capacity());
        table.setStatus(request.status() != null && !request.status().isBlank()
                ? request.status()
                : "AVAILABLE");
        return toResponse(cafeTableRepository.save(table));
    }

    @Transactional
    public TableResponse update(Long id, TableRequest request) {
        CafeTable existing = cafeTableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn có id: " + id));
        existing.setTableNumber(request.tableNumber().trim());
        existing.setCapacity(request.capacity());
        if (request.status() != null && !request.status().isBlank()) {
            existing.setStatus(request.status());
        }
        return toResponse(cafeTableRepository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        if (!cafeTableRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy bàn có id: " + id);
        }
        if (orderRepository.existsByTableId(id)) {
            throw new BadRequestException("Không thể xóa bàn đang có phiếu gọi món liên kết");
        }
        cafeTableRepository.deleteById(id);
    }

    private TableResponse toResponse(CafeTable table) {
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                table.getStatus()
        );
    }
}
