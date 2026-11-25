package com.hospital.controller;

import com.hospital.common.Result;
import com.hospital.entity.SysUser;
import com.hospital.service.SysUserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

/**
 * 个人中心控制器
 * <p>
 * 负责处理当前登录用户的个人信息管理，包括：
 * - 获取当前用户个人信息
 * - 更新个人资料（姓名、手机号、邮箱等）
 * - 修改密码（需验证旧密码）
 * - 上传/更换头像
 * </p>
 * <p>
 * 所有接口都通过 JWT 拦截器获取当前登录用户的ID。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    /** 注入系统用户Service */
    @Resource
    private SysUserService sysUserService;

    /** 头像上传保存的根目录 */
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/";

    /**
     * 获取当前登录用户的个人信息
     * <p>
     * 从 JWT 拦截器设置的请求属性中获取当前用户ID，
     * 查询并返回完整的用户信息（密码字段会被清空）。
     * </p>
     *
     * @param request HTTP 请求对象，包含拦截器设置的 userId 属性
     * @return 当前用户的个人信息
     */
    @GetMapping("/info")
    public Result<SysUser> info(HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的ID（由 JWT 拦截器设置）
        Long userId = (Long) request.getAttribute("userId");

        // 根据用户ID查询完整的用户信息
        SysUser user = sysUserService.getById(userId);

        // 清除密码字段，避免返回给前端
        user.setPassword(null);

        return Result.success(user);
    }

    /**
     * 更新当前用户的个人资料
     * <p>
     * 允许用户修改自己的基本信息，如真实姓名、手机号、邮箱、性别等。
     * 用户ID从 JWT 拦截器解析的请求属性中获取，确保只能修改自己的信息。
     * </p>
     *
     * @param user    用户信息（包含要更新的字段）
     * @param request HTTP 请求对象，包含拦截器设置的 userId 属性
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysUser user, HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的ID，确保只能修改自己的信息
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);

        // 不允许通过此接口修改密码和角色
        user.setPassword(null);
        user.setRoleId(null);

        sysUserService.update(user);
        return Result.success("个人资料更新成功");
    }

    /**
     * 修改密码
     * <p>
     * 需要提供旧密码和新密码。系统会先验证旧密码是否正确，
     * 验证通过后将新密码加密存储。
     * </p>
     *
     * @param params  包含 oldPassword（旧密码）和 newPassword（新密码）的参数
     * @param request HTTP 请求对象，包含拦截器设置的 userId 属性
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result<?> changePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        // 从请求属性中获取当前登录用户的ID
        Long userId = (Long) request.getAttribute("userId");

        // 从请求体中获取旧密码和新密码
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        // 调用 Service 层修改密码（内部会验证旧密码）
        sysUserService.changePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功");
    }

    /**
     * 上传/更换头像
     * <p>
     * 接收前端上传的头像文件，使用 UUID 生成唯一文件名保存到服务器，
     * 并更新当前用户的头像路径字段。
     * </p>
     *
     * @param file    前端上传的头像文件
     * @param request HTTP 请求对象，包含拦截器设置的 userId 属性
     * @return 上传成功返回新的头像文件路径
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        // 校验文件是否为空
        if (file.isEmpty()) {
            return Result.error("头像文件不能为空");
        }

        // 从请求属性中获取当前登录用户的ID
        Long userId = (Long) request.getAttribute("userId");

        // 获取原始文件名并提取扩展名
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 使用 UUID 生成唯一文件名
        String newFilename = UUID.randomUUID().toString() + ext;

        // 确保上传目录存在
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 保存头像文件到服务器
        File destFile = new File(UPLOAD_DIR + newFilename);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            return Result.error("头像上传失败：" + e.getMessage());
        }

        // 更新用户的头像路径
        sysUserService.updateAvatar(userId, newFilename);

        return Result.success("头像更新成功", newFilename);
    }
}
