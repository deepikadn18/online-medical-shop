package com.medshop.dto;

public record CheckoutResponse(
        boolean ok,
        double total,
        double discount,
        double finalAmount,
        String msg
) {}