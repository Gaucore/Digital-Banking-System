package com.gautam.bank.util.qrgenerate;

import java.util.UUID;

public class QrTokenGenerator {
    private QrTokenGenerator() {
    }

    public static String generate() {

        return "QR_" +
                UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 20)
                        .toUpperCase();

    }
}
