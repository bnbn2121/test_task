package com.example.bankcards.service;

import com.example.bankcards.entity.Transaction;

public interface TransactionService {
    Transaction saveTransaction(Transaction transaction);
    void updateTransactionStatus(int id, boolean isSuccess);
}
