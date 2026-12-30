package com.cleycer.Votacion.controller;

import com.cleycer.Votacion.dto.AuthLoginRequestDto;
import com.cleycer.Votacion.dto.AuthResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/login")
    public ResponseEntity<AuthLoginRequestDto> login(@Valid @RequestBody AuthLoginRequestDto authLoginRequestDto)
    {
        if (!auttoken = AutManager.(authLoginRequestDto)){
            throw  new BadCredentialsException("Invalid Credentials");
        }else{
            
        }
        return ResponseEntity.ok(authLoginRequestDto);
    }

}
