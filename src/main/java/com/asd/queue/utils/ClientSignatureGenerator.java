package com.asd.queue.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ClientSignatureGenerator {

    public static void main(String[] args) {
        String jobNum = "A12345";
        String dynamicValue = "dv_AKah7mX";

        // 获取当前时间
        Date now = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = formatter.format(now);

        // 构造明文字符串
        String plainText = jobNum + timestamp + dynamicValue;

        // 生成签名
        String signature = generateMd5(new StringBuilder(plainText).reverse().toString());

        System.out.println("Plain Text: " + plainText);
        System.out.println("Signature: " + signature);
    }

    private static String generateMd5(String input) {
        MessageDigest md = null;
        try {
            md = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        byte[] messageDigest = md.digest(input.getBytes());
        StringBuilder hexString = new StringBuilder();
        for (byte b : messageDigest) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
}