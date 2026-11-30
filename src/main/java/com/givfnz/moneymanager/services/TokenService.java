package com.givfnz.moneymanager.services;

import com.givfnz.moneymanager.model.entities.UserModel;

public interface TokenService {
    public String generate(UserModel userModel);

    public String verifyTokenAndReturnId(String token);
    public String getTokenFromAuthHeader(String authHeader);
}
