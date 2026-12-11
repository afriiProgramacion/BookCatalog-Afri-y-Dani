package com.example.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookErrorsIntegrationTest {

    @Autowired MockMvc mvc;

    private static final String VALID_JSON = """
            {"isbn":"978-1","title":"Refactoring","author":"Fowler","year":1999}
            """;

    private static final String INVALID_JSON = """
            {"isbn":"","title":"","author":"","year":-1}
            """;

    @Test void getMissingBookReturns404WithUniformError() throws Exception {
        mvc.perform(get("/books/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Not Found"))
            .andExpect(jsonPath("$.message").value(containsString("999")))
            .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test void updateMissingBookReturns404WithUniformError() throws Exception {
        mvc.perform(put("/books/999").contentType("application/json").content(VALID_JSON))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Not Found"))
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test void deleteMissingBookReturns404WithUniformError() throws Exception {
        mvc.perform(delete("/books/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Not Found"))
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test void createInvalidBookReturns400WithUniformError() throws Exception {
        mvc.perform(post("/books").contentType("application/json").content(INVALID_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Bad Request"))
            .andExpect(jsonPath("$.message").value(containsString("title")))
            .andExpect(jsonPath("$.timestamp").exists());

        mvc.perform(get("/books"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test void updateInvalidBookReturns400WithUniformError() throws Exception {
        String location = mvc.perform(post("/books").contentType("application/json").content(VALID_JSON))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location).contentType("application/json").content(INVALID_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Bad Request"))
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test void malformedJsonReturns400WithUniformError() throws Exception {
        mvc.perform(post("/books").contentType("application/json").content("{\"isbn\":"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Bad Request"))
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.timestamp").exists());
    }
}
