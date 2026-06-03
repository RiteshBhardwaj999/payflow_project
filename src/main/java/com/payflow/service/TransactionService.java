package com.payflow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.payflow.entity.Transaction;
import com.payflow.repository.TransactionRepository;

@Service
public class TransactionService {

    // At startup, Spring creates a TransactionRepository bean and injects it here because of @Autowired.
    @Autowired
    private TransactionRepository transactionRepository;

    public Transaction sendMoney(Transaction transaction) {
        return transactionRepository.save(transaction);
    }
}
