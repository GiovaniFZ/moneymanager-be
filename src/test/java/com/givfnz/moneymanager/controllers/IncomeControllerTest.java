package com.givfnz.moneymanager.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.givfnz.moneymanager.model.entities.IncomeModel;
import com.givfnz.moneymanager.model.entities.UserModel;
import com.givfnz.moneymanager.model.entities.IncomeModel.IncomeType;
import com.givfnz.moneymanager.model.mappers.IncomeMapper;
import com.givfnz.moneymanager.model.repositories.IncomeRepository;
import com.givfnz.moneymanager.model.repositories.UserRepository;
import com.givfnz.moneymanager.services.TokenService;

@ExtendWith(MockitoExtension.class)
class IncomeControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private IncomeRepository incomeRepository;

    @Mock
    private IncomeMapper incomeMapper;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private UserController userController;

    @InjectMocks
    private IncomeController incomeController;

    @Captor
    private ArgumentCaptor<IncomeModel> incomeCaptor;

    @Test
    void shouldCreateIncomeIfUserExists() {
        var user = new UserModel();
        var income = new IncomeModel();

        var userId = new UUID(0, 10);
        user.setName("Giovani");
        user.setEmail("giovani@example.com");
        user.setPassword("plain-password");
        user.setId(userId);

        income.setDescription("fake-income-description");
        income.setAmount(1000);
        income.setIncomeType(IncomeType.RECEIPT);

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));

        when(tokenService.verifyTokenAndReturnId("jwt")).thenReturn(user.getId().toString());
        when(incomeMapper.toEntity(income)).thenReturn(income);

        var response = incomeController.registerIncome(income, "jwt");

        assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());

        verify(incomeRepository).save(incomeCaptor.capture());

        IncomeModel incomeCaptured = incomeCaptor.getValue();
        assertEquals(userId, incomeCaptured.getUserId());
        assertEquals(1000, incomeCaptured.getAmount());
        assertEquals("fake-income-description", incomeCaptured.getDescription());
    }

    @Test
    void shouldFindIncomesByUserId() {
        var user = new UserModel();
        var income = new IncomeModel();
        var userId = new UUID(0, 10);
        user.setId(userId);
        income.setUserId(userId);
        income.setCreatedAt(LocalDateTime.of(2026, 1, 1, 0, 0));
        income.setAmount(1000);
        income.setIncomeType(IncomeType.RECEIPT);

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));
        when(tokenService.verifyTokenAndReturnId("jwt")).thenReturn(user.getId().toString());
        when(incomeRepository.findByUserId(userId)).thenReturn(List.of(income));

        var response = incomeController.getUserIncomes(1, 2026, "jwt");

        assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
        assertEquals(1000, response.getBody().get("monthlyResult"));
    }

    @Test
    void shouldUpdateIncome() {
        var user = new UserModel();
        IncomeModel income = new IncomeModel();
        IncomeModel newIncome = new IncomeModel();
        var userId = new UUID(0, 10);

        newIncome.setAmount(2000);
        user.setId(userId);

        income.setCreatedAt(LocalDateTime.of(2026, 1, 1, 0, 0));
        income.setAmount(1000);
        income.setIncomeType(IncomeType.RECEIPT);
        income.setUserId(userId);

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));
        when(tokenService.verifyTokenAndReturnId("jwt")).thenReturn(user.getId().toString());
        when(incomeRepository.findById(income.getId())).thenReturn(Optional.of(income));
        when(incomeMapper.toEntity(income)).thenReturn(newIncome);

        var response = incomeController.updateIncomeById(income, "jwt", income.getId());

        assertEquals(HttpStatus.NO_CONTENT.value(), response.getStatusCode().value());
        // assertEquals(2000, income.getAmount()); FIX
    }

    @Test
    void shouldDeleteUserIncome() {
        var user = new UserModel();
        IncomeModel income = new IncomeModel();
        var userId = new UUID(0, 10);

        user.setId(userId);
        income.setCreatedAt(LocalDateTime.of(2026, 1, 1, 0, 0));
        income.setAmount(1000);
        income.setIncomeType(IncomeType.RECEIPT);
        income.setUserId(userId);

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));

        when(tokenService.verifyTokenAndReturnId("jwt")).thenReturn(user.getId().toString());
        when(incomeRepository.findById(income.getId())).thenReturn(Optional.of(income));

        var response = incomeController.deleteUserIncomeById("jwt", income.getId());

        assertEquals(HttpStatus.NO_CONTENT.value(), response.getStatusCode().value());
    }

}
