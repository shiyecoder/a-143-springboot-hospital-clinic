package com.hospital.utils;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * MD5 加密工具类
 * <p>
 * 基于 Apache Commons Codec 的 DigestUtils 实现 MD5 哈希加密。
 * 主要用于用户密码的加密存储，确保数据库中不存储明文密码。
 * </p>
 * <p>
 * 注意：MD5 是单向哈希算法，无法从哈希值反推出原始密码。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
public class Md5Utils {

    /**
     * 对字符串进行 MD5 加密
     * <p>
     * 使用 Apache Commons Codec 提供的 DigestUtils 工具类，
     * 将输入字符串转换为 32 位小写的 MD5 哈希值。
     * </p>
     *
     * @param text 需要加密的原始字符串（如用户密码）
     * @return 32 位小写的 MD5 哈希值
     */
    public static String md5(String text) {
        return DigestUtils.md5Hex(text);
    }

    /**
     * 验证 MD5 值是否匹配
     * <p>
     * 将输入文本进行 MD5 加密后与给定的哈希值进行比较，
     * 常用于用户登录时验证密码是否正确。
     * </p>
     *
     * @param text   原始字符串（如用户输入的密码）
     * @param md5Hex 已知的 MD5 哈希值（如数据库中存储的密码）
     * @return 如果匹配返回 true，否则返回 false
     */
    public static boolean verify(String text, String md5Hex) {
        return md5(text).equalsIgnoreCase(md5Hex);
    }

    /**
     * 私有构造器，防止实例化工具类
     */
    private Md5Utils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }
}
