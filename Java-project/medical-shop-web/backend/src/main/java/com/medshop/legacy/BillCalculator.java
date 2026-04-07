package com.medshop.legacy;

public class BillCalculator {

    public static double calculateDiscount(double total, String coupon, String type) {

        if (coupon == null) return 0;
        coupon = coupon.trim();

        if (coupon.equalsIgnoreCase("NO") || coupon.isEmpty()) return 0;

        // Human coupons
        if (coupon.equalsIgnoreCase("MED10")) {
            if (type.equalsIgnoreCase("HUMAN")) return total * 0.10;
            System.out.println("NO MED10 coupon is only for Human Medicines.");
            return 0;
        }

        if (coupon.equalsIgnoreCase("MED20")) {
            if (type.equalsIgnoreCase("HUMAN")) return total * 0.20;
            System.out.println("NO MED20 coupon is only for Human Medicines.");
            return 0;
        }

        // Pet coupon
        if (coupon.equalsIgnoreCase("PET5")) {
            if (type.equalsIgnoreCase("PET")) return total * 0.05;
            System.out.println("NO PET5 coupon is only for Pet Medicines.");
            return 0;
        }

        System.out.println("NO Invalid coupon code.");
        return 0;
    }
}