package com.hospital.common;

/**
 * 系统常量定义类
 * <p>
 * 集中管理系统中使用的各类常量，避免在代码中硬编码。
 * 包括默认密码、JWT 密钥、请求头名称、用户角色等常量定义。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
public class Constants {

    /** 默认密码：新建用户或重置密码时使用 */
    public static final String DEFAULT_PASSWORD = "123456";

    /** JWT 加密密钥：用于 Token 的签名和验证 */
    public static final String JWT_SECRET = "hospital_outpatient_jwt_secret_2024";

    /** Token 请求头名称：前端通过此请求头传递 Token */
    public static final String TOKEN_HEADER = "Authorization";

    /** Token 有效期：24 小时（单位：毫秒） */
    public static final long TOKEN_EXPIRE_TIME = 24 * 60 * 60 * 1000L;

    // ======================== 用户角色常量 ========================

    /** 角色：管理员 */
    public static final String ROLE_ADMIN = "admin";

    /** 角色：医生 */
    public static final String ROLE_DOCTOR = "doctor";

    /** 角色：患者 */
    public static final String ROLE_PATIENT = "patient";

    // ======================== 请求属性 Key ========================

    /** 请求属性 Key：当前登录用户 ID */
    public static final String REQUEST_USER_ID = "userId";

    /** 请求属性 Key：当前登录用户名 */
    public static final String REQUEST_USERNAME = "username";

    /** 请求属性 Key：当前登录用户角色标识 */
    public static final String REQUEST_ROLE_KEY = "roleKey";

    /**
     * 私有构造器，防止实例化工具类
     */
    private Constants() {
        throw new UnsupportedOperationException("常量类不允许实例化");
    }
}
