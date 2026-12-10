package com.cleycer.Votacion.controller;

import com.cleycer.Votacion.dto.UserRequestDto;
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
    private final ItfUsersService UserService;

    public UserRestController(ItfUsersService userService) {
        UserService = userService;
    }

    //traer todos los usuarios
    @GetMapping
    public List<com.cleycer.Votacion.dto.UserResponseDto> getUsesrs() {
        return UserService.getUsers();
    }

    //traer un solo producto
    @GetMapping("/{codUser}")
    //el "?" indica que la respuesta puede ser el usuario o un null se llama  "opcional"
    public ResponseEntity<?> searchUser(@PathVariable Long codUser) {
        com.cleycer.Votacion.dto.UserResponseDto user = UserService.searchUserDto(codUser);
        if (user == null) {
            throw new ResourceNotFoundException("User Not Foun: "+ codUser);
        }
        return ResponseEntity.ok(user);
    }

    //crear usuario
    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody UserRequestDto userRequestDto) {
        com.cleycer.Votacion.dto.UserResponseDto newUser = UserService.createUser(userRequestDto);

        if (newUser == null) {
            throw  new BadRequestException("the data to save no are valid");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newUser);
    }

    @PostMapping("/entity")
    public ResponseEntity<?> createUserEntity(@RequestBody Users userData) {
        Users newUser = UserService.createUser(userData);

        if (newUser == null) {
            throw  new BadRequestException("the data to save no are valid");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newUser);
    }

    //editar usuario
    @PutMapping("/{codUser}")
    public ResponseEntity<?> editUser(@PathVariable Long codUser, @Valid @RequestBody UserRequestDto userRequestDto) {
        com.cleycer.Votacion.dto.UserResponseDto editUser = UserService.editUser(codUser, userRequestDto);
        if (editUser == null) {
            throw  new BadRequestException("Error to edit User");
        }
        return ResponseEntity.ok(editUser);
    }

    @PutMapping("/{codUser}/entity")
    public ResponseEntity<?> editUserEntity(@PathVariable Long codUser, @RequestBody Users UserEditData) {
        Users editUser = UserService.editUser(codUser, UserEditData);
        if (editUser == null) {
            throw  new BadRequestException("Error to edit User");
        }
        return ResponseEntity.ok(editUser);
    }

    //borrar usuario "mala practica"
    @DeleteMapping("/{codUser}")
    public ResponseEntity<String> deleteUser (@PathVariable Long codUser){
        boolean delete = UserService.deleteUser(codUser);
        if (delete == false){
           throw new ResourceNotFoundException("UserId: " + codUser + " not Found");
        }
        return ResponseEntity.ok("User Deleted");
    }

}
