package org.example.springwebpet.repository;


import org.example.springwebpet.exception.EntityNotFoundException;
import org.example.springwebpet.model.UserDto;
import org.springframework.stereotype.Component;

@Component
public class UserDtoDictionary extends GenericDictionary<UserDto> {

    public UserDto getUserDtoById(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + id + " not found"));
    }
}
