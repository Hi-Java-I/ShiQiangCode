package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单计算结果明细宽表
 * @Author: zsy
 * @Date: 2025/3/26 15:52
 */
@Data
@TableName("dws_huihui_work_order_calculate_result_detail")
public class DwsWorkOrderCalculateResultDetailEntity {

    /**
     * 健管Id
     */
    @TableId("user_id")
    private Long userId;

    /**
     * ERP Id
     */
    @TableField("erp_id")
    private String erpId;

    /**
     * 部门Ids
     */
    @TableField("department_ids")
    private String departmentIds;

    /**
     * 工单Id
     */
    @TableField("work_order_id")
    private Long workOrderId;

    /**
     * 工单类型
     */
    @TableField("work_order_type")
    private Integer workOrderType;

    /**
     * 工单生成时间
     */
    @TableField("work_order_created_at")
    private LocalDateTime workOrderCreatedAt;

    /**
     * 工单完成时间
     */
    @TableField("work_order_completion_time")
    private LocalDateTime workOrderCompletionTime;

    /**
     * 工单是否有痕迹 0 没有 1 有
     */
    @TableField("is_trace")
    private Integer isTrace;

    /**
     * 工单是否自动完成 0 没有 1 有
     */
    @TableField("is_auto_completion")
    private Integer isAutoCompletion;

    /**
     * 结算类型
     */
    @TableField("calculate_type")
    private String calculateType;

    /**
     * 结算结果
     */
    @TableField("calculate_result")
    private String calculateResult;

    /**
     * 订单编码
     */
    @TableField("order_sn")
    private String orderSn;

    /**
     * 订单支付时间
     */
    @TableField("payment_time")
    private LocalDateTime paymentTime;

    /**
     * 订单开始处理时间
     */
    @TableField("processing_start_time")
    private LocalDateTime processingStartTime;

    /**
     * 订单结束处理时间
     */
    @TableField("processing_end_time")
    private LocalDateTime processingEndTime;

    /**
     * 订单退款时间
     */
    @TableField("refund_at")
    private LocalDateTime refundAt;

    /**
     * 患者ucId
     */
    @TableField("uc_patient_id")
    private Long ucPatientId;

    /**
     * 患者姓名
     */
    @TableField("patient_name")
    private String patientName;

    /**
     * 评价时间
     */
    @TableField("evaluate_time")
    private LocalDateTime evaluateTime;

    /**
     * 评价结果
     */
    @TableField("evaluate_result")
    private String evaluateResult;

    /**
     * 结算是否删除 0 未删除 1 删除
     */
    @TableField("business_del_flag")
    private Integer businessDelFlag;

    /**
     * 订单是否删除 0 未删除 1 删除
     */
    @TableField("order_del_flag")
    private Integer orderDelFlag;

    /**
     * 评价是否删除 0 未删除 1 删除
     */
    @TableField("evaluate_del_flag")
    private Integer evaluateDelFlag;

    /**
     * 结算表创建时间
     */
    @TableField("calculate_created_at")
    private LocalDateTime calculateCreatedAt;

    /**
     * 写入时间
     */
    @TableField("update_at")
    private LocalDateTime updateAt;
}