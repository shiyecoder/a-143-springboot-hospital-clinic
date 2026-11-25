package com.hospital.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.common.Constants;
import com.hospital.common.Result;
import com.hospital.utils.JwtUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 拦截器
 * <p>
 * 实现 HandlerInterceptor 接口，在请求到达 Controller 之前进行 Token 验证。
 * 从请求头中获取 Token，解析后将用户信息设置到请求属性中，
 * 供后续的 Controller 使用。如果 Token 无效或缺失，返回 401 未授权响应。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    /** JSON 序列化工具：用于将错误响应转换为 JSON 格式 */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 请求预处理方法
     * <p>
     * 在请求到达 Controller 之前执行。从请求头中提取 Token，
     * 验证其有效性并解析出用户信息（用户 ID、用户名、角色标识），
     * 然后将这些信息存入请求属性，供 Controller 层获取。
     * </p>
     *
     * @param request  HTTP 请求对象
     * @param response HTTP 响应对象
     * @param handler  处理器对象
     * @return true 表示放行请求；false 表示拦截请求
     * @throws Exception 处理过程中可能发生的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 预检请求直接放行（CORS 跨域支持）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头中获取 Token
        String token = request.getHeader(Constants.TOKEN_HEADER);

        // Token 为空，返回 401 未授权
        if (token == null || token.trim().isEmpty()) {
            sendUnauthorizedResponse(response, "未提供认证令牌，请先登录");
            return false;
        }

        try {
            Long userId = JwtUtils.getUserId(token);
            String username = JwtUtils.getUsername(token);
            String roleKey = JwtUtils.getRoleKey(token);

            // 将用户信息存入请求属性，供 Controller 层使用
            request.setAttribute(Constants.REQUEST_USER_ID, userId);
            request.setAttribute(Constants.REQUEST_USERNAME, username);
            request.setAttribute(Constants.REQUEST_ROLE_KEY, roleKey);

            // 验证通过，放行请求
            return true;
        } catch (Exception e) {
            // Token 验证失败（过期、被篡改等），返回 401 未授权
            sendUnauthorizedResponse(response, "认证令牌无效或已过期，请重新登录");
            return false;
        }
    }

    /**
     * 发送 401 未授权响应
     * <p>
     * 将错误信息封装为统一的 Result 对象，以 JSON 格式返回给前端。
     * </p>
     *
     * @param response HTTP 响应对象
     * @param message  错误提示信息
     * @throws Exception 写入响应时可能发生的异常
     */
    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.error(401, message);
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(result));
    }
}
