package com.hospital.controller;

import com.hospital.common.Constants;
import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.ChargeRecord;
import com.hospital.service.ChargeRecordService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 收费记录管理控制器
 * <p>
 * 负责处理收费记录的管理操作，包括：
 * - 收费记录列表分页查询（支持按患者ID、收费类型、支付状态筛选）
 * - 收费记录详情查询
 * - 新增收费记录
 * - 更新收费记录
 * - 删除收费记录
 * - 支付操作（选择支付方式完成付款）
 * - 退款操作
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/charge")
public class ChargeRecordController {

    @Resource
    private ChargeRecordService chargeRecordService;

    /**
     * 分页查询收费记录列表（数据隔离：患者只看自己的，管理员看全部）
     */
    @GetMapping("/list")
    public Result<PageResult<ChargeRecord>> list(
            HttpServletRequest request,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Integer chargeType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String patientName,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        String roleKey = (String) request.getAttribute(Constants.REQUEST_ROLE_KEY);
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        if (Constants.ROLE_PATIENT.equals(roleKey)) {
            patientId = userId;
        }
        PageResult<ChargeRecord> pageResult = chargeRecordService.getList(
                patientId, chargeType, status, patientName, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询收费记录详情
     *
     * @param id 收费记录ID
     * @return 收费记录详细信息
     */
    @GetMapping("/{id}")
    public Result<ChargeRecord> getById(@PathVariable Long id) {
        ChargeRecord chargeRecord = chargeRecordService.getById(id);
        return Result.success(chargeRecord);
    }

    /**
     * 新增收费记录
     *
     * @param chargeRecord 收费记录信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody ChargeRecord chargeRecord) {
        chargeRecordService.add(chargeRecord);
        return Result.success();
    }

    /**
     * 更新收费记录
     *
     * @param chargeRecord 收费记录信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody ChargeRecord chargeRecord) {
        chargeRecordService.update(chargeRecord);
        return Result.success();
    }

    /**
     * 根据ID删除收费记录
     *
     * @param id 收费记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        chargeRecordService.delete(id);
        return Result.success();
    }

    /**
     * 支付收费记录
     *
     * @param params 包含 id（收费记录ID）和 payMethod（支付方式）的参数
     * @return 操作结果
     */
    @PutMapping("/pay")
    public Result<?> pay(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer payMethod = Integer.valueOf(params.get("payMethod").toString());
        chargeRecordService.pay(id, payMethod);
        return Result.success("支付成功");
    }

    /**
     * 退款
     *
     * @param id 收费记录ID
     * @return 操作结果
     */
    @PutMapping("/refund/{id}")
    public Result<?> refund(@PathVariable Long id) {
        chargeRecordService.refund(id);
        return Result.success("退款成功");
    }
}
