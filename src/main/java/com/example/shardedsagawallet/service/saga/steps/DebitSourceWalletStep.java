package com.example.shardedsagawallet.service.saga.steps;

import com.example.shardedsagawallet.entity.Wallet;
import com.example.shardedsagawallet.repository.WalletRespository;
import com.example.shardedsagawallet.service.saga.SagaContext;
import com.example.shardedsagawallet.service.saga.SagaStepInterface;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@lombok.extern.slf4j.Slf4j
@Service

@RequiredArgsConstructor
public class DebitSourceWalletStep implements SagaStepInterface {

    private final WalletRespository walletRespository;
    private final PersistSagaContext persistSagaContext;



    @Transactional
    @Override

    public boolean execute(SagaContext context) {


        log.info("DebitSourceWalletStep execute called. Context keys: {}");

        Long fromWalletId=context.getLong("fromWalletId");
        BigDecimal amount=context.getBigDecimal("amount");

        log.info("Debiting destination Wallet{} with amount{}",fromWalletId,amount);

        Wallet wallet= walletRespository.findByUserIdWithLock(fromWalletId).
                orElseThrow(()->new RuntimeException("Wallet not found"));

        walletRespository.updateBalanceByUserId(fromWalletId, wallet.getBalance().subtract(amount));
        // Hibernate will handle sharding key properly
        log.info("wallet saved with a balance{}", wallet.getBalance());
        context.put("toWalletBalanceAfterDebit", wallet.getBalance());


        log.info("Wallet fetched with  balance{}",wallet.getBalance());

        context.put("originalWalletBalance",wallet.getBalance());


        log.info("wallet saved with a balance{}" ,wallet.getBalance());
        context.put("toWalletBalanceAfterDebit",wallet.getBalance());
        System.out.print("checking  before debit context");

       persistSagaContext.persistSagaContext(context);
        System.out.print("checking  before debit context");

        log.info("Debit source wallet step successfully executed");
        return  true;
    }

    @Override
   @Transactional

    public boolean compensate(SagaContext context) {
        System.out.println("Debit compensate called");
        Long fromWalletId=context.getLong("fromWalletId");
        BigDecimal amount=context.getBigDecimal("amount");

        log.info("Compensating destination Wallet{} with amount{}",fromWalletId,amount);

        Wallet wallet= walletRespository.findByUserIdWithLock(fromWalletId).
                orElseThrow(()->new RuntimeException("Wallet not found"));



        log.info("Wallet fetched with  balance{}",wallet.getBalance());

        context.put("originalWalletBalance",wallet.getBalance());

        walletRespository.updateBalanceByUserId(fromWalletId,wallet.getBalance().add(amount));

        log.info("wallet saved with a balance{}" ,wallet.getBalance());
        context.put("toWalletBalanceAfterCompensating",wallet.getBalance());
        persistSagaContext.persistSagaContext(context);

        log.info("Debit source wallet step successfully compensated");
        return  true;
    }

    @Override
    public String getStepName() {
        return SagaStepFactory.SagaStepType.DEBIT_SOURCE_WALLET_STEP.toString();
    }
}
