package com.wiiii.pt.plugins.utils;

import java.io.File;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author ClearRain
 * @version v1.0.0
 * @description: DateUtil
 * @date 2025/3/7 13:49
 */
public class DateUtil {


    // 默认日期格式
    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    private static final String DATE_FORMAT_NO_LINE = "yyyyMMdd";
    private static final String DEFAULT_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_TIME_FORMAT_NO_STR = "yyyyMMddHHmmss";

    // 获取当前日期
    public static LocalDate getCurrentDate() {
        return LocalDate.now();
    }

    // 获取当前日期时间
    public static LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now();
    }

    // 将字符串转换为 LocalDate
    public static LocalDate parseDate(String dateStr) {
        return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
    }

    // 将字符串转换为 LocalDateTime
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_FORMAT));
    }

    // 将 LocalDate 格式化为字符串
    public static String formatDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
    }

    public static String formatDateNoLine(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern(DATE_FORMAT_NO_LINE));
    }

    // 将 LocalDateTime 格式化为字符串
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_FORMAT));
    }

    // 计算两个日期之间的天数
    public static long daysBetween(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    // 计算两个 LocalDateTime 之间的小时数
    public static long hoursBetween(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.HOURS.between(start, end);
    }

    // 根据传入的LocalDateTime计算到今天的天数
    public static int getDaysToToday(LocalDateTime localDateTime) {
        LocalDateTime today = LocalDateTime.now();
        return (int) ChronoUnit.DAYS.between(localDateTime, today);
    }

    // 根据传入的LocalDateTime判断到现在是否满24小时
    public static boolean isFullDay(LocalDateTime localDateTime) {
        LocalDateTime today = LocalDateTime.now();
        return ChronoUnit.HOURS.between(localDateTime, today) >= 24;
    }

    /**
     * 获取当前时间字符串
     *
     * @return
     */
    public static String getNowDateTimeStr() {
        return formatDateTime(LocalDateTime.now());
    }

    /**
     * 获取当前日期
     *
     * @return
     */
    public static String getNowDateStr() {
        return formatDate(LocalDate.now());
    }

    /**
     * 获取当前日期
     *
     * @return
     */
    public static String getNowDateStrNoLine() {
        return formatDateNoLine(LocalDate.now());
    }

    // 获取当前的时间戳: 秒
    public static long getNowTimeStamp() {
        LocalDateTime localDateTime = LocalDateTime.now();
        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.systemDefault());
        return zonedDateTime.toInstant().toEpochMilli();
    }

    // 获取当前的时间戳: 秒
    public static long getNowTimeStampSecond() {
        return getNowTimeStamp() / 1000;
    }

    /**
     * 计算输入字符串的 MD5 值
     *
     * @param input 输入字符串
     * @return MD5 值（32位小写十六进制字符串）
     */
    public static String calculateMD5(String input) {
        try {
            // 创建 MD5 摘要
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 更新摘要
            md.update(input.getBytes());
            // 获取字节数组
            byte[] digest = md.digest();

            // 将字节数组转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : digest) {
                // 将字节转换为无符号整数，并格式化为两位十六进制数
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0'); // 补零
                }
                hexString.append(hex);
            }
            return hexString.toString(); // 返回 MD5 值
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }


    public static void main(String[] args) {

            // 指定目录路径
            String directoryPath = "E:\\Downloads\\ポケットモンスター.Pocket.Monsters.S25.1997.1080p.WEB-DL.x264.AAC.2.0-LongWeb";
            File directory = new File(directoryPath);

            if (!directory.exists() || !directory.isDirectory()) {
                System.out.println("指定的目录不存在或不是一个有效目录");
                return;
            }

            // 获取所有.mkv文件
            File[] mkvFiles = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".mkv") || name.toLowerCase().endsWith(".mp4"));

            if (mkvFiles == null || mkvFiles.length == 0) {
                System.out.println("目录中没有找到.mkv文件");
                return;
            }

            // 编译正则表达式匹配SxxExx模式
            Pattern pattern = Pattern.compile("S\\d{2}E\\d{2}");

            for (File mkvFile : mkvFiles) {
                String mkvName = mkvFile.getName();
                String mkvNameWithoutExt = mkvName.substring(0, mkvName.lastIndexOf('.'));

                // 提取SxxExx部分
                Matcher matcher = pattern.matcher(mkvNameWithoutExt);
                if (matcher.find()) {
                    String episodeCode = matcher.group();

                    // 查找对应的.nfo文件
                    File[] nfoFiles = directory.listFiles((dir, name) ->
                            name.toLowerCase().endsWith(".nfo") && name.contains(episodeCode));

                    if (nfoFiles != null && nfoFiles.length > 0) {
                        File nfoFile = nfoFiles[0]; // 假设每个剧集只有一个匹配的.nfo文件
                        String newNfoName = mkvNameWithoutExt + ".nfo";
                        File newNfoFile = new File(directory, newNfoName);

                        // 重命名.nfo文件
                        if (nfoFile.renameTo(newNfoFile)) {
                            System.out.println("成功重命名: " + nfoFile.getName() + " -> " + newNfoName);
                        } else {
                            System.out.println("重命名失败: " + nfoFile.getName());
                        }
                    } else {
                        System.out.println("未找到匹配的.nfo文件: " + mkvName);
                    }
                } else {
                    System.out.println("文件名中未找到剧集编码: " + mkvName);
                }
            }
    }
}
