package com.cleycer.Votacion.controller;

import com.cleycer.Votacion.dto.UserRequestDto;
import com.cleycer.Votacion.dto.UserResponseDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.exception.ResourceNotFoundException;
import com.cleycer.Votacion.model.Users;
import com.cleycer.Votacion.service.ItfUsersService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/Users")
public class UserRestController {

    private final ItfUsersService userService;

    public UserRestController(ItfUsersService userService) {
        this.userService = userService;
    }

    //traer todos los usuarios
    @GetMapping
    public List<UserResponseDto> getUsers() {
        return userService.getUsers();
    }

    //traer un solo usuario (404 si no existe, lo lanza el servicio)
    @GetMapping("/{codUser}")
    public ResponseEntity<UserResponseDto> searchUser(@PathVariable Long codUser) {
        return ResponseEntity.ok(userService.searchUserDto(codUser));
    }

    //crear usuario (400 si los datos no son validos, lo lanza el servicio)
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto userRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(userRequestDto));
    }

    //endpoint de compatibilidad que recibe la entidad
    @PostMapping("/entity")
    public ResponseEntity<Users> createUserEntity(@RequestBody Users userData) {
        Users newUser = userService.createUser(userData);
        if (newUser == null) {
            throw new BadRequestException("the data to save are not valid");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newUser);
    }

    //editar usuario
    @PutMapping("/{codUser}")
    public ResponseEntity<UserResponseDto> editUser(@PathVariable Long codUser,
            @Valid @RequestBody UserRequestDto userRequestDto) {
        return ResponseEntity.ok(userService.editUser(codUser, userRequestDto));
    }

    @PutMapping("/{codUser}/entity")
    public ResponseEntity<Users> editUserEntity(@PathVariable Long codUser,
            @RequestBody Users userEditData) {
        Users editUser = userService.editUser(codUser, userEditData);
        if (editUser == null) {
            throw new BadRequestException("Error to edit User");
        }
        return ResponseEntity.ok(editUser);
    }

    //borrar usuario
    @DeleteMapping("/{codUser}")
    public ResponseEntity<String> deleteUser(@PathVariable Long codUser) {
        boolean deleted = userService.deleteUser(codUser);
        if (!deleted) {
            throw new ResourceNotFoundException("User not found: " + codUser);
        }
        return ResponseEntity.ok("User Deleted");
    }
}
