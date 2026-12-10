package com.cleycer.Votacion.service;

import com.cleycer.Votacion.dto.UserRequestDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.exception.ResourceNotFoundException;
import com.cleycer.Votacion.model.Users;
import com.cleycer.Votacion.repository.ItfUsersRepository;
import org.springframework.stereotype.Service;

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
        Users user = userRepo.findById(codUser).orElseThrow(()->new ResourceNotFoundException("User not found: " + codUser));
        return com.cleycer.Votacion.mapper.UserMapper.toDto(user);
    }

    @Override
    public Users searchUser(Long codUser) {
        return userRepo.findById(codUser).orElseThrow(()->new ResourceNotFoundException("User not found: " + codUser));
    }

    @Override
    public Users createUser(Users userData) {
        if (userData==null)
        {
            throw new BadRequestException("Bad Request body required");//400
        }

        //valida si algun dato del objeto es null de ser asi no pasa
        boolean valido = this.validateDataUSer(userData);
        if(valido == false)
        {
            throw new BadRequestException("Bad Request body: "+userData);//400
        }

        //por si depues de guardar el dato se necesita el id para unaventana nueva
        return userRepo.save(userData) ;
    }

    @Override
    public Users editUser(Long codUsers, Users userData) {
        Users userExisting = searchUser(codUsers);
        //valida si el objeto en si es null
        if (userExisting == null) {
            throw new ResourceNotFoundException("User not foun: "+codUsers);// 404
        }
        //valida si algun dato del objeto es null de ser asi no pasa
        boolean valido = this.validateDataUSer(userData);
        if (valido == false) {
            throw new BadRequestException("Bad Request body: "+userData);//400
        }

        userExisting.setEmail(userData.getEmail());
        userExisting.setUsername(userData.getUsername());

        return userRepo.save(userExisting);
    }

    @Override
    public com.cleycer.Votacion.dto.UserResponseDto createUser(UserRequestDto userRequestDto) {
        if (userRequestDto == null) {
            throw new BadRequestException("Bad Request body: "+userRequestDto );//400
        }

        Users user = new Users();
        user.setUsername(userRequestDto.getUsername());
        user.setEmail(userRequestDto.getEmail());
        user.setPassword(userRequestDto.getPassword());
        user.setRol(userRequestDto.getRol());

        boolean valido = this.validateDataUSer(user);
        if (valido == false) {
            throw new BadRequestException("Bad Request body: "+userRequestDto);//400
        }

        Users saved = userRepo.save(user);
        return com.cleycer.Votacion.mapper.UserMapper.toDto(saved);
    }

    @Override
    public com.cleycer.Votacion.dto.UserResponseDto editUser(Long codUsers, UserRequestDto userRequestDto) {
        if (userRequestDto == null) {
            throw new BadRequestException("Bad Request body: "+userRequestDto );//400
        }
        Users userExisting = searchUser(codUsers);
        if (userExisting == null) {
            throw new ResourceNotFoundException("User not found: "+codUsers);
        }

        Users user = new Users();
        user.setUsername(userRequestDto.getUsername());
        user.setEmail(userRequestDto.getEmail());
        user.setPassword(userRequestDto.getPassword());
        user.setRol(userRequestDto.getRol());

        boolean valido = this.validateDataUSer(user);
        if (valido == false) {
            throw new BadRequestException("Bad Request body: "+userRequestDto );//400
        }

        userExisting.setUsername(user.getUsername());
        userExisting.setEmail(user.getEmail());
        userExisting.setPassword(user.getPassword());
        userExisting.setRol(user.getRol());

        Users saved = userRepo.save(userExisting);
        return com.cleycer.Votacion.mapper.UserMapper.toDto(saved);
    }

    @Override
    public boolean deleteUser(Long codUser) {

        Users userExisting = searchUser(codUser);

        if (userExisting == null)
        {
            throw new ResourceNotFoundException("User not found: "+codUser);
        }
        userRepo.delete(userExisting);
        return true;
    }

    public boolean validateDataUSer(Users userData)
    {
        if (userData.getUsername()==null || userData.getUsername().isBlank())
        {
            return false;
        }

        if (userData.getEmail()==null || userData.getEmail().isBlank())
        {
            return false;
        }

        if (userData.getPassword()==null || userData.getPassword().isBlank())
        {
            return false;
        }

        if (userData.getRol()==null || userData.getRol().isBlank())
        {
            return false;
        }
        return true;
    }
}
