package org.example.springwebpet.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.example.springwebpet.model.PetDto;
import org.example.springwebpet.service.PetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@Validated
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping("/pets")
    public ResponseEntity<PetDto> createPet(@Valid @RequestBody PetDto petDto) {
        PetDto createdPet = petService.create(petDto);
        URI location = URI.create("/pets/" + createdPet.getId());

        return ResponseEntity
                .created(location)
                .body(createdPet);
    }

    @GetMapping("/pets/{id}")
    public PetDto getPetById(@Positive @PathVariable Long id) {
        return petService.getById(id);
    }

    @PutMapping("/pets/{id}")
    public PetDto updatePet(
            @Positive @PathVariable Long id,
            @Valid @RequestBody PetDto petDto
    ) {
        return petService.update(id, petDto);
    }

    @DeleteMapping("/pets/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePet(@Positive @PathVariable Long id) {
        petService.delete(id);
    }
}
