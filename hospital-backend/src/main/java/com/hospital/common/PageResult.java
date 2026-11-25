package com.hospital.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页查询结果封装类
 * <p>
 * 用于统一封装分页查询的返回数据，包含：
 * - total：总记录数
 * - list：当前页数据列表
 * - pageNum：当前页码
 * - pageSize：每页记录数
 * - pages：总页数
 * </p>
 *
 * @param <T> 列表中元素的类型
 * @author hospital
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /** 总记录数 */
    private long total;

    /** 当前页数据列表 */
    private List<T> list;

    /** 当前页码（从 1 开始） */
    private int pageNum;

    /** 每页显示的记录数 */
    private int pageSize;

    /** 总页数 */
    private int pages;
}
