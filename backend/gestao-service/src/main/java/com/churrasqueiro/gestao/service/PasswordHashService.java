package com.churrasqueiro.gestao.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordHashService {

    private final PasswordEncoder passwordEncoder;

    public PasswordHashService(PasswordEncoder passwordEncoder){
        this.passwordEncoder = passwordEncoder;
    }

    public String hashPassword(String password){
        return passwordEncoder.encode(password);
    }

    public boolean isPasswordCorrect(String password, String encondedPassword){
        return passwordEncoder.matches(password, encondedPassword);
    }
}
