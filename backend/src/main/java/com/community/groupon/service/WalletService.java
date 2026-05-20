package com.community.groupon.service;

import com.community.groupon.entity.Wallet;
import com.community.groupon.mapper.WalletMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class WalletService {

    @Autowired
    private WalletMapper walletMapper;

    public Wallet getOrCreateWallet(Long userId) {
        Wallet wallet = walletMapper.findByUserId(userId);
        if (wallet == null) {
            wallet = new Wallet();
            wallet.setUserId(userId);
            wallet.setBalance(new BigDecimal("0"));
            wallet.setPoints(0);
            walletMapper.insert(wallet);
            wallet = walletMapper.findByUserId(userId);
        }
        return wallet;
    }

    public Wallet recharge(Long userId, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId);
        walletMapper.recharge(userId, amount);
        return walletMapper.findByUserId(userId);
    }

    public Wallet exchangePoints(Long userId, Integer points) {
        // 100积分 = 1元
        BigDecimal amount = new BigDecimal(points).divide(new BigDecimal("100"));

        int result = walletMapper.exchange(userId, amount, points);
        if (result == 0) {
            throw new RuntimeException("余额不足或积分计算错误");
        }

        return walletMapper.findByUserId(userId);
    }
}
