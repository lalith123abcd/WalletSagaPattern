package com.example.shardedsagawallet.controller;

import com.example.shardedsagawallet.dto.TransactionResponseDTO;
import com.example.shardedsagawallet.dto.TransferRequestDTO;
import com.example.shardedsagawallet.dto.TransferResponseDTO;
import com.example.shardedsagawallet.service.TransactionService;
import com.example.shardedsagawallet.service.TransferSagaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/transactions")

public class TransactionController {

    private final TransactionService transactionService;
    private final TransferSagaService transferSagaService;

    @PostMapping
    public ResponseEntity<TransferResponseDTO> createTransaction(@RequestBody TransferRequestDTO transferRequestDTO){

        System.out.println("Amount is");
        System.out.println(transferRequestDTO.getAmount());
        try{
            Long sagaInstanceId=transferSagaService.initiateTransfer(
                    transferRequestDTO.getFromWalletId(),
                    transferRequestDTO.getToWalletId(),
                    transferRequestDTO.getAmount(),
                    transferRequestDTO.getDescription()
            );

            return ResponseEntity.ok(
                    TransferResponseDTO.builder()
                            .sagaInstanceId(sagaInstanceId).build()
        );
        } catch (Exception e) {
           log.info("Error creating transaction");
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);

        }
    }
    @GetMapping("/history/{userId}")
    public List<TransactionResponseDTO> getAllTransactionsByUserId(@PathVariable Long userId){

        return transactionService.getAllTransactionsByUserId(userId);

    }
}

