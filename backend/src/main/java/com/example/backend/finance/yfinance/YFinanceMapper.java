package com.example.backend.finance.yfinance;

import com.example.backend.finance.dto.StockInfoExtended;
import com.example.backend.finance.dto.StockInfoSimple;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, imports = MapUtil.class)
public interface YFinanceMapper {
    @Mapping(target = "change", source = "regularMarketChange")
    @Mapping(target = "changePercent", source = "regularMarketPercentChange")
    @Mapping(target = "marketPrice", source = "regularMarketPrice")
    @Mapping(target = "ticker", source = "symbol")
    @Mapping(target = "identifier", expression = "java( MapUtil.symbolToIdent(result.getSymbol()) )")
    @Mapping(target = "name", source = "shortName")
    StockInfoSimple map(YFSearchData.Result result);

    @Mapping(target = "change", source = "regularMarketChange")
    @Mapping(target = "changePercent", source = "regularMarketChangePercent")
    @Mapping(target = "marketPrice", source = "regularMarketPrice")
    @Mapping(target = "ticker", source = "symbol")
    @Mapping(target = "identifier", expression = "java( MapUtil.symbolToIdent(quote.getSymbol()) )")
    @Mapping(target = "name", source = "shortName")
    StockInfoSimple map(YFPopularData.Quote quote);

    @Mapping(target = "change", source = "regularMarketChange")
    @Mapping(target = "changePercent", source = "regularMarketChangePercent")
    @Mapping(target = "marketPrice", source = "regularMarketPrice")
    @Mapping(target = "ticker", source = "symbol")
    @Mapping(target = "identifier", expression = "java( MapUtil.symbolToIdent(info.getSymbol()) )")
    @Mapping(target = "name", source = "shortName")
    StockInfoSimple map(YFTickerInfo.Info info);


    @InheritConfiguration(name = "map")
    @Mapping(target = "sector", source = "sector")
    @Mapping(target = "country", source = "country")
    StockInfoExtended mapExtended(YFTickerInfo.Info info);

    List<StockInfoSimple> mapSearch(List<YFSearchData.Result> result);

    List<StockInfoSimple> mapPopular(List<YFPopularData.Quote> quote);
}
