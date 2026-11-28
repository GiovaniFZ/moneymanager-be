package com.givfnz.moneymanager.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.givfnz.moneymanager.model.entities.IncomeModel;
import com.givfnz.moneymanager.model.entities.UserModel;
import com.givfnz.moneymanager.model.repositories.IncomeRepository;
import com.givfnz.moneymanager.model.repositories.UserRepository;

@RestController
@RequestMapping(value = "/api/income")
public class IncomeController {
    private UserRepository userRepository;
    private IncomeRepository incomeRepository;

    public IncomeController(UserRepository userRepository, IncomeRepository incomeRepository) {
        this.userRepository = userRepository;
        this.incomeRepository = incomeRepository;
    }

    @PostMapping("/create")
    public ResponseEntity<IncomeModel> registerIncome(@RequestBody IncomeModel incomeModel, @RequestHeader UUID id) {
        var user = verifyIfUserExists(id);
        createIncome(user, incomeModel);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    private UserModel verifyIfUserExists(UUID id) {
        var user = this.userRepository.findById(id)
                .orElseThrow(() -> new Error("User does not exist"));
        return user;
    }

    private void createIncome(UserModel user, IncomeModel incomeModel) {
        this.incomeRepository.save(incomeModel);
    }

}