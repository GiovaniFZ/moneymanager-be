package com.givfnz.moneymanager.model.repositories;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.givfnz.moneymanager.model.entities.IncomeModel;

public interface IncomeRepository extends JpaRepository<IncomeModel, UUID> {
    List<IncomeModel> findByUserId(UUID userId);
}