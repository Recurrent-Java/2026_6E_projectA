package com.recurrent.projectA.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.recurrent.projectA.entity.PaymentMethodMaster;
import com.recurrent.projectA.repository.PaymentMethodMasterRepository;

@Service
public class PaymentService {

    private final PaymentMethodMasterRepository paymentMethodMasterRepository;

    // コンストラクタインジェクション
    public PaymentService(
            PaymentMethodMasterRepository paymentMethodMasterRepository) {

        this.paymentMethodMasterRepository = paymentMethodMasterRepository;
    }

    // 支払い方法一覧を取得
    public List<PaymentMethodMaster> findAll() {

        return paymentMethodMasterRepository.findAll(
                Sort.by("paymentMethodId"));
    }

    // 支払い方法IDから支払い方法を取得
    public PaymentMethodMaster findById(Integer paymentMethodId) {

        return paymentMethodMasterRepository
                .findById(paymentMethodId)
                .orElse(null);
    }
}