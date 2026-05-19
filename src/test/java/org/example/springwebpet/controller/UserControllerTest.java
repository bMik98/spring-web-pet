package org.example.springwebpet.controller;

import org.example.springwebpet.repository.PetDtoDictionary;
import org.example.springwebpet.repository.UserDtoDictionary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDtoDictionary userDtoDictionary;

    @Autowired
    private PetDtoDictionary petDtoDictionary;

    @BeforeEach
    void setUp() {
        petDtoDictionary.clean();
        userDtoDictionary.clean();
    }

    @Test
    void createUserShouldReturnCreatedUser() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "John",
                                  "email": "john@example.com",
                                  "age": 30,
                                  "pets": []
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/users/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.pets").isArray());
    }


    @Test
    void getUserByIdShouldReturnUser() throws Exception {
        createUser();

        mockMvc.perform(get("/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.age").value(30));
    }

    @Test
    void updateUserShouldReturnUpdatedUser() throws Exception {
        createUser();

        mockMvc.perform(put("/users/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "John Updated",
                                  "email": "john.updated@example.com",
                                  "age": 31,
                                  "pets": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.email").value("john.updated@example.com"))
                .andExpect(jsonPath("$.age").value(31))
                .andExpect(jsonPath("$.pets").isArray());
    }

    @Test
    void updateUserWithPetsShouldReturnUpdatedUserWithUnchangedPets() throws Exception {
        createUser();

        mockMvc.perform(put("/users/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "John Updated",
                                  "email": "john.updated@example.com",
                                  "age": 31,
                                  "pets": [
                                    {
                                      "name": "Rex Updated",
                                      "userId": 1
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "id": 1,
                          "name": "John Updated",
                          "email": "john.updated@example.com",
                          "age": 31,
                          "pets": []
                        }
                        """));
    }

    @Test
    void deleteUserShouldReturnNoContent() throws Exception {
        createUser();

        mockMvc.perform(delete("/users/{id}", 1L))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/users/{id}", 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("User with id 1 not found"))
                .andExpect(jsonPath("$.instance").value("/users/1"));
    }

    @Test
    void createUserShouldReturnBadRequestWhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "john@example.com",
                                  "age": 30,
                                  "pets": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields.name").exists());
    }

    @Test
    void createUserShouldReturnBadRequestWhenEmailIsInvalid() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "John",
                                  "email": "invalid-email",
                                  "age": 30,
                                  "pets": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields.email").exists());
    }

    @Test
    void createUserShouldReturnBadRequestWhenAgeIsNotPositive() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "John",
                                  "email": "john@example.com",
                                  "age": 0,
                                  "pets": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields.age").exists());
    }

    @Test
    void createUserShouldReturnBadRequestWhenNestedPetIsInvalid() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "John",
                                  "email": "john@example.com",
                                  "age": 30,
                                  "pets": [
                                    {
                                      "name": ""
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields['pets[0].name']").exists());
    }

    @Test
    void getUserByIdShouldReturnBadRequestWhenIdIsNotPositive() throws Exception {
        mockMvc.perform(get("/users/{id}", 0L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getUserByIdShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        mockMvc.perform(get("/users/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("User with id 999 not found"))
                .andExpect(jsonPath("$.instance").value("/users/999"));
    }

    @Test
    void updateUserShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        mockMvc.perform(put("/users/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "John Updated",
                                  "email": "john.updated@example.com",
                                  "age": 31,
                                  "pets": []
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("User with id 999 not found"));
    }

    @Test
    void deleteUserShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        mockMvc.perform(delete("/users/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("User with id 999 not found"));
    }

    private void createUser() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "John",
                                  "email": "john@example.com",
                                  "age": 30,
                                  "pets": []
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/users/1"));
    }
}
