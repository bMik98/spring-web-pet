package org.example.springwebpet.service;

import org.example.springwebpet.model.PetDto;
import org.example.springwebpet.model.UserDto;
import org.example.springwebpet.repository.PetDtoDictionary;
import org.example.springwebpet.repository.UserDtoDictionary;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserDtoDictionary userDtoDictionary;
    private final PetDtoDictionary petDtoDictionary;

    public UserService(UserDtoDictionary userDtoDictionary, PetDtoDictionary petDtoDictionary) {
        this.userDtoDictionary = userDtoDictionary;
        this.petDtoDictionary = petDtoDictionary;
    }

    public UserDto create(UserDto userDto) {
        userDto.setId(null);
        return userDtoDictionary.add(userDto);
    }

    public UserDto getById(Long id) {
        return userDtoDictionary.getUserDtoById(id);
    }

    public UserDto update(Long id, UserDto userDto) {
        UserDto updatedUser = userDtoDictionary.getUserDtoById(id);
        updatedUser.setName(userDto.getName());
        updatedUser.setEmail(userDto.getEmail());
        updatedUser.setAge(userDto.getAge());
        return updatedUser;
    }

    public void delete(Long id) {
        UserDto userToDelete = userDtoDictionary.getUserDtoById(id);
        userDtoDictionary.deleteById(id);
        userToDelete.getPets().stream()
                .map(PetDto::getId)
                .forEach(petDtoDictionary::deleteById);
    }
}
