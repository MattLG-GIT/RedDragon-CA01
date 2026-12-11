
package com.reddragon.ca01.security;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void visitorCanAccessHomepage() throws Exception {

        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void visitorCannotAccessAdmin() throws Exception {

        mockMvc.perform(get("/admin/menu"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void customerCannotAccessAdmin() throws Exception {

        mockMvc.perform(get("/admin/menu")
                        .with(user("customer@example.com")
                                .roles("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessDashboard() throws Exception {

        mockMvc.perform(get("/admin/menu")
                        .with(user("admin@example.com")
                                .roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void visitorCannotAccessCheckout() throws Exception {

        mockMvc.perform(get("/checkout"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void postWithoutCsrfTokenIsRejected() throws Exception {

        mockMvc.perform(post("/admin/menu/delete/1")
                        .with(user("admin@example.com")
                                .roles("ADMIN")))
                .andExpect(status().isForbidden());
    }
}
