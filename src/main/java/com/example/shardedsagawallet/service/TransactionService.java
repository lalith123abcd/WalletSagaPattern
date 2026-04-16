package com.example.shardedsagawallet.service;

import com.example.shardedsagawallet.dto.TransactionResponseDTO;
import com.example.shardedsagawallet.entity.Transaction;
import com.example.shardedsagawallet.entity.TransactionStatus;
import com.example.shardedsagawallet.entity.TransactionType;
import com.example.shardedsagawallet.repository.TransactionRepository;
import groovy.util.logging.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.aop.target.LazyInitTargetSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@lombok.extern.slf4j.Slf4j
@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionService  {
    private final TransactionRepository transactionRepository;

    @Transactional
    public List<TransactionResponseDTO> getAllTransactionsByUserId(Long userId){
       List<Transaction>  transactions=transactionRepository.findByUserId(userId);

       return transactions.stream()
               .map(t->TransactionResponseDTO.builder()
                       .fromWalletId(t.getFromWalletId())
                       .toWalletId(t.getToWalletId())
                       .amount(t.getAmount())
                       .build())
               .toList();



    }


    @Transactional
    public Transaction createTransaction(Long fromWalletId, Long toWalletId, BigDecimal amount, String description) {
        log.info("Creating transaction from wallet {} to wallet {} with amount {} and description {}", fromWalletId, toWalletId, amount, description);

        Transaction transaction = Transaction.builder()
                .fromWalletId(fromWalletId)
                .toWalletId(toWalletId)
                .amount(amount)
                .description(description)
                .status(TransactionStatus.PENDING)
                .type(TransactionType.TRANSFER)

                .build();
        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction created with id {}", savedTransaction.getId());
        return savedTransaction;
    }




    public Transaction getTransactionById(Long id){
        return transactionRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Transaction Not Found"));

    }

    public List<Transaction> getTransactionsByWalletId(Long walletId){
        return transactionRepository.findByWalletId(walletId);
    }

    public List<Transaction> getTransactionByFromWalletId(Long fromWalletId) {
        return transactionRepository.findByFromWalletId(fromWalletId);
    }

    public List<Transaction> getTransactionByToWalletId(Long toWalletId) {
        return transactionRepository.findByToWalletId(toWalletId);
    }

    public List<Transaction> getTransactionBySagaInstanceId(Long sagaInstanceId) {
        return transactionRepository.findBySagaInstanceId(sagaInstanceId);
    }

    public List<Transaction> getTransactionByStatus(TransactionStatus status) {
        return transactionRepository.findByStatus(status);
    }

    public void updateTransactionWithSagaInstanceId(Long transactionId,Long sagaInstanceId){
        Transaction transaction=getTransactionById(transactionId);
        transaction.setSagaInstanceId(sagaInstanceId);
        transactionRepository.save(transaction);
    }




}
