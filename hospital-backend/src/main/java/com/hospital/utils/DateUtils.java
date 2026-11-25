package com.hospital.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期时间工具类
 * <p>
 * 提供日期与字符串之间的格式化和解析方法。
 * 统一使用 "yyyy-MM-dd HH:mm:ss" 格式，与系统全局日期格式保持一致。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
public class DateUtils {

    /** 默认日期时间格式 */
    private static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * 将 Date 对象格式化为字符串
     * <p>
     * 使用默认格式 "yyyy-MM-dd HH:mm:ss" 将日期对象转换为字符串。
     * </p>
     *
     * @param date 需要格式化的日期对象
     * @return 格式化后的日期字符串，如 "2024-01-15 14:30:00"
     */
    public static String format(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DEFAULT_PATTERN);
        return sdf.format(date);
    }

    /**
     * 将字符串解析为 Date 对象
     * <p>
     * 使用默认格式 "yyyy-MM-dd HH:mm:ss" 将日期字符串解析为日期对象。
     * 如果解析失败，返回 null。
     * </p>
     *
     * @param dateStr 日期字符串，如 "2024-01-15 14:30:00"
     * @return 解析后的 Date 对象；如果解析失败或输入为空，返回 null
     */
    public static Date parse(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DEFAULT_PATTERN);
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 获取当前时间的格式化字符串
     * <p>
     * 返回当前系统时间，格式为 "yyyy-MM-dd HH:mm:ss"。
     * </p>
     *
     * @return 当前时间字符串，如 "2024-01-15 14:30:00"
     */
    public static String now() {
        return format(new Date());
    }

    /**
     * 私有构造器，防止实例化工具类
     */
    private DateUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }
}
