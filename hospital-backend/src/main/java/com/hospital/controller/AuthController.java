package com.hospital.controller;

import com.hospital.common.Result;
import com.hospital.entity.SysUser;
import com.hospital.service.SysUserService;
import com.hospital.utils.JwtUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * <p>
 * 负责处理用户认证相关的请求，包括：
 * - 用户登录（账号密码校验 + JWT Token 生成）
 * - 用户注册（默认角色为患者）
 * - 获取当前登录用户信息（通过 JWT 拦截器解析的用户ID）
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** 注入系统用户Service */
    @Resource
    private SysUserService sysUserService;

    /**
     * 用户登录
     * <p>
     * 接收用户名和密码，验证通过后生成 JWT Token。
     * 返回的数据包含 token 和用户基本信息（密码字段会被清空）。
     * </p>
     *
     * @param loginParam 登录参数，包含 username 和 password
     * @return 包含 token 和用户信息的 Map
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> loginParam) {
        // 从请求体中获取用户名和密码
        String username = loginParam.get("username");
        String password = loginParam.get("password");

        // 调用 Service 层进行登录验证，验证失败会抛出异常
        SysUser user = sysUserService.login(username, password);

        String token = JwtUtils.generateToken(user.getId(), user.getUsername(), user.getRoleKey());

        // 清除密码字段，避免返回给前端
        user.setPassword(null);

        // 构建返回数据：包含 token 和用户信息
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);

        return Result.success("登录成功", data);
    }

    /**
     * 用户注册
     * <p>
     * 接收用户注册信息，默认角色为患者（roleId=3）。
     * 密码会在 Service 层使用 MD5 加密存储。
     * </p>
     *
     * @param user 用户注册信息（包含 username、password 等）
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        // 调用 Service 层进行用户注册
        SysUser registeredUser = sysUserService.register(user);
        return Result.success("注册成功", registeredUser);
    }

    /**
     * 获取当前登录用户信息
     * <p>
     * 通过 JWT 拦截器解析 Token 后，将用户ID设置到请求属性中。
     * 此接口从请求属性中获取用户ID，然后查询完整的用户信息。
     * </p>
     *
     * @param request HTTP 请求对象，包含拦截器设置的 userId 属性
     * @return 当前登录用户的详细信息
     */
    @GetMapping("/info")
    public Result<?> info(HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的ID（由 JWT 拦截器设置）
        Long userId = (Long) request.getAttribute("userId");

        // 根据用户ID查询完整的用户信息
        SysUser user = sysUserService.getById(userId);

        // 清除密码字段，避免返回给前端
        user.setPassword(null);

        return Result.success(user);
    }
}
