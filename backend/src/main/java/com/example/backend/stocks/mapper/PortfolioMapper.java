package com.example.backend.stocks.mapper;

import com.example.backend.stocks.dto.Holding;
import com.example.backend.stocks.model.Portfolio;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PortfolioMapper {

    Holding toDto(Portfolio portfolio);
}
