package com.asd.queue.utils;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ServerSignatureValidator {

    private static final int TIME_ALLOWANCE_MINUTES = 3; // 允许的时间差，单位：分钟

    public static void main(String[] args) {
        String receivedSignature = "a8ad66aa03557d5128ee3cce1df6a272"; // 签名
        String receivedData = "莫耀琪20240909144500d"; //明文字符串

        // 解析和验证数据
        if (validateSignature(receivedData, receivedSignature)!=null) {
            System.out.println("请求有效");
        } else {
            System.out.println("请求无效");
        }
    }


    public static String validateSignature(String data, String signature) {
        String jobNum;
        try {
            // 使用正则表达式解析数据
            Pattern pattern = Pattern.compile("^(.*)(\\d{14})");
            Matcher matcher = pattern.matcher(data);
            if (!matcher.find()) {
                throw new RuntimeException("参数格式不正确");
            }

            jobNum = matcher.group(1);
            String timestampStr = matcher.group(2);
            String dynamicValue = "dv_AKah7mX";

            // 将时间戳转换为日期对象
            SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
            Date date = formatter.parse(timestampStr);

            // 验证时间戳的有效性
            Date now = new Date();
            long diff = now.getTime() - date.getTime();
            if (diff > (TIME_ALLOWANCE_MINUTES * 60 * 1000) || diff < (-TIME_ALLOWANCE_MINUTES * 60 * 1000)) {
                throw new RuntimeException(" 时间戳不在允许的范围内"); // 时间戳不在允许的范围内
            }

            // 生成签名并比较
            String calculatedSignature = generateMd5(new StringBuilder(jobNum + timestampStr + dynamicValue).reverse().toString());
            if(calculatedSignature.equals(signature)){
                return jobNum;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }

    private static String generateMd5(String input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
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