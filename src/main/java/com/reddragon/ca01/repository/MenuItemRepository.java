
package com.reddragon.ca01.repository;

import com.reddragon.ca01.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface MenuItemRepository
        extends JpaRepository<MenuItem, Long> {

    @EntityGraph(attributePaths = "category")
    List<MenuItem> findByAvailableTrue();

    @Override
    @EntityGraph(attributePaths = "category")
    List<MenuItem> findAll();

}
