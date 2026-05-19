package org.example.springwebpet.service;

import org.example.springwebpet.exception.EntityNotFoundException;
import org.example.springwebpet.model.PetDto;
import org.example.springwebpet.model.UserDto;
import org.example.springwebpet.repository.PetDtoDictionary;
import org.example.springwebpet.repository.UserDtoDictionary;
import org.springframework.stereotype.Service;

@Service
public class PetService {

    private final PetDtoDictionary petDtoDictionary;
    private final UserDtoDictionary userDtoDictionary;

    public PetService(PetDtoDictionary petDtoDictionary, UserDtoDictionary userDtoDictionary) {
        this.petDtoDictionary = petDtoDictionary;
        this.userDtoDictionary = userDtoDictionary;
    }

    public PetDto create(PetDto petDto) {
        Long userId = petDto.getUserId();
        UserDto user = userDtoDictionary.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User referenced by pet.userId = " + userId + " was not found"
                ));
        petDto.setId(null);
        PetDto result = petDtoDictionary.add(petDto);
        user.getPets().add(result);
        return result;
    }

    public PetDto getById(Long id) {
        return petDtoDictionary.getPetDtoById(id);
    }

    public PetDto update(Long id, PetDto petDto) {
        PetDto updatedPet = petDtoDictionary.getPetDtoById(id);
        updatedPet.setName(petDto.getName());
        return updatedPet;
    }

    public void delete(Long id) {
        boolean deleted = petDtoDictionary.deleteById(id);
        if (!deleted) {
            throw new EntityNotFoundException("Pet with id " + id + " not found");
        }
    }
}
