package com.givfnz.moneymanager.model.mappers;

import org.mapstruct.Mapper;

import com.givfnz.moneymanager.model.entities.IncomeModel;

@Mapper(componentModel = "spring")
public interface IncomeMapper {
    IncomeModel toEntity(IncomeModel income);
}
