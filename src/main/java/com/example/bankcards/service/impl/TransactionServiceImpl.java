package com.example.bankcards.service.impl;

import com.example.bankcards.entity.Transaction;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.service.TransactionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.Data;
import org.springframework.stereotype.Service;

@Service
@Data
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;

    @Override
    public Transaction saveTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    @Override
    public void updateTransactionStatus(int id, boolean isSuccess) {
        Transaction transaction = transactionRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Transaction not found"));
        transaction.setIsSuccess(isSuccess);
        transactionRepository.save(transaction);
    }
}
