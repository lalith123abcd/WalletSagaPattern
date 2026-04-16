package com.example.shardedsagawallet.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.math.BigDecimal;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "wallet")
@Builder
@DynamicUpdate
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;

    @Column(name="user_id",nullable = false,updatable = false)
    private Long userId;

    @Column(name ="is_active",nullable = false)
    private Boolean isActive;

    @Column(name="balance",nullable = false)
    private BigDecimal balance=BigDecimal.ZERO;

    public boolean hasSufficientBalance(BigDecimal amount){
        return balance.compareTo(amount)>=0;
    }

    public void debit(BigDecimal amount){
        if(!hasSufficientBalance(amount)){
            throw  new IllegalArgumentException("Insufficient Balance");
        }
        balance=balance.subtract(amount);
    }
    public void credit(BigDecimal amount){
        balance=balance.add(amount);
    }

}
