package com.example.shardedsagawallet.service.saga.steps;

import com.example.shardedsagawallet.entity.Wallet;
import com.example.shardedsagawallet.repository.WalletRespository;
import com.example.shardedsagawallet.service.saga.SagaContext;
import com.example.shardedsagawallet.service.saga.SagaStepInterface;
import groovy.util.logging.Slf4j;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@lombok.extern.slf4j.Slf4j
@Service
@RequiredArgsConstructor

public class CreditDestinationWalletStep implements SagaStepInterface {
    private final WalletRespository walletRespository;
    private final PersistSagaContext persistSagaContext;

    public boolean walletFallback(SagaContext context, Throwable t) {
        // Log the error and return a default value
        System.out.println("FallBAck method called");
        return false;
    }

        @Override
        @Transactional
        @Retry(name = "walletRetry",fallbackMethod = "walletFallback")
        public boolean execute(SagaContext context) {
        Long toWalletId=context.getLong("toWalletId");
        BigDecimal amount=context.getBigDecimal("amount");


        System.out.println(amount);
        log.info("Crediting destination Wallet{} with amount{}",toWalletId,amount);

        Wallet wallet= walletRespository.findByUserIdWithLock(toWalletId).
                orElseThrow(()->new RuntimeException("Wallet not found"));
        System.out.print("towalletid fetched is");
        System.out.println(toWalletId);

        log.info("Wallet fetched with  balance{}",wallet.getBalance());

        context.put("originalWalletBalance",wallet.getBalance());
        BigDecimal newBalance = wallet.getBalance().add(amount);
        System.out.println("retried times");
        //  throw new RuntimeException(" TEst compensation error");
        walletRespository.updateBalanceByUserId(toWalletId,newBalance);
        wallet.setBalance(newBalance);
        System.out.println("towallet balance after is");
        System.out.println(wallet.getBalance());
        log.info("wallet saved with a balance{}" ,wallet.getBalance());
        context.put("toWalletBalanceAfterCredit",wallet.getBalance());
         persistSagaContext.persistSagaContext(context);



        log.info("credit destination wallet step successfully executed");
        return  true;


    }

    @Override
    public boolean compensate(SagaContext context) {
        Long toWalletId = context.getLong("toWalletId");
        BigDecimal amount = context.getBigDecimal("amount");

        log.info("Compensating credit for Wallet {} with amount {}", toWalletId, amount);

        Wallet wallet = walletRespository.findByUserIdWithLock(toWalletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        BigDecimal newBalance = wallet.getBalance().subtract(amount);
        walletRespository.updateBalanceByUserId(toWalletId, newBalance);
        context.put("toWalletBalanceAfterCompensating", newBalance);

        log.info("Wallet compensation completed. New balance {}", newBalance);
        return true;

    }

    @Override
    public String getStepName() {
        return "CREDIT_DESTINATION_WALLET_STEP";
    }
}
