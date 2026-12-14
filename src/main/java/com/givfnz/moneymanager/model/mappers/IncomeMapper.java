package com.givfnz.moneymanager.model.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import com.givfnz.moneymanager.model.entities.IncomeModel;

@Mapper(componentModel = "spring")
public interface IncomeMapper {
    IncomeModel toEntity(IncomeModel income);
    IncomeModel updateEntity(IncomeModel source, @MappingTarget IncomeModel target);
}
