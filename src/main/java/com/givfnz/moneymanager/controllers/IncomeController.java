package com.givfnz.moneymanager.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.givfnz.moneymanager.model.entities.IncomeModel;
import com.givfnz.moneymanager.model.entities.UserModel;
import com.givfnz.moneymanager.model.mappers.IncomeMapper;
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
    private IncomeMapper incomeMapper;

    public IncomeController(UserRepository userRepository, IncomeRepository incomeRepository,
            TokenService tokenService, IncomeMapper incomeMapper) {
        this.userRepository = userRepository;
        this.incomeRepository = incomeRepository;
        this.tokenService = tokenService;
        this.incomeMapper = incomeMapper;
    }

    @PostMapping("/create")
    public ResponseEntity<IncomeModel> registerIncome(@Valid @RequestBody IncomeModel incomeModel,
            @RequestHeader("Authorization") String authHeader) {
        String id = this.tokenService.verifyTokenAndReturnId(authHeader);
        var user = verifyIfUserExists(UUID.fromString(id));
        createIncome(user, incomeModel);
        return ResponseEntity.status(HttpStatus.CREATED).build();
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

    @PutMapping("{incomeId}")
    public ResponseEntity<IncomeMapper> updateIncomeById(@Valid @RequestBody IncomeModel updatedData,
            @RequestHeader("Authorization") String authHeader,
            @PathVariable UUID incomeId) {
        String userId = this.tokenService.verifyTokenAndReturnId(authHeader);
        verifyIfUserExists(UUID.fromString(userId));
        IncomeModel source = verifyIfIncomeIsFromUser(incomeId, userId);
        updateIncome(source, updatedData);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("{incomeId}")
    public ResponseEntity<IncomeModel> deleteUserIncomeById(@RequestHeader("Authorization") String authHeader,
            @PathVariable UUID incomeId) {
        String userId = this.tokenService.verifyTokenAndReturnId(authHeader);
        verifyIfUserExists(UUID.fromString(userId));
        verifyIfIncomeIsFromUser(incomeId, userId);
        deleteIncome(incomeId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    private UserModel verifyIfUserExists(UUID id) {
        var user = this.userRepository.findById(id)
                .orElseThrow(() -> new Error("User does not exist"));
        return user;
    }

    private List<IncomeModel> getUserIncomes(UserModel user) {
        return this.incomeRepository.findByUserId(user.getId());
    }

    private void createIncome(UserModel user, IncomeModel incomeModel) {
        IncomeModel income = incomeMapper.toEntity(incomeModel);
        income.setUserId(user.getId());
        income.setCreatedAt(LocalDateTime.now());
        income.setUpdatedAt(LocalDateTime.now());
        this.incomeRepository.save(income);
    }

    private void updateIncome(IncomeModel existing, IncomeModel updatedData) {
        updatedData.setId(existing.getId());
        updatedData.setUserId(existing.getUserId());
        updatedData.setUpdatedAt(LocalDateTime.now());
        this.incomeMapper.updateEntity(updatedData, existing);
        this.incomeRepository.save(existing);
    }

    private void deleteIncome(UUID id) {
        this.incomeRepository.deleteById(id);
    }

    private IncomeModel verifyIfIncomeIsFromUser(UUID incomeId, String userId) {
        IncomeModel income = this.incomeRepository.findById(incomeId)
                .orElseThrow(() -> new Error("Income does not exist"));
        if (income.getUserId().toString().equals(userId)) {
            return income;
        }
        throw new Error("The user does not own this income.");
    }

}