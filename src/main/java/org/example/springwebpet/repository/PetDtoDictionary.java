package org.example.springwebpet.repository;

import org.example.springwebpet.exception.EntityNotFoundException;
import org.example.springwebpet.model.PetDto;
import org.springframework.stereotype.Component;

@Component
public class PetDtoDictionary extends GenericDictionary<PetDto> {

    public PetDto getPetDtoById(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pet with id " + id + " not found"));
    }
}
