
package com.reddragon.ca01.service;

import com.reddragon.ca01.entity.MenuItem;
import com.reddragon.ca01.entity.Category;
import com.reddragon.ca01.repository.MenuItemRepository;
import com.reddragon.ca01.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

import java.math.BigDecimal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;
    private static final Logger logger =
            LoggerFactory.getLogger(MenuService.class);

    public MenuService(MenuItemRepository menuItemRepository,
                       CategoryRepository categoryRepository) {

        this.menuItemRepository = menuItemRepository;
        this.categoryRepository = categoryRepository;
    }

    // Retrieve available dishes for customers

    public List<MenuItem> getAvailableMenuItems() {
        return menuItemRepository.findByAvailableTrue();
    }

    // Group available dishes by category

    public Map<String, List<MenuItem>> getMenuItemsByCategory() {

        return getAvailableMenuItems()
                .stream()
                .sorted((a, b) -> a.getCategory().getCategoryId()
                        .compareTo(b.getCategory().getCategoryId()))
                .collect(Collectors.groupingBy(
                        item -> item.getCategory().getName(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    // Administrator dashboard functionality

    public List<MenuItem> getAllMenuItems() {
        return menuItemRepository.findAll();
    }

    public long getTotalMenuItems() {
        return menuItemRepository.count();
    }

    public long getAvailableMenuItemCount() {
        return menuItemRepository.findByAvailableTrue().size();
    }

    // Retrieve all categories for the dropdown

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Create a new menu item

    public void createMenuItem(MenuItem menuItem, Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid category"));

        menuItem.setMenuItemId(null);
        menuItem.setCategory(category);

        menuItemRepository.save(menuItem);
        logger.info("New menu item created.");
    }


    public MenuItem getMenuItemById(Long id) {

        return menuItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Menu item not found"));
    }

    @Transactional
    public void updateMenuItem(
            Long id,
            String name,
            String description,
            BigDecimal price,
            Long categoryId,
            String imageUrl,
            boolean available) {

        MenuItem menuItem = getMenuItemById(id);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid category"));

        menuItem.setName(name.trim());
        menuItem.setDescription(description.trim());
        menuItem.setPrice(price);
        menuItem.setCategory(category);
        menuItem.setImageUrl(imageUrl);
        menuItem.setAvailable(available);

        menuItemRepository.save(menuItem);
        logger.info("Menu item updated.");
    }


    @Transactional
    public void deleteMenuItem(Long id) {

        MenuItem menuItem = getMenuItemById(id);

        menuItemRepository.delete(menuItem);
        logger.info("Menu item deleted.");
    }

    public boolean categoryExists(Long categoryId) {

        return categoryId != null
                && categoryRepository.existsById(categoryId);
    }


}
