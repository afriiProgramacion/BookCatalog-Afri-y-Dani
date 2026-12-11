package com.example.catalog;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import com.example.catalog.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class BookControllerMockTest {

    @Autowired MockMvc mvc;

    @MockitoBean BookService service;

    private static final BookResponseDTO BOOK =
        new BookResponseDTO(7L, "978-1", "Refactoring", "Fowler", 1999);

    private static final String VALID_JSON = """
            {"isbn":"978-1","title":"Refactoring","author":"Fowler","year":1999}
            """;

    @Test void listDelegatesToService() throws Exception {
        when(service.list()).thenReturn(List.of(BOOK));

        mvc.perform(get("/books"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id").value(7))
            .andExpect(jsonPath("$[0].title").value("Refactoring"));

        verify(service).list();
    }

    @Test void getOneDelegatesToService() throws Exception {
        when(service.getOne(7L)).thenReturn(BOOK);

        mvc.perform(get("/books/7"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.author").value("Fowler"));

        verify(service).getOne(7L);
    }

    @Test void createReturnsCreatedWithLocationFromService() throws Exception {
        when(service.create(any(BookRequestDTO.class))).thenReturn(BOOK);

        mvc.perform(post("/books").contentType("application/json").content(VALID_JSON))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/books/7"))
            .andExpect(jsonPath("$.title").value("Refactoring"));

        verify(service).create(any(BookRequestDTO.class));
    }

    @Test void updateDelegatesToService() throws Exception {
        BookResponseDTO updated = new BookResponseDTO(7L, "978-1", "Refactoring 2", "Fowler", 2018);
        when(service.update(eq(7L), any(BookRequestDTO.class))).thenReturn(updated);

        String body = """
                {"isbn":"978-1","title":"Refactoring 2","author":"Fowler","year":2018}
                """;
        mvc.perform(put("/books/7").contentType("application/json").content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.year").value(2018));

        verify(service).update(eq(7L), any(BookRequestDTO.class));
    }

    @Test void deleteDelegatesToService() throws Exception {
        mvc.perform(delete("/books/7"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        verify(service).delete(7L);
    }
}
