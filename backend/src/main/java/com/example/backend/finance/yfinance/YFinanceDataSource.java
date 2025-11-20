package com.example.backend.finance.yfinance;

import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockHistory;
import com.example.backend.finance.dto.StockInfoExtended;
import com.example.backend.finance.dto.StockInfoSimple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Service
@ConditionalOnProperty(name = "finance.datasource", havingValue = "yfinance")
public class YFinanceDataSource implements FinanceDataSource {
    private static final UriComponents SEARCH_URI = UriComponentsBuilder
            .fromUriString("/stocks/search")
            .queryParam("q", "{query}")
            .build();

    private static final UriComponents HISTORY_URI = UriComponentsBuilder
            .fromUriString("/tickers/{symbol}/history")
            .build();

    private static final UriComponents INFO_URI = UriComponentsBuilder
            .fromUriString("/tickers/{symbol}/info")
            .build();

    private final RestClient restClient;

    @Autowired
    private YFinanceMapper mapper;

    public YFinanceDataSource(@Value("${yfinance.base}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    @Override
    public List<StockInfoSimple> searchStocks(String query) {
        URI uri1 = SEARCH_URI.expand(query).toUri();
        YFSearchData rawResults = restClient.get().uri(uri1).retrieve().body(YFSearchData.class);
        return mapper.mapSearch(rawResults.getData());
    }

    @Override
    public List<StockInfoSimple> getPopularStocks() {
        YFPopularData rawResults = restClient.get().uri("/stocks/popular").retrieve().body(YFPopularData.class);
        return mapper.mapPopular(rawResults.getQuotes());
    }

    @Override
    public StockInfoSimple getStockInfo(String identifier) {
        // parse identifier (yf:symbol) back to symbol
        String symbol = identifier.split(":", 2)[1];

        URI uri = INFO_URI.expand(symbol).toUri();
        YFTickerInfo rawResult = restClient.get().uri(uri).retrieve().body(YFTickerInfo.class);
        return mapper.map(rawResult.getInfo());
    }

    @Override
    public StockInfoExtended getStockInfoExtended(String identifier) {
        // parse identifier (yf:symbol) back to symbol
        String symbol = identifier.split(":", 2)[1];

        URI uri = INFO_URI.expand(symbol).toUri();
        YFTickerInfo rawResult = restClient.get().uri(uri).retrieve().body(YFTickerInfo.class);
        return mapper.mapExtended(rawResult.getInfo());
    }

    @Override
    public StockHistory getStockHistory(String identifier) {
        // parse identifier (yf:symbol) back to symbol
        String symbol = identifier.split(":", 2)[1];

        URI uri = HISTORY_URI.expand(symbol).toUri();
        YFHistoryData rawResults = restClient.get().uri(uri).retrieve().body(YFHistoryData.class);

        List<String> timestamps = new ArrayList<>(rawResults.data.size());
        List<Float> closePrices = new ArrayList<>(rawResults.data.size());

        for (YFHistoryData.Result point : rawResults.data) {
            timestamps.add(point.getDatetime());
            closePrices.add(point.getClose());
        }

        StockHistory history = new StockHistory();
        history.setTimestamps(timestamps);
        history.setClosePrices(closePrices);
        return history;
    }
}
