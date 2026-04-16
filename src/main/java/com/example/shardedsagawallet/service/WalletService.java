package com.example.shardedsagawallet.service;

import com.example.shardedsagawallet.entity.Wallet;
import com.example.shardedsagawallet.repository.WalletRespository;
import groovy.util.logging.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@lombok.extern.slf4j.Slf4j
@Service
@RequiredArgsConstructor
@Slf4j
public class WalletService {

    private final WalletRespository walletRespository;

    public Wallet createWallet(Long userId){

        log.info("Creating wallet for userId{}",userId);
        Wallet wallet=Wallet.builder()
                .userId(userId)
                .isActive(true)
                .balance(BigDecimal.ZERO)
                .build();
        wallet=walletRespository.save(wallet);
        log.info("Created wallet for userId{}",userId);
        return  wallet;
    }


    public Wallet getWalletsById(Long id){
        return  walletRespository.findById(id)
                .orElseThrow(()->new RuntimeException("Wallet not found"));
    }


    @Transactional

    public List<Wallet> getWalletsByUserId(Long userId){
        return  walletRespository.findByUserId(userId);
    }

    @Transactional
    public void debit(Long userId,BigDecimal amount){
        log.info("Debiting amount{} from wallet Id{}",amount);
        Wallet wallet=this.getWalletByUserId(userId);
        walletRespository.updateBalanceByUserId(userId,wallet.getBalance().subtract(amount));
        walletRespository.save(wallet);
        log.info("Debited amount{} from wallet ID{}",amount,wallet.getId());
    }


    @Transactional
    public void credit(Long userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        Wallet wallet = getWalletByUserId(userId);
        BigDecimal currentBalance = wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO;
        BigDecimal newBalance = currentBalance.add(amount);
        wallet.setBalance(newBalance);
        walletRespository.save(wallet);

        log.info("Credit successful for wallet {} with new balance {}", wallet.getId(), wallet.getBalance());
    }




    public BigDecimal getWalletBalance(Long userId){
        log.info("Fetching balance off wallet with id{}",userId);
        return getWalletByUserId(userId).getBalance();
    }


    @Transactional
    public Wallet getWalletByUserId(Long userId){

        log.info("Fetching wallet with userId",userId);
        return walletRespository.findByUserId(userId)
                .stream().findFirst().orElseThrow(()->new RuntimeException("Wallet not found"));
    }


}
