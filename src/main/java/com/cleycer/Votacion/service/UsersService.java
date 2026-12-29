package com.cleycer.Votacion.service;

import com.cleycer.Votacion.dto.UserRequestDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.exception.ResourceNotFoundException;
import com.cleycer.Votacion.model.Users;
import com.cleycer.Votacion.repository.ItfUsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.cleycer.Votacion.config.SecurityBeansConfig;

import java.util.List;

@Service
public class UsersService implements ItfUsersService {

    private final ItfUsersRepository userRepo;

    public UsersService(ItfUsersRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public List<com.cleycer.Votacion.dto.UserResponseDto> getUsers() {
        return userRepo.findAll().stream().map(com.cleycer.Votacion.mapper.UserMapper::toDto)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public com.cleycer.Votacion.dto.UserResponseDto searchUserDto(Long codUser) {
        Users user = userRepo.findById(codUser)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + codUser));
        return com.cleycer.Votacion.mapper.UserMapper.toDto(user);
    }

    @Override
    public Users searchUser(Long codUser) {
        // Devuelve null para compatibilidad con UserWebController (Thymeleaf)
        return userRepo.findById(codUser).orElse(null);
    }

    @Override
    public Users createUser(Users userData) {
        // Método de entidad: mantiene contrato null para Thymeleaf/WebController
        if (userData == null) {
            return null;
        }
        boolean valido = this.validateDataUSer(userData);
        if (!valido) {
            return null;
        }
        final String passwordHas = passwordEncoder.encode(userData.getPassword());
        userData.setPassword(passwordHas);
        return userRepo.save(userData);
    }

    @Override
    public Users editUser(Long codUsers, Users userData) {
        // Método de entidad: mantiene contrato null para Thymeleaf/WebController
        Users userExisting = searchUser(codUsers);
        if (userExisting == null) {
            return null;
        }
        boolean valido = this.validateDataUSer(userData);
        if (!valido) {
            return null;
        }
        if (!userData.getPassword().startsWith("$2")){
        final String passwordHas = passwordEncoder.encode(userData.getPassword());
            userData.setPassword(passwordHas);
        }
        userExisting.setPassword(userData.getPassword());
        userExisting.setEmail(userData.getEmail());
        userExisting.setUsername(userData.getUsername());
        return userRepo.save(userExisting);
    }

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Override
    public com.cleycer.Votacion.dto.UserResponseDto createUser(UserRequestDto userRequestDto) {
        if (userRequestDto == null) {
            throw new BadRequestException("Request body is required");
        }

        Users user = new Users();
        user.setUsername(userRequestDto.getUsername());
        user.setEmail(userRequestDto.getEmail());

        user.setPassword(userRequestDto.getPassword());
        user.setRol(userRequestDto.getRol());

        validateDataUserOrThrow(user);

        final String passwordHas = passwordEncoder.encode(userRequestDto.getPassword());
        user.setPassword(passwordHas);
        Users saved = userRepo.save(user);
        return com.cleycer.Votacion.mapper.UserMapper.toDto(saved);
    }

    @Override
    public com.cleycer.Votacion.dto.UserResponseDto editUser(Long codUsers, UserRequestDto userRequestDto) {
        if (userRequestDto == null) {
            throw new BadRequestException("Request body is required");
        }
        Users userExisting = userRepo.findById(codUsers)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + codUsers));



        Users user = new Users();
        user.setUsername(userRequestDto.getUsername());
        user.setEmail(userRequestDto.getEmail());

        user.setPassword(userRequestDto.getPassword());
        user.setRol(userRequestDto.getRol());

        validateDataUserOrThrow(user);

        userExisting.setUsername(user.getUsername());
        userExisting.setEmail(user.getEmail());
        if (!userRequestDto.getPassword().startsWith("$2")){
            final String passwordHas = passwordEncoder.encode(userRequestDto.getPassword());
            user.setPassword(passwordHas);
        }
        userExisting.setPassword(user.getPassword());
        userExisting.setRol(user.getRol());

        Users saved = userRepo.save(userExisting);
        return com.cleycer.Votacion.mapper.UserMapper.toDto(saved);
    }

    @Override
    public boolean deleteUser(Long codUser) {
        // Mantiene contrato boolean para compatibilidad con UserWebController
        Users userExisting = userRepo.findById(codUser).orElse(null);
        if (userExisting == null) {
            return false;
        }
        userRepo.delete(userExisting);
        return true;
    }

    public boolean validateDataUSer(Users userData) {
        if (userData.getUsername() == null || userData.getUsername().isBlank()) {
            return false;
        }
        if (userData.getEmail() == null || userData.getEmail().isBlank()) {
            return false;
        }
        if (userData.getPassword() == null || userData.getPassword().isBlank()) {
            return false;
        }
        if (userData.getRol() == null || userData.getRol().isBlank()) {
            return false;
        }
        return true;
    }

    private void validateDataUserOrThrow(Users userData) {
        if (userData.getUsername() == null || userData.getUsername().isBlank()) {
            throw new BadRequestException("username is required");
        }
        if (userData.getEmail() == null || userData.getEmail().isBlank()) {
            throw new BadRequestException("email is required");
        }
        if (userData.getPassword() == null || userData.getPassword().isBlank()) {
            throw new BadRequestException("password is required");
        }
        if (userData.getRol() == null || userData.getRol().isBlank()) {
            throw new BadRequestException("rol is required");
        }
    }
}
