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

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PetControllerTest {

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
    void createPetShouldReturnCreatedPet() throws Exception {
        createUser();
        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Rex",
                                  "userId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/pets/1"))
                .andExpect(content().json("""
                        {
                          "id": 1,
                          "name": "Rex",
                          "userId": 1
                        }
                        """));
    }

    @Test
    void getPetByIdShouldReturnPet() throws Exception {
        createUser();
        createPet();
        mockMvc.perform(get("/pets/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "id": 1,
                          "name": "Rex",
                          "userId": 1
                        }
                        """));
    }

    @Test
    void updatePetShouldReturnUpdatedPet() throws Exception {
        createUser();
        createPet();

        mockMvc.perform(put("/pets/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Rex Updated",
                                  "userId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "id": 1,
                          "name": "Rex Updated",
                          "userId": 1
                        }
                        """));
    }

    @Test
    void deletePetShouldReturnNoContent() throws Exception {
        createUser();
        createPet();
        mockMvc.perform(delete("/pets/{id}", 1L))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/pets/{id}", 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Pet with id 1 not found"))
                .andExpect(jsonPath("$.instance").value("/pets/1"));
    }

    @Test
    void createPetShouldReturnBadRequestWhenNameIsBlank() throws Exception {
        createUser();
        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "userId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields.name").exists());
    }

    @Test
    void createPetShouldReturnBadRequestWhenUserIdIsMissing() throws Exception {
        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Rex"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields.userId").exists());
    }

    @Test
    void createPetShouldReturnBadRequestWhenUserIdIsNotPositive() throws Exception {
        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Rex",
                                  "userId": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields.userId").exists());
    }

    @Test
    void createPetShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Rex",
                                  "userId": 999
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("User referenced by pet.userId = 999 was not found"));
    }

    @Test
    void getPetByIdShouldReturnBadRequestWhenIdIsNotPositive() throws Exception {
        mockMvc.perform(get("/pets/{id}", 0L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPetByIdShouldReturnNotFoundWhenPetDoesNotExist() throws Exception {
        mockMvc.perform(get("/pets/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Pet with id 999 not found"))
                .andExpect(jsonPath("$.instance").value("/pets/999"));
    }

    @Test
    void updatePetShouldReturnNotFoundWhenPetDoesNotExist() throws Exception {
        createUser();
        mockMvc.perform(put("/pets/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Rex Updated",
                                  "userId": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Pet with id 999 not found"));
    }

    @Test
    void updatePetShouldReturnUpdatedPetWhenUserDoesNotExist() throws Exception {
        createUser();
        createPet();
        mockMvc.perform(put("/pets/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Rex Updated",
                                  "userId": 999
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "id": 1,
                          "name": "Rex Updated",
                          "userId": 1
                        }
                        """));
    }

    @Test
    void deletePetShouldReturnNotFoundWhenPetDoesNotExist() throws Exception {
        mockMvc.perform(delete("/pets/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Pet with id 999 not found"));
    }

    private void createUser() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 1,
                                  "name": "John",
                                  "email": "john@example.com",
                                  "age": 30,
                                  "pets": []
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/users/1")));
    }

    private void createPet() throws Exception {
        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Rex",
                                  "userId": 1
                                }
                                """))
                .andExpect(status().isCreated());
    }
}
