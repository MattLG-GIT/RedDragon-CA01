
package com.reddragon.ca01.controller;

import com.reddragon.ca01.service.MenuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.reddragon.ca01.entity.MenuItem;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;

import com.reddragon.ca01.dto.MenuItemForm;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {


    @PostMapping("/menu/delete/{id}")
    public String deleteMenuItem(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        menuService.deleteMenuItem(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Dish deleted successfully!");

        return "redirect:/admin/menu";
    }

    @GetMapping("/menu/edit/{id}")
    public String showEditMenuItemForm(
            @PathVariable Long id,
            Model model) {

        MenuItem menuItem = menuService.getMenuItemById(id);

        MenuItemForm form = new MenuItemForm();

        form.setName(menuItem.getName());
        form.setDescription(menuItem.getDescription());
        form.setPrice(menuItem.getPrice());
        form.setCategoryId(
                menuItem.getCategory().getCategoryId());
        form.setImageUrl(menuItem.getImageUrl());
        form.setAvailable(menuItem.isAvailable());

        model.addAttribute("menuItemForm", form);
        model.addAttribute("menuItemId", id);

        model.addAttribute("categories",
                menuService.getAllCategories());

        return "admin/edit-menu-item";
    }

    @PostMapping("/menu/edit/{id}")
    public String updateMenuItem(
            @PathVariable Long id,
            @Valid @ModelAttribute("menuItemForm")
            MenuItemForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        menuService.getMenuItemById(id);

        if (!bindingResult.hasFieldErrors("categoryId")
                && !menuService.categoryExists(form.getCategoryId())) {

            bindingResult.rejectValue(
                    "categoryId",
                    "invalid.category",
                    "Please select a valid category.");
        }

        if (bindingResult.hasErrors()) {

            model.addAttribute("menuItemId", id);

            model.addAttribute("categories",
                    menuService.getAllCategories());

            return "admin/edit-menu-item";
        }

        menuService.updateMenuItem(
                id,
                form.getName(),
                form.getDescription(),
                form.getPrice(),
                form.getCategoryId(),
                form.getImageUrl(),
                form.isAvailable()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Dish updated successfully!");

        return "redirect:/admin/menu";
    }

    private final MenuService menuService;

    public AdminController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/menu/add")
    public String showAddMenuItemForm(Model model) {

        model.addAttribute("menuItemForm",
                new MenuItemForm());

        model.addAttribute("categories",
                menuService.getAllCategories());

        return "admin/add-menu-item";
    }

    @PostMapping("/menu/add")
    public String addMenuItem(
            @Valid @ModelAttribute("menuItemForm")
            MenuItemForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!bindingResult.hasFieldErrors("categoryId")
                && !menuService.categoryExists(form.getCategoryId())) {

            bindingResult.rejectValue(
                    "categoryId",
                    "invalid.category",
                    "Please select a valid category.");
        }

        if (bindingResult.hasErrors()) {

            model.addAttribute("categories",
                    menuService.getAllCategories());

            return "admin/add-menu-item";
        }

        MenuItem menuItem = new MenuItem();

        menuItem.setName(form.getName().trim());
        menuItem.setDescription(form.getDescription().trim());
        menuItem.setPrice(form.getPrice());
        menuItem.setImageUrl(form.getImageUrl());
        menuItem.setAvailable(form.isAvailable());

        menuService.createMenuItem(
                menuItem,
                form.getCategoryId());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "New dish added successfully!");

        return "redirect:/admin/menu";
    }

    @GetMapping("/menu")
    public String manageMenu(Model model) {

        model.addAttribute("menuItems",
                menuService.getAllMenuItems());

        model.addAttribute("totalItems",
                menuService.getTotalMenuItems());

        model.addAttribute("availableItems",
                menuService.getAvailableMenuItemCount());

        return "admin/menu-management";
    }
}
