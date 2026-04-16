package com.example.shardedsagawallet.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name="transaction")
@Entity
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="from_wallet_id",nullable = false)
    private Long fromWalletId;

    @Column(name="to_wallet_id",nullable = false)
    private Long toWalletId;

    @Column(name="amount",nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name="status")
    private TransactionStatus status=TransactionStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name="transaction_type")
    private TransactionType type=TransactionType.TRANSFER;
    @Column(name="description")
    private String description;


    @Column(name="saga_instance_id")
    private Long sagaInstanceId;

}
