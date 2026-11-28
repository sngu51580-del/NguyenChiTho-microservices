package com.example.menuservice.service;

import com.example.menuservice.entity.Category;
import com.example.menuservice.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<Category> getAll() {
        return repository.findAll();
    }

    public Category getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy danh mục với ID: " + id));
    }

    public Category create(Category category) {
        if (category.getActive() == null) {
            category.setActive(true);
        }
        return repository.save(category);
    }

    public Category update(Long id, Category updatedCategory) {
        Category existing = getById(id);
        existing.setName(updatedCategory.getName());
        existing.setDescription(updatedCategory.getDescription());
        if (updatedCategory.getActive() != null) {
            existing.setActive(updatedCategory.getActive());
        }
        return repository.save(existing);
    }

    public void delete(Long id) {
        Category existing = getById(id);
        repository.delete(existing);
    }
}
