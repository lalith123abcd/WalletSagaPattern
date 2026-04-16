package com.example.shardedsagawallet.controller;


import com.example.shardedsagawallet.dto.CreateWalletRequestDTO;
import com.example.shardedsagawallet.dto.CreditWalletRequestDTO;
import com.example.shardedsagawallet.dto.DebitWalletRequestDTO;
import com.example.shardedsagawallet.entity.Wallet;
import com.example.shardedsagawallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/wallets")
public class WalletController {

    private final WalletService walletService;

    @PostMapping
    public ResponseEntity<Wallet> createWallet(@RequestBody CreateWalletRequestDTO request){

        try{
            Wallet newWallet=walletService.createWallet(request.getUserId());
            return ResponseEntity.status(HttpStatus.CREATED).body(newWallet);

        } catch (Exception e) {
            log.error("Error creating wallet for user id{}",request.getUserId());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Wallet> getWalletById(@PathVariable Long id){
        Wallet wallet=walletService.getWalletsById(id);
        return ResponseEntity.ok(wallet);

    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<BigDecimal> getWalletBalance(@PathVariable Long id){
        BigDecimal balance=walletService.getWalletBalance(id);
        return ResponseEntity.ok(balance);
    }


    @PostMapping("/{userId}/debit")
    public ResponseEntity<Wallet> debitWallet(@PathVariable Long userId, @RequestBody DebitWalletRequestDTO request) {
       walletService.debit(userId,request.getAmount());
       Wallet wallet=walletService.getWalletByUserId(userId);
       return ResponseEntity.ok(wallet);

    }

    @PostMapping("/{userId}/credit")
    public ResponseEntity<Wallet> creditWallet(@PathVariable Long userId, @RequestBody CreditWalletRequestDTO request) {
        walletService.credit(userId,request.getAmount());
        Wallet wallet=walletService.getWalletByUserId(userId);
        return ResponseEntity.ok(wallet);

    }


}
