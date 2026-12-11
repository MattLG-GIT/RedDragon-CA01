
package com.reddragon.ca01.repository;

import com.reddragon.ca01.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

}
