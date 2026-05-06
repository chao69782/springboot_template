package com.chao.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @Author 超chao
 * @Description
 * @Date 2026/2/26 周四 9:31
 * @Version 1.0
 */
public class AmountUtil {
    private static final int AMOUNT_FORMAT_LENGTH = 2;

    /**
     * double 金额相减，保留 2 位小数
     *
     * @param amount1 金额 1
     * @param amount2 金额 2
     * @return 相减结果，保留两位小数
     * @throws IllegalArgumentException 当金额为 NaN 或无穷大时抛出
     */
    public static BigDecimal sub(double amount1, double amount2) {
        validateAmount(amount1, "amount1");
        validateAmount(amount2, "amount2");

        BigDecimal bigDecimal1 = new BigDecimal(String.valueOf(amount1));
        BigDecimal bigDecimal2 = new BigDecimal(String.valueOf(amount2));
        return bigDecimal1.subtract(bigDecimal2).setScale(AMOUNT_FORMAT_LENGTH, RoundingMode.HALF_UP);
    }

    /**
     * double 金额相除，保留 2 位小数
     *
     * @param amount1 金额 1（被除数）
     * @param amount2 金额 2（除数）
     * @return 相除结果，保留两位小数
     * @throws IllegalArgumentException 当金额为 NaN、无穷大或除数为 0 时抛出
     */
    public static BigDecimal div(double amount1, double amount2) {
        validateAmount(amount1, "amount1");
        validateAmount(amount2, "amount2");

        if (amount2 == 0) {
            throw new IllegalArgumentException("除数不能为 0");
        }

        BigDecimal bigDecimal1 = new BigDecimal(String.valueOf(amount1));
        BigDecimal bigDecimal2 = new BigDecimal(String.valueOf(amount2));
        return bigDecimal1.divide(bigDecimal2, AMOUNT_FORMAT_LENGTH, RoundingMode.HALF_UP);
    }

    /**
     * 验证金额参数的合法性
     *
     * @param amount 待验证的金额
     * @param paramName 参数名称
     * @throws IllegalArgumentException 当金额为 NaN 或无穷大时抛出
     */
    private static void validateAmount(double amount, String paramName) {
        if (Double.isNaN(amount)) {
            throw new IllegalArgumentException(paramName + " 不能为 NaN");
        }
        if (Double.isInfinite(amount)) {
            throw new IllegalArgumentException(paramName + " 不能为无穷大");
        }
    }

}
