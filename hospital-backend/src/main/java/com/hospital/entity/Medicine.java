package com.hospital.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Medicine {
    private Long id;              // 药品ID
    private String medicineName;  // 药品名称
    private String category;      // 药品分类
    private String specification; // 规格
    private String unit;          // 单位
    private BigDecimal price;     // 单价
    private Integer stock;        // 库存数量
    private String manufacturer;  // 生产厂家
    private String image;         // 药品图片
    private String description;   // 药品描述
    private Integer status;       // 状态 0=下架 1=上架
    private Date createTime;      // 创建时间
    private Date updateTime;      // 更新时间
}
