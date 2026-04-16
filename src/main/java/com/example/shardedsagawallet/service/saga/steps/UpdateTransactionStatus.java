package com.example.shardedsagawallet.service.saga.steps;

import com.example.shardedsagawallet.entity.Transaction;
import com.example.shardedsagawallet.entity.TransactionStatus;
import com.example.shardedsagawallet.repository.TransactionRepository;
import com.example.shardedsagawallet.service.saga.SagaContext;
import com.example.shardedsagawallet.service.saga.SagaStepInterface;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateTransactionStatus implements SagaStepInterface {

    private final TransactionRepository transactionRepository;

    @Override
    public boolean execute(SagaContext context) {
        Long transactionId=context.getLong("transactionId");

        log.info("Updating transaction status for transaction{}",transactionId);

        Transaction transaction =transactionRepository.findById(transactionId).orElseThrow(
                ()->new RuntimeException("transaction not found"));
        context.put("OriginalTransactionStatus",transaction.getStatus());

        transaction.setStatus(TransactionStatus.SUCCESS);

        transactionRepository.save(transaction);

        log.info("transaction status updated for transaction Id{}",transactionId);
        context.put("TransactionStatusAfterUpdate",transaction.getStatus());

        log.info("Update transaction step succesfully");
        return  true;



    }

    @Override
    public boolean compensate(SagaContext context) {
        Long transactionId=context.getLong("transactionId");

        TransactionStatus status=TransactionStatus.valueOf(context.getString("originalTransactionStatus"));

        log.info("Compensating transaction status for transaction{}",transactionId);

        Transaction transaction =transactionRepository.findById(transactionId).orElseThrow(
                ()->new RuntimeException("transaction not found"));
        context.put("OriginalTransactionStatus",transaction.getStatus());


        transaction.setStatus(status);

        transactionRepository.save(transaction);

        log.info("transaction status compensated for transaction Id{}",transactionId);

        log.info("Compensate transaction step succesfully");
        return  true;
    }

    @Override
    public String getStepName() {
        return SagaStepFactory.SagaStepType.UPDATE_TRANSACTION_STATUS_STEP.toString();
    }
}
