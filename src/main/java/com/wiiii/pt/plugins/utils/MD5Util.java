package com.wiiii.pt.plugins.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class MD5Util {

    public static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 计算MD5
            byte[] messageDigest = md.digest(input.getBytes());
            // 将字节数组转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0'); // 补零
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 使用HMAC-SHA256算法计算签名
     * @param data 要签名的数据（原始tokenJson字符串）
     * @param key 密钥（auth_key）
     * @return 十六进制格式的签名
     */
    public static String calculateHmacSHA256(String data, String key) {        // 初始化HMAC-SHA256算法
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);
            // 使用Java 17+的HexFormat转换（若使用低版本，可替换为Apache Commons Codec等工具）
            byte[] signatureBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            // 计算签名并转换为十六进制字符串
            return HexFormat.of().formatHex(signatureBytes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
