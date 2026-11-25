package com.hospital;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智能医院门诊管理系统 - 启动类
 * <p>
 * 该类是 Spring Boot 应用的入口，负责启动整个后端服务。
 * 使用 @MapperScan 注解自动扫描 MyBatis 的 Mapper 接口，
 * 避免在每个 Mapper 接口上单独添加 @Mapper 注解。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@SpringBootApplication
@MapperScan("com.hospital.mapper")
public class HospitalApplication {

    /**
     * 应用程序主入口方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(HospitalApplication.class, args);
        System.out.println("=========================================");
        System.out.println("  智能医院门诊管理系统启动成功！");
        System.out.println("  访问地址：http://localhost:8083");
        System.out.println("=========================================");
    }
}
