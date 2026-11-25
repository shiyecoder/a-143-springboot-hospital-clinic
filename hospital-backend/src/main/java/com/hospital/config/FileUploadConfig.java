package com.hospital.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.io.File;

/**
 * 文件上传配置类
 * <p>
 * 负责读取文件上传路径配置，并在应用启动时自动创建上传目录。
 * 确保文件上传功能所需的目录结构在系统启动前就已准备就绪。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@Configuration
public class FileUploadConfig {

    /**
     * 文件上传路径
     * <p>从 application.yml 中读取 file.upload-path 配置项</p>
     */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 初始化方法：在 Bean 创建完成后自动执行
     * <p>
     * 检查文件上传目录是否存在，如果不存在则自动创建。
     * 使用 mkdirs() 方法可以递归创建多级目录。
     * </p>
     */
    @PostConstruct
    public void init() {
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                System.out.println("文件上传目录创建成功：" + uploadPath);
            } else {
                System.err.println("文件上传目录创建失败：" + uploadPath);
            }
        } else {
            System.out.println("文件上传目录已存在：" + uploadPath);
        }
    }

    /**
     * 获取文件上传路径
     *
     * @return 文件上传根目录路径
     */
    public String getUploadPath() {
        return uploadPath;
    }
}
