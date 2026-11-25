package com.hospital.controller;

import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.Medicine;
import com.hospital.service.MedicineService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 药品管理控制器
 * <p>
 * 负责处理药品信息的管理操作，包括：
 * - 药品列表分页查询（支持按药品名称、分类筛选）
 * - 查询所有药品（用于下拉选择等场景）
 * - 药品详情查询
 * - 新增药品
 * - 更新药品信息
 * - 删除药品
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/medicine")
public class MedicineController {

    /** 注入药品Service */
    @Resource
    private MedicineService medicineService;

    /**
     * 分页查询药品列表
     *
     * @param medicineName 药品名称（模糊查询，可为空）
     * @param category     药品分类（精确匹配，可为空）
     * @param pageNum      当前页码，默认值为 1
     * @param pageSize     每页数量，默认值为 10
     * @return 药品分页数据
     */
    @GetMapping("/list")
    public Result<PageResult<Medicine>> list(
            @RequestParam(required = false) String medicineName,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Medicine> pageResult = medicineService.getList(medicineName, category, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有药品（用于下拉选择等场景）
     *
     * @return 所有药品列表
     */
    @GetMapping("/all")
    public Result<List<Medicine>> getAll() {
        List<Medicine> list = medicineService.getAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询药品详情
     *
     * @param id 药品ID
     * @return 药品详细信息
     */
    @GetMapping("/{id}")
    public Result<Medicine> getById(@PathVariable Long id) {
        Medicine medicine = medicineService.getById(id);
        return Result.success(medicine);
    }

    /**
     * 新增药品
     *
     * @param medicine 药品信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Medicine medicine) {
        medicineService.add(medicine);
        return Result.success();
    }

    /**
     * 更新药品信息
     *
     * @param medicine 药品信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Medicine medicine) {
        medicineService.update(medicine);
        return Result.success();
    }

    /**
     * 根据ID删除药品
     *
     * @param id 药品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        medicineService.delete(id);
        return Result.success();
    }
}
