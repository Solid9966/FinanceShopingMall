package com.hanaro.common.util;

import java.security.SecureRandom;

public class AccountNumberGenerator {

    private static final SecureRandom random = new SecureRandom();

    private AccountNumberGenerator() {}

    /**
     * 계좌번호 생성 (###-####-####)
     */
    public static String generate() {

        int part1 = random.nextInt(1000);
        int part2 = random.nextInt(9000) + 1000;   // 1000~9999
        int part3 = random.nextInt(9000) + 1000;   // 1000~9999

        return String.format("%03d-%04d-%04d", part1, part2, part3);
    }

    public static String normalize(String accountNumber) {
        if (accountNumber == null) {
            return null;
        }

        String digits = accountNumber.replaceAll("[\\s-]", "");
        if (digits.length() != 11) {
            return accountNumber;
        }

        return digits.substring(0, 3) + "-"
                + digits.substring(3, 7) + "-"
                + digits.substring(7, 11);
    }

    /**
     * 유효성 검증용 (Validator에서 사용 가능)
     */
    public static boolean isValidFormat(String accountNumber) {
        return accountNumber != null &&
                normalize(accountNumber).matches("^\\d{3}-\\d{4}-\\d{4}$");
    }
}
