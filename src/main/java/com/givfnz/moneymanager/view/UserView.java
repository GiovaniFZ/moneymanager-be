package com.givfnz.moneymanager.view;

import java.util.Map;

import org.springframework.http.ResponseEntity;

public class UserView {
    public ResponseEntity<Map<String, String>> showLogin(String jwt) {
        return ResponseEntity.ok(Map.of("access_token", jwt));
    }

}
