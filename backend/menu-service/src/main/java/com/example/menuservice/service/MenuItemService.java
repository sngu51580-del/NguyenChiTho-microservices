package com.example.menuservice.service;

import com.example.menuservice.entity.Category;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.repository.CategoryRepository;
import com.example.menuservice.repository.MenuItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MenuItemService {

    private final MenuItemRepository repository;
    private final CategoryRepository categoryRepository;

    public MenuItemService(MenuItemRepository repository, CategoryRepository categoryRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
    }

    public List<MenuItem> getAll() {
        return repository.findAll();
    }

    public MenuItem getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy món với ID: " + id));
    }

    public MenuItem create(MenuItem menuItem) {
        if (menuItem.getAvailable() == null) {
            menuItem.setAvailable(true);
        }
        if (menuItem.getCategory() != null && menuItem.getCategory().getId() != null) {
            Category category = categoryRepository.findById(menuItem.getCategory().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tồn tại danh mục với ID: " + menuItem.getCategory().getId()));
            menuItem.setCategory(category);
        }
        return repository.save(menuItem);
    }

    public MenuItem update(Long id, MenuItem updatedItem) {
        MenuItem existing = getById(id);
        existing.setName(updatedItem.getName());
        existing.setDescription(updatedItem.getDescription());
        existing.setPrice(updatedItem.getPrice());
        existing.setImageUrl(updatedItem.getImageUrl());
        if (updatedItem.getAvailable() != null) {
            existing.setAvailable(updatedItem.getAvailable());
        }
        if (updatedItem.getCategory() != null && updatedItem.getCategory().getId() != null) {
            Category category = categoryRepository.findById(updatedItem.getCategory().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tồn tại danh mục với ID: " + updatedItem.getCategory().getId()));
            existing.setCategory(category);
        }
        return repository.save(existing);
    }

    public void delete(Long id) {
        MenuItem existing = getById(id);
        repository.delete(existing);
    }
}
