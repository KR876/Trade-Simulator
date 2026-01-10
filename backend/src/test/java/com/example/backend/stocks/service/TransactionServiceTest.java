package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.TransactionHistoryResponse;
import com.example.backend.stocks.model.Transaction;
import com.example.backend.stocks.model.TransactionType;
import com.example.backend.stocks.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void getTransactionHistory() {
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(5000))
                .build();

        Transaction tx1 = new Transaction(user, "yf:AAPL", TransactionType.BUY, 10,
                BigDecimal.valueOf(150), BigDecimal.valueOf(1500));
        tx1.setId(1L);
        tx1.setTransactionDate(LocalDateTime.of(2024, 1, 10, 10, 0));

        Transaction tx2 = new Transaction(user, "yf:AAPL", TransactionType.SELL, 10,
                BigDecimal.valueOf(200), BigDecimal.valueOf(2000));
        tx2.setId(2L);
        tx2.setTransactionDate(LocalDateTime.of(2024, 1, 11, 10, 0));

        // given
        given(transactionRepository.findByUserOrderByTransactionDateDesc(user))
                .willReturn(List.of(tx2, tx1));

        // when
        var history = transactionService.getTransactionHistory(user);

        // then
        assertNotNull(history);
        assertEquals(2, history.size());

        var expectedFirst = new TransactionHistoryResponse(2L, "AAPL", TransactionType.SELL, 10,
                BigDecimal.valueOf(200), BigDecimal.valueOf(2000),
                LocalDateTime.of(2024, 1, 11, 10, 0));
        var expectedSecond = new TransactionHistoryResponse(1L, "AAPL", TransactionType.BUY, 10,
                BigDecimal.valueOf(150), BigDecimal.valueOf(1500),
                LocalDateTime.of(2024, 1, 10, 10, 0));
        assertEquals(expectedFirst, history.get(0));
        assertEquals(expectedSecond, history.get(1));
    }
}