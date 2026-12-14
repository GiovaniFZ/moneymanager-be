package com.givfnz.moneymanager.model.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity(name = "tb_income")
public class IncomeModel {

    public enum PeriodType {
        FIXED,
        VARIABLE
    }

    public enum IncomeType {
        PAYMENT,
        RECEIPT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column
    private UUID userId;

    @NotBlank
    private String description;

    @Positive
    private int amount;

    private UUID categoryId;

    @NotNull
    private IncomeType incomeType;

    @NotNull
    private PeriodType periodType;

    @CreationTimestamp
    private LocalDateTime date;
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
