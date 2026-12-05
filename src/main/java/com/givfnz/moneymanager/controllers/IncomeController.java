package com.givfnz.moneymanager.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.givfnz.moneymanager.model.entities.IncomeModel;
import com.givfnz.moneymanager.model.entities.UserModel;
import com.givfnz.moneymanager.model.repositories.IncomeRepository;
import com.givfnz.moneymanager.model.repositories.UserRepository;
import com.givfnz.moneymanager.services.TokenService;
import com.givfnz.moneymanager.view.IncomeView;

@RestController
@RequestMapping(value = "/api/income")
public class IncomeController {
    private UserRepository userRepository;
    private IncomeRepository incomeRepository;
    private TokenService tokenService;
    private IncomeView incomeView;

    public IncomeController(UserRepository userRepository, IncomeRepository incomeRepository,
            TokenService tokenService) {
        this.userRepository = userRepository;
        this.incomeRepository = incomeRepository;
        this.tokenService = tokenService;
    }

    @PostMapping("/create")
    public ResponseEntity<IncomeModel> registerIncome(@Valid @RequestBody IncomeModel incomeModel,
            @RequestHeader("Authorization") String authHeader) {
        String id = this.tokenService.verifyTokenAndReturnId(authHeader);
        var user = verifyIfUserExists(UUID.fromString(id));
        createIncome(user, incomeModel);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    private UserModel verifyIfUserExists(UUID id) {
        var user = this.userRepository.findById(id)
                .orElseThrow(() -> new Error("User does not exist"));
        return user;
    }

    private void createIncome(UserModel user, IncomeModel incomeModel) {
        IncomeModel income = new IncomeModel();
        income.setDescription(incomeModel.getDescription());
        income.setAmount(incomeModel.getAmount());
        income.setCategoryId(incomeModel.getCategoryId());
        income.setIncomeType(incomeModel.getIncomeType());
        income.setUserId(user.getId());
        income.setPeriodType(incomeModel.getPeriodType());
        income.setCreatedAt(LocalDateTime.now());
        income.setUpdatedAt(LocalDateTime.now());
        this.incomeRepository.save(income);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getUserIncomes(
            @RequestParam int month,
            @RequestParam int year,
            @RequestHeader("Authorization") String authHeader) {
        String id = this.tokenService.verifyTokenAndReturnId(authHeader);
        var user = verifyIfUserExists(UUID.fromString(id));
        var userIncomes = this.getUserIncomes(user);
        incomeView = new IncomeView();
        return incomeView.showUserIncomes(userIncomes, month, year);
    }

    private List<IncomeModel> getUserIncomes(UserModel user) {
        return this.incomeRepository.findByUserId(user.getId());
    }

}