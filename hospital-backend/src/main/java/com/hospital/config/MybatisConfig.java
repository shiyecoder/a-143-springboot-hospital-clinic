package com.hospital.config;

import org.springframework.context.annotation.Configuration;

/**
 * MyBatis配置类
 * MyBatis的核心配置已在application.yml中完成
 * 此类预留用于后续扩展自定义MyBatis配置（如自定义类型处理器、插件等）
 */
@Configuration
public class MybatisConfig {
    // 当前MyBatis配置通过application.yml实现
    // 包括：mapper文件路径、实体类别名包、驼峰命名映射等
    // 如需自定义TypeHandler或Plugin，可在此类中添加Bean定义
}
