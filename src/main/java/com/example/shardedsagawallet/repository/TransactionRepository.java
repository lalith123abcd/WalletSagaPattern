package com.example.shardedsagawallet.repository;

import com.example.shardedsagawallet.entity.Transaction;
import com.example.shardedsagawallet.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction,Long> {

    List<Transaction> findByFromWalletId(Long fromWalletId);

    List<Transaction> findByToWalletId(Long toWalletId);

    @Query("select t from Transaction t where t.fromWalletId=:userId OR t.toWalletId=:userId")
   List<Transaction> findByUserId(Long userId);

    @Query("select t from Transaction t where t.fromWalletId=:walletId OR t.toWalletId=:walletId")
    List<Transaction> findByWalletId(@Param("walletId") Long walletId);

    List<Transaction> findByStatus(TransactionStatus status);

    List<Transaction> findBySagaInstanceId(Long sagaInstanceId);

}
