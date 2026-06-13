package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2024/9/19 18:55
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("business_calculate_result")
public class BusinessCalculateResultEntity implements Serializable {

    /**
     *  主键
     */
    private Long id;

    /**
     *  业务流水号（全局唯一）
     */
    private String serialNumber;

    /**
     *  业务ID
     */
    private String businessId;

    /**
     *  业务类型-工单绩效
     */
    private String businessType;

    /**
     *  关联id
     */
    private String correlationId;

    /**
     *  用户ID
     */
    private String userId;

    /**
     *  用户角色类型
     */
    private Integer userRoleType;

    /**
     *  所属人部门
     */
    private Long userDept;

    /**
     *  架构层级
     */
    private String content;

    /**
     *  计算类型：处方待购成功服务患者数
     */
    private String calculateType;

    /**
     *  计算结果
     */
    private String calculateResult;

    /**
     *  创建人
     */
    private Long createdBy;

    /**
     *  创建时间
     */
    private Date createdAt;

    /**
     *  修改人
     */
    private Long changedBy;

    /**
     *  修改时间
     */
    private Date changedAt;

    /**
     *  备注
     */
    private String remarks;

    /**
     *  是否删除（0：未删除，1：删除）
     */
    private Integer delFlag;

}
