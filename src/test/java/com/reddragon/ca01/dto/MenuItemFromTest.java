
package com.reddragon.ca01.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MenuItemFormTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private MenuItemForm form;

    @BeforeAll
    static void initialiseValidator() {

        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {

        factory.close();
    }

    @BeforeEach
    void setUp() {

        form = new MenuItemForm();

        form.setName("Chicken Fried Rice");
        form.setDescription("Rice with chicken and vegetables");
        form.setPrice(new BigDecimal("10.95"));
        form.setCategoryId(1L);
        form.setAvailable(true);
    }

    @Test
    void testValidForm() {

        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void testBlankName() {

        form.setName("   ");

        assertFalse(
                validator.validateProperty(form, "name")
                        .isEmpty()
        );
    }

    @Test
    void testNegativePrice() {

        form.setPrice(new BigDecimal("-5.00"));

        assertFalse(
                validator.validateProperty(form, "price")
                        .isEmpty()
        );
    }

    @Test
    void testZeroPrice() {

        form.setPrice(BigDecimal.ZERO);

        assertFalse(
                validator.validateProperty(form, "price")
                        .isEmpty()
        );
    }

    @Test
    void testInvalidDecimalPlaces() {

        form.setPrice(new BigDecimal("5.999"));

        assertFalse(
                validator.validateProperty(form, "price")
                        .isEmpty()
        );
    }

    @Test
    void testMissingCategory() {

        form.setCategoryId(null);

        assertFalse(
                validator.validateProperty(form, "categoryId")
                        .isEmpty()
        );
    }

    @Test
    void testExcessiveNameLength() {

        form.setName("A".repeat(101));

        assertFalse(
                validator.validateProperty(form, "name")
                        .isEmpty()
        );
    }
}
