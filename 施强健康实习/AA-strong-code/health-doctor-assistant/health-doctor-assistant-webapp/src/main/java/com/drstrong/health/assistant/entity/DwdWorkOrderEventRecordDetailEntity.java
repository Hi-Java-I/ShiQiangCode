package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单处理顺序宽表
 * @Author: zsy
 * @Date: 2025/3/24 15:12
 */
@Data
@TableName("dwd_huihui_work_order_event_record_detail")
public class DwdWorkOrderEventRecordDetailEntity {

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
    @TableField("work_order_complete_time")
    private LocalDateTime workOrderCompleteTime;

    /**
     * 工单开始处理时间
     */
    @TableField("processing_start_time")
    private LocalDateTime processingStartTime;

    /**
     * 工单结束处理时间
     */
    @TableField("processing_end_time")
    private LocalDateTime processingEndTime;

    /**
     * 工单处理顺序
     */
    @TableField("processing_order")
    private Long processingOrder;

    /**
     * 工单是否有痕迹 0 没有 1 有
     */
    @TableField("is_trace")
    private Integer isTrace;

    /**
     * 工单是否自动完成 0 没有 1 有
     */
    @TableField("is_auto_complete")
    private Integer isAutoComplete;

    /**
     * 计算类型 （完成&处理工单&效益金额&回滚超三次）
     */
    @TableField("calculate_type")
    private String calculateType;

    /**
     * 计算结果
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
     * 工单是否删除 0 未删除 1 删除
     */
    @TableField("business_del_flag")
    private Integer businessDelFlag;

    /**
     * 订单是否删除 0 未删除 1 删除
     */
    @TableField("order_del_flag")
    private Integer orderDelFlag;

    /**
     * 埋点是否删除 0 未删除 1 删除
     */
    @TableField("event_del_flag")
    private Integer eventDelFlag;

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