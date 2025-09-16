package com.wiiii.pt.plugins.utils;

import java.util.UUID;

public class UuidUtil {

    /**
     * 生成标准UUID (带横杠)
     * 示例: 550e8400-e29b-41d4-a716-446655440000
     */
    public static String generateStandardUuid() {
        return UUID.randomUUID().toString();
    }

    /**
     * 生成无横杠的UUID
     * 示例: 550e8400e29b41d4a716446655440000
     */
    public static String generateUuidWithoutHyphen() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成指定前缀的UUID
     * 示例: prefix-550e8400e29b41d4a716446655440000
     */
    public static String generateUuidWithPrefix(String prefix) {
        return prefix + "-" + generateUuidWithoutHyphen();
    }

    /**
     * 验证字符串是否为合法UUID格式
     */
    public static boolean isValidUuid(String uuidStr) {
        try {
            UUID.fromString(uuidStr);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 从带前缀的UUID中提取真实UUID部分
     * 例如输入"prefix-550e8400e29b41d4a716446655440000" 返回 "550e8400e29b41d4a716446655440000"
     */
    public static String extractRealUuid(String prefixedUuid, String prefix) {
        if (prefixedUuid == null || !prefixedUuid.startsWith(prefix + "-")) {
            return prefixedUuid;
        }
        return prefixedUuid.substring(prefix.length() + 1);
    }
}
