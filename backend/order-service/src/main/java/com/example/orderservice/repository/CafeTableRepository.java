package com.example.orderservice.repository;

import com.example.orderservice.entity.CafeTable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CafeTableRepository extends JpaRepository<CafeTable, Long> {
}
