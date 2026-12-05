package com.example.menuservice.service;

import com.example.menuservice.dto.MenuItemRequest;
import com.example.menuservice.dto.MenuItemResponse;
import com.example.menuservice.entity.Category;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.exception.BadRequestException;
import com.example.menuservice.exception.ResourceNotFoundException;
import com.example.menuservice.repository.CategoryRepository;
import com.example.menuservice.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuItemService {

    private final MenuItemRepository repository;
    private final CategoryRepository categoryRepository;

    public MenuItemService(MenuItemRepository repository, CategoryRepository categoryRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
    }

    private MenuItemResponse toResponse(MenuItem item) {
        Category category = item.getCategory();
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getImageUrl(),
                item.getAvailable(),
                category == null ? null : category.getId(),
                category == null ? null : category.getName()
        );
    }

    private MenuItem findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món: " + id));
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BadRequestException("Danh mục không tồn tại: " + categoryId));
    }

    public List<MenuItemResponse> getAll(Long categoryId) {
        List<MenuItem> items = categoryId == null
                ? repository.findAll()
                : repository.findByCategoryId(categoryId);
        return items.stream()
                .map(this::toResponse)
                .toList();
    }

    public MenuItemResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    private void apply(MenuItem item, MenuItemRequest request) {
        item.setName(request.name().trim());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setImageUrl(request.imageUrl());
        item.setCategory(findCategory(request.categoryId()));
    }

    @Transactional
    public MenuItemResponse create(MenuItemRequest request) {
        MenuItem item = new MenuItem();
        apply(item, request);
        item.setAvailable(request.available() == null ? Boolean.TRUE : request.available());
        return toResponse(repository.save(item));
    }

    @Transactional
    public MenuItemResponse update(Long id, MenuItemRequest request) {
        MenuItem item = findEntity(id);
        apply(item, request);
        if (request.available() != null) {
            item.setAvailable(request.available());
        }
        return toResponse(repository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }
}
