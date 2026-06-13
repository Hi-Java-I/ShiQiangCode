package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author: zsy
 * @Date: 2025/3/24 15:56
 */
@Data
@TableName("new_ads_huihui_manage_performance_day_stat")
public class NewAdsManagePerformanceDayStatEntity {

    /**
     * 主键
     */
    @TableId("id")
    private Long id;

    /**
     * 健管id
     */
    @TableField("user_id")
    private Long userId;

    /**
     * erp档案号
     */
    @TableField("erp_id")
    private String erpId;

    /**
     * 健管姓名
     */
    @TableField("user_name")
    private String userName;

    /**
     * 岗位
     */
    @TableField("job_name")
    private String jobName;

    /**
     * 部门IDS
     */
    @TableField("department_ids")
    private String departmentIds;

    /**
     * 当期坐班总时长(时)
     */
    @TableField("working_hours")
    private BigDecimal workingHours;

    /**
     * 有痕迹完成工单数
     */
    @TableField("trace_complete_work_order_cnt")
    private BigDecimal traceCompleteWorkOrderCnt;

    /**
     * 无痕迹完成工单数
     */
    @TableField("no_trace_complete_work_order_cnt")
    private BigDecimal noTraceCompleteWorkOrderCnt;

    /**
     * 完成工单数
     */
    @TableField("complete_work_order_cnt")
    private BigDecimal completeWorkOrderCnt;

    /**
     * 有痕迹处理工单数
     */
    @TableField("trace_pending_work_order_cnt")
    private BigDecimal tracePendingWorkOrderCnt;

    /**
     * 无痕迹处理工单数
     */
    @TableField("no_trace_pending_work_order_cnt")
    private BigDecimal noTracePendingWorkOrderCnt;

    /**
     * 处理工单数
     */
    @TableField("pending_work_order_cnt")
    private BigDecimal pendingWorkOrderCnt;

    /**
     * 成功服务患者数
     */
    @TableField("server_patient_cnt")
    private BigDecimal serverPatientCnt;

    /**
     * 成功服务医生数
     */
    @TableField("server_doctor_cnt")
    private BigDecimal serverDoctorCnt;

    /**
     * 成功服务数
     */
    @TableField("server_client_cnt")
    private BigDecimal serverClientCnt;

    /**
     * 满意数
     */
    @TableField("satisfied_cnt")
    private BigDecimal satisfiedCnt;

    /**
     * 不满意数
     */
    @TableField("dissatisfied_cnt")
    private BigDecimal dissatisfiedCnt;

    /**
     * 回滚超三次工单数
     */
    @TableField("rollback_over_three_cnt")
    private BigDecimal rollbackOverThreeCnt;

    /**
     * 效益金额(减当月退款)
     */
    @TableField("benefit_sales")
    private BigDecimal benefitSales;

    /**
     * 历史月退款额
     */
    @TableField("refund_sales")
    private BigDecimal refundSales;

    /**
     * 服务患者人次（旧）（含聊天）
     */
    @TableField("old_service_patient_cnt")
    private Long oldServicePatientCnt;

    /**
     * 服务医生人次（新）
     */
    @TableField("new_service_doctor_cnt")
    private Long newServiceDoctorCnt;

    /**
     * 服务患者人次（新）
     */
    @TableField("new_service_patient_cnt")
    private Long newServicePatientCnt;

    /**
     * 优秀案例数
     */
    @TableField("excellent_case_cnt")
    private Long excellentCaseCnt;

    /**
     * 统计类型：1-日 3-月
     */
    @TableField("stat_type")
    private Integer statType;

    /**
     * 统计日期
     */
    @TableField("stat_date")
    private LocalDate statDate;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("changed_at")
    private LocalDateTime changedAt;
}
