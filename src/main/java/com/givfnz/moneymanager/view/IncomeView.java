package com.givfnz.moneymanager.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;

import com.givfnz.moneymanager.model.entities.IncomeModel;
import com.givfnz.moneymanager.model.entities.IncomeModel.IncomeType;

public class IncomeView {
        public ResponseEntity<Map<String, Object>> showUserIncomes(List<IncomeModel> incomes, int month,
                        int year) {
                LocalDateTime startDate = LocalDate.of(year, month, 1).atStartOfDay();
                LocalDateTime endDate = startDate.plusMonths(1);

                List<IncomeModel> filteredIncomes = incomes.stream()
                                .filter(income -> income.getCreatedAt().isEqual(startDate)
                                                || income.getCreatedAt().isAfter(startDate))
                                .filter(income -> income.getCreatedAt().isBefore(endDate))
                                .collect(Collectors.toList());

                int monthlyResult = 0;
                for (IncomeModel income : filteredIncomes) {
                        if (income.getIncomeType() == IncomeType.PAYMENT) {
                                monthlyResult -= income.getAmount();
                        } else if (income.getIncomeType() == IncomeType.RECEIPT) {
                                monthlyResult += income.getAmount();
                        }
                }

                return ResponseEntity.ok(Map.of("incomes", filteredIncomes, "monthlyResult", monthlyResult));
        }
}
