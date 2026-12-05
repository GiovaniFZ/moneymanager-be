package com.givfnz.moneymanager.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.givfnz.moneymanager.model.entities.IncomeModel;
import com.givfnz.moneymanager.model.entities.UserModel;
import com.givfnz.moneymanager.model.entities.IncomeModel.IncomeType;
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
    private TokenService tokenService;

    @InjectMocks
    private UserController userController;

    @InjectMocks
    private IncomeController incomeController;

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

        var response = incomeController.registerIncome(income, "jwt");
        income.setUserId(userId);

        assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());
        verify(incomeRepository).save(income);
    }
}
