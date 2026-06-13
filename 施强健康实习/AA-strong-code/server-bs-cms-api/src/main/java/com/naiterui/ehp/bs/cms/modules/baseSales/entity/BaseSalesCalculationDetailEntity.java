package com.naiterui.ehp.bs.cms.modules.baseSales.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 基础销售额计算明细表
 * </p>
 *
 * @author liping
 * @since 2023-02-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("base_sales_calculation_detail")
public class BaseSalesCalculationDetailEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 一次业务发生的ID、贯穿整个事务
     */
    private String businessId;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 部门id
     */
    private Integer deptId;

    /**
     * 0 不处理 1 加 2 减 3 覆盖
     */
    private Integer operator;

    /**
     * 计算值
     */
    private String calculationValue;

    /**
     * 计算值类型 0 医生ID列表 1 销售额
     */
    private Boolean calculationValueType;

    /**
     * 基础销售额月份
     */
    private String salesMonth;

    /**
     * 0 个人基础销售额 1 部门基础销售额
     */
    private Integer salesType;

    /**
     * 事件发生时间
     */
    private Date eventTime;

    /**
     * 岗位名称
     */
    private String jobName;

    /**
     * 变更原因
     */
    private String changeCause;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 是否删除（0：未删除，1：删除）
     */
    private Boolean delFlag;


}
