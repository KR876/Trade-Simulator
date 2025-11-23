package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.TradeRequest;
import com.example.backend.stocks.dto.TradeResponse;
import com.example.backend.stocks.mapper.TradeMapper;
import com.example.backend.stocks.model.Portfolio;
import com.example.backend.stocks.model.Transaction;
import com.example.backend.stocks.model.TransactionType;
import com.example.backend.stocks.repository.PortfolioRepository;
import com.example.backend.stocks.repository.TransactionRepository;
import lombok.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TradeService {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final TransactionRepository transactionRepository;
    private final FinanceDataSource financeDataSource;
    private final TradeMapper tradeMapper;

    @Transactional
    public TradeResponse buyStock(User user, TradeRequest request) {
        // re-fetch user with pessimistic lock to prevent concurrent transactions
        User lockedUser = userRepository.findByIdAndLock(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate inputs
        if (request.getQuantity() <= 0) {
            return new TradeResponse(false, "Quantity must be positive", null, null, null, null, null);
        }

        // Get stock info
        StockInfoSimple stock = financeDataSource.getStockInfo(request.getSymbol());
        if (stock == null || stock.getMarketPrice() == null) {
            return new TradeResponse(false, "Stock not found or price unavailable", null, null, null, null, null);
        }

        BigDecimal currentPrice = BigDecimal.valueOf(stock.getMarketPrice());
        BigDecimal totalCost = currentPrice.multiply(new BigDecimal(request.getQuantity()));

        // Check balance using locked user
        if (lockedUser.getBalance().compareTo(totalCost) < 0) {
            return new TradeResponse(false, "Insufficient funds", null, null, null, null, lockedUser.getBalance());
        }

        // Deduct balance from locked user
        lockedUser.setBalance(lockedUser.getBalance().subtract(totalCost));
        userRepository.save(lockedUser);

        // Update portfolio
        Optional<Portfolio> existingPortfolio = portfolioRepository.findByUserAndStockSymbol(lockedUser, request.getSymbol());

        if (existingPortfolio.isPresent()) {
            Portfolio portfolio = existingPortfolio.get();
            BigDecimal totalValue = portfolio.getAveragePurchasePrice()
                    .multiply(new BigDecimal(portfolio.getQuantity()))
                    .add(totalCost);
            int newQuantity = portfolio.getQuantity() + request.getQuantity();
            portfolio.setQuantity(newQuantity);
            portfolio.setAveragePurchasePrice(totalValue.divide(new BigDecimal(newQuantity), 2, RoundingMode.HALF_UP));
            portfolio.setLastUpdated(LocalDateTime.now());
            portfolioRepository.save(portfolio);
        } else {
            Portfolio portfolio = new Portfolio(lockedUser, request.getSymbol(), request.getQuantity(), currentPrice);
            portfolioRepository.save(portfolio);
        }

        // Save transaction
        Transaction transaction = new Transaction(
                lockedUser, request.getSymbol(), TransactionType.BUY,
                request.getQuantity(), currentPrice, totalCost
        );
        transactionRepository.save(transaction);

        // Use MapStruct mapper
        return tradeMapper.toTradeResponse(transaction, lockedUser.getBalance());
    }

    @Transactional
    public TradeResponse sellStock(User user, TradeRequest request) {
        // re-fetch user with pessimistic lock to prevent concurrent transactions
        User lockedUser = userRepository.findByIdAndLock(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate inputs
        if (request.getQuantity() <= 0) {
            return new TradeResponse(false, "Quantity must be positive", null, null, null, null, null);
        }

        // Check ownership
        Optional<Portfolio> portfolioOpt = portfolioRepository.findByUserAndStockSymbol(lockedUser, request.getSymbol());
        if (portfolioOpt.isEmpty()) {
            return new TradeResponse(false, "You don't own this stock", null, null, null, null, lockedUser.getBalance());
        }

        Portfolio portfolio = portfolioOpt.get();

        // Check quantity
        if (portfolio.getQuantity() < request.getQuantity()) {
            return new TradeResponse(false, "Insufficient stock quantity. You own " + portfolio.getQuantity() + " shares",
                    null, null, null, null, lockedUser.getBalance());
        }

        // Get current price
        StockInfoSimple stock = financeDataSource.getStockInfo(request.getSymbol());
        if (stock == null || stock.getMarketPrice() == null) {
            return new TradeResponse(false, "Stock not found or price unavailable", null, null, null, null, null);
        }

        BigDecimal currentPrice = BigDecimal.valueOf(stock.getMarketPrice());
        BigDecimal totalValue = currentPrice.multiply(new BigDecimal(request.getQuantity()));

        // Add balance to locked user
        lockedUser.setBalance(lockedUser.getBalance().add(totalValue));
        userRepository.save(lockedUser);

        // Update portfolio
        if (portfolio.getQuantity().equals(request.getQuantity())) {
            portfolioRepository.delete(portfolio);
        } else {
            portfolio.setQuantity(portfolio.getQuantity() - request.getQuantity());
            portfolio.setLastUpdated(LocalDateTime.now());
            portfolioRepository.save(portfolio);
        }

        // Save transaction
        Transaction transaction = new Transaction(
                lockedUser, request.getSymbol(), TransactionType.SELL,
                request.getQuantity(), currentPrice, totalValue
        );
        transactionRepository.save(transaction);

        return tradeMapper.toTradeResponse(transaction, lockedUser.getBalance());
    }
}