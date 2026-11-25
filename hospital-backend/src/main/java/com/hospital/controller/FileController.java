package com.hospital.controller;

import com.hospital.common.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.UUID;

/**
 * 文件管理控制器
 * <p>
 * 负责处理文件的上传和下载操作，包括：
 * - 文件上传（图片、文档等），保存到指定目录并返回文件路径
 * - 文件下载/预览，根据文件名从上传目录读取文件并返回
 * </p>
 * <p>
 * 上传目录为：D:/智能医院门诊管理系统/
 * 文件以 UUID + 原始扩展名的方式重命名，避免文件名冲突。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传保存的根目录 */
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/";

    /**
     * 文件上传
     * <p>
     * 接收前端上传的文件，使用 UUID 生成唯一文件名（保留原始扩展名），
     * 将文件保存到指定目录，返回相对文件路径供前端访问。
     * </p>
     *
     * @param file 前端上传的文件（通过 form-data 的 "file" 字段传递）
     * @return 上传成功返回文件的相对路径
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        // 校验文件是否为空
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();

        // 提取文件扩展名（如 .jpg、.png、.pdf）
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 使用 UUID 生成唯一文件名，避免文件名冲突
        String newFilename = UUID.randomUUID().toString() + ext;

        // 确保上传目录存在，不存在则创建
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 构建目标文件对象
        File destFile = new File(UPLOAD_DIR + newFilename);

        try {
            // 将上传的文件保存到目标位置
            file.transferTo(destFile);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }

        // 返回相对文件路径，前端可通过 /api/file/{filename} 访问
        return Result.success("文件上传成功", newFilename);
    }

    /**
     * 文件下载/预览
     * <p>
     * 根据文件名从上传目录中读取文件，以字节流方式返回给前端。
     * 支持图片预览和文件下载。
     * </p>
     *
     * @param filename 文件名（上传时返回的 UUID 文件名）
     * @param response HTTP 响应对象，用于设置响应头和输出流
     */
    @GetMapping("/{filename}")
    public void getFile(@PathVariable String filename, HttpServletResponse response) {
        // 构建文件完整路径
        File file = new File(UPLOAD_DIR + filename);

        // 检查文件是否存在
        if (!file.exists()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // 根据文件扩展名设置响应的 Content-Type
        String contentType = getContentType(filename);
        response.setContentType(contentType);

        // 以字节流方式将文件内容写入响应输出流
        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.flush();
        } catch (IOException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 根据文件名后缀推断 Content-Type
     * <p>
     * 支持常见的图片格式和通用文件类型。
     * 未识别的扩展名默认返回 application/octet-stream。
     * </p>
     *
     * @param filename 文件名
     * @return 对应的 MIME 类型
     */
    private String getContentType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lower.endsWith(".png")) {
            return "image/png";
        } else if (lower.endsWith(".gif")) {
            return "image/gif";
        } else if (lower.endsWith(".bmp")) {
            return "image/bmp";
        } else if (lower.endsWith(".pdf")) {
            return "application/pdf";
        } else if (lower.endsWith(".doc") || lower.endsWith(".docx")) {
            return "application/msword";
        } else if (lower.endsWith(".xls") || lower.endsWith(".xlsx")) {
            return "application/vnd.ms-excel";
        }
        return "application/octet-stream";
    }
}
