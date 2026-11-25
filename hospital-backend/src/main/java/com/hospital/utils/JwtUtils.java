package com.hospital.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.hospital.common.Constants;

import java.util.Date;

/**
 * JWT（JSON Web Token）工具类
 * <p>
 * 基于 com.auth0:java-jwt 库实现 Token 的生成与解析。
 * 主要用于用户登录认证，Token 中携带用户 ID、用户名和角色信息。
 * Token 默认有效期为 24 小时。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
public class JwtUtils {

    /**
     * 生成 JWT Token
     * <p>
     * 将用户 ID、用户名和角色标识作为自定义声明（claim）写入 Token。
     * Token 使用 HMAC256 算法进行签名，密钥从 Constants 中获取。
     * </p>
     *
     * @param userId   用户 ID
     * @param username 用户名
     * @param roleKey  角色标识（如 admin、doctor、patient）
     * @return 生成的 JWT Token 字符串
     */
    public static String generateToken(Long userId, String username, String roleKey) {
        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("username", username)
                .withClaim("roleKey", roleKey)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + Constants.TOKEN_EXPIRE_TIME))
                .sign(Algorithm.HMAC256(Constants.JWT_SECRET));
    }

    /**
     * 解析 JWT Token
     * <p>
     * 使用相同的密钥和算法验证 Token 的合法性，
     * 如果 Token 已过期或被篡改，将抛出异常。
     * </p>
     *
     * @param token JWT Token 字符串
     * @return 解码后的 JWT 对象，包含所有声明信息
     * @throws com.auth0.jwt.exceptions.JWTVerificationException Token 验证失败时抛出
     */
    public static DecodedJWT parseToken(String token) {
        // 创建验证器，使用相同的算法和密钥
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(Constants.JWT_SECRET)).build();
        // 验证并解码 Token
        return verifier.verify(token);
    }

    /**
     * 从 Token 中获取用户 ID
     *
     * @param token JWT Token 字符串
     * @return 用户 ID
     */
    public static Long getUserId(String token) {
        DecodedJWT jwt = parseToken(token);
        return jwt.getClaim("userId").asLong();
    }

    /**
     * 从 Token 中获取用户名
     *
     * @param token JWT Token 字符串
     * @return 用户名
     */
    public static String getUsername(String token) {
        DecodedJWT jwt = parseToken(token);
        return jwt.getClaim("username").asString();
    }

    /**
     * 从 Token 中获取角色标识
     *
     * @param token JWT Token 字符串
     * @return 角色标识（如 admin、doctor、patient）
     */
    public static String getRoleKey(String token) {
        DecodedJWT jwt = parseToken(token);
        return jwt.getClaim("roleKey").asString();
    }

    /**
     * 私有构造器，防止实例化工具类
     */
    private JwtUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }
}
