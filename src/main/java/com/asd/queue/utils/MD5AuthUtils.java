package com.asd.queue.utils;

import cn.hutool.crypto.digest.DigestUtil;
import com.asd.queue.service.DelayQueueService;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanqi
 * @since 2023/12/18 9:43
 */
public class MD5AuthUtils {
    private static Config config = ConfigFactory.load();

    public static List<String> getMd5Hash() {
        String extension_value = config.getString("extension.value");
        List<String> md5Hashes = new ArrayList<>();

        LocalDate currentDate = LocalDate.now();
        LocalDate nextDay = currentDate.plusDays(1);
        LocalDate previousDay = currentDate.minusDays(1);

        md5Hashes.add(calculateMd5Hash(extension_value, currentDate));
        md5Hashes.add(calculateMd5Hash(extension_value, nextDay));
        md5Hashes.add(calculateMd5Hash(extension_value, previousDay));
        String token = DelayQueueService.configMap.get("token");
        if(token!=null){
            md5Hashes.add(token);
        }


        return md5Hashes;
    }

    private static String calculateMd5Hash(String inputString, LocalDate day) {
        String combinedString = inputString + day;
        String reversedString = reverseString(combinedString);
        return DigestUtil.md5Hex(reversedString);
    }

    private static String reverseString(String str) {
        return new StringBuilder(str).reverse().toString();
    }

    public static void main(String[] args) {
        System.out.println(getMd5Hash());
    }
}
