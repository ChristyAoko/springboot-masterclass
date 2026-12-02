package com.christy.springboot_masterclass;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
public class GlobalExceptionHandlerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void unexpectedExceptionShouldReturn500() throws Exception {

        when(studentService.getStudentById(1))
                .thenThrow(new RuntimeException("Database connection failed"));

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isInternalServerError()) // HTTP Response is 500
                .andExpect(jsonPath("$.status").value(500)) // JSON Status field is 500
                .andExpect(jsonPath("$.message")
                        .value("An unexpected error occurred!"))
                .andExpect(jsonPath("$.errors").value(org.hamcrest.Matchers.nullValue()));  // No validation-errors field is returned.
                // .andDo(print());

    }

}