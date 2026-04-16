package com.example.shardedsagawallet.service;

import com.example.shardedsagawallet.entity.Transaction;
import com.example.shardedsagawallet.service.saga.SagaContext;
import com.example.shardedsagawallet.service.saga.steps.SagaOrchestrator;
import com.example.shardedsagawallet.service.saga.steps.SagaStepFactory;
import groovy.util.logging.Slf4j;
import lombok.RequiredArgsConstructor;


import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


@lombok.extern.slf4j.Slf4j
@Service
@Slf4j
@RequiredArgsConstructor
public class TransferSagaService {


    private final TransactionService transactionService;
    private final SagaOrchestrator sagaOrchestrator;



    public Long initiateTransfer(
            Long fromWalletId,
             Long toWalletId,
            BigDecimal amount,
            String description
    ){
        log.info("Initiating transfer from wallet {} to wallet {} with amount {} and description {}", fromWalletId, toWalletId, amount, description);

        Transaction transaction =transactionService.createTransaction(fromWalletId,toWalletId,amount,description);

        SagaContext sagaContext=SagaContext.builder()
                .data(Map.ofEntries(
                         Map.entry("transactionId",transaction.getId()),
                        Map.entry("fromWalletId",fromWalletId),
                        Map.entry("toWalletId",toWalletId),
                        Map.entry("amount",amount),
                        Map.entry("description",description)

                )).build();

        Long sagaInstanceId=sagaOrchestrator.startSaga(sagaContext);
        log.info("Sagainstance started  with id{}",sagaInstanceId);

        transactionService.updateTransactionWithSagaInstanceId(transaction.getId(),sagaInstanceId);

        executeTransferSaga(sagaInstanceId);
        return sagaInstanceId;
    }

    public void executeTransferSaga(Long sagaInstanceId){

        log.info(" Executing Transfer saga with id{}",sagaInstanceId);
        try{
            for(SagaStepFactory.SagaStepType step:SagaStepFactory.TransferSagaSteps){
                boolean success=sagaOrchestrator.executeStep(sagaInstanceId,step.name());
                if(!success){
                    log.error("Failed to execute step");
                    sagaOrchestrator.failSaga(sagaInstanceId);
                    return;
                }
                sagaOrchestrator.completeSaga(sagaInstanceId);

            }

        } catch (Exception e) {
            log.error("Failed to executeTransferSaga with id{}",sagaInstanceId);
            sagaOrchestrator.failSaga(sagaInstanceId);

        }

    }
}
