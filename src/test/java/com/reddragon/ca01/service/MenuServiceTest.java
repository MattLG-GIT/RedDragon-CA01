
package com.reddragon.ca01.service;

import com.reddragon.ca01.entity.Category;
import com.reddragon.ca01.entity.MenuItem;
import com.reddragon.ca01.repository.CategoryRepository;
import com.reddragon.ca01.repository.MenuItemRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.reddragon.ca01.entity.AppUser;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private MenuService menuService;

    private MenuItem menuItem;
    private Category category;

    @BeforeEach
    void setUp() {

        category = new Category();
        category.setCategoryId(1L);
        category.setName("Starters");

        menuItem = new MenuItem();
        menuItem.setMenuItemId(1L);
        menuItem.setName("Spring Rolls");
        menuItem.setDescription("Crispy vegetable rolls");
        menuItem.setPrice(new BigDecimal("4.50"));
        menuItem.setCategory(category);
        menuItem.setAvailable(true);
    }

    // TEST 1 - Read

    @Test
    void testGetAllMenuItems() {

        when(menuItemRepository.findAll())
                .thenReturn(List.of(menuItem));

        List<MenuItem> result =
                menuService.getAllMenuItems();

        assertEquals(1, result.size());
        assertEquals("Spring Rolls",
                result.get(0).getName());

        verify(menuItemRepository).findAll();
    }

    // TEST 2 - Create

    @Test
    void testCreateMenuItem() {

        MenuItem newItem = new MenuItem();
        newItem.setName("Chicken Satay");
        newItem.setDescription("Grilled chicken");
        newItem.setPrice(new BigDecimal("6.50"));
        newItem.setAvailable(true);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        menuService.createMenuItem(newItem, 1L);

        assertNull(newItem.getMenuItemId());
        assertEquals(category, newItem.getCategory());

        verify(menuItemRepository).save(newItem);
    }

    // TEST 3 - Update

    @Test
    void testUpdateMenuItem() {

        when(menuItemRepository.findById(1L))
                .thenReturn(Optional.of(menuItem));

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        menuService.updateMenuItem(
                1L,
                "Updated Spring Rolls",
                "Updated description",
                new BigDecimal("5.50"),
                1L,
                "/images/spring-rolls.jpg",
                false
        );

        assertEquals("Updated Spring Rolls",
                menuItem.getName());

        assertEquals(new BigDecimal("5.50"),
                menuItem.getPrice());

        assertFalse(menuItem.isAvailable());

        assertEquals(1L, menuItem.getMenuItemId());

        verify(menuItemRepository).save(menuItem);
    }

    // TEST 4 - Delete

    @Test
    void testDeleteMenuItem() {

        when(menuItemRepository.findById(1L))
                .thenReturn(Optional.of(menuItem));

        menuService.deleteMenuItem(1L);

        verify(menuItemRepository).delete(menuItem);
    }

    // TEST 5 - Error handling

    @Test
    void testMenuItemNotFound() {

        when(menuItemRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> menuService.getMenuItemById(999L)
                );

        assertEquals(404,
                exception.getStatusCode().value());
    }
}
