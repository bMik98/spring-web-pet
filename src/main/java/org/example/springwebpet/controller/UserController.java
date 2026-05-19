package org.example.springwebpet.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.example.springwebpet.model.UserDto;
import org.example.springwebpet.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@Validated
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto) {
        UserDto createdUser = userService.create(userDto);
        URI location = URI.create("/users/" + createdUser.getId());
        return ResponseEntity
                .created(location)
                .body(createdUser);
    }

    @GetMapping("/users/{id}")
    public UserDto getUserById(@Positive @PathVariable Long id) {
        return userService.getById(id);
    }

    @PutMapping("/users/{id}")
    public UserDto updateUser(@Positive @PathVariable Long id, @Valid @RequestBody UserDto userDto) {
        return userService.update(id, userDto);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@Positive @PathVariable Long id) {
        userService.delete(id);
    }
}
