package com.drstrong.health.datasync.model.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 订单扩展表：订单包含的西药/中药/健康辅助方信息主表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("oms_order_prescription")
public class OrderPrescriptionDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;
    /**
     * 父订单编号
     */
    private String orderParentSn;
    /**
     *
     */
    private Integer businessType;
    /**
     * 医院id
     */
    private Integer hospitalId;
    /**
     * 中药处方/西药处方/健康辅助方id
     */
    private Long businessId;
    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 中药处方/西药处方/健康辅助方编号
     */
    private String businessSn;

    private String businessCode;

    private String businessDesc;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除，0：正常；1：删除
     */
    private Boolean delFlag;

    /**
     * 是否作废，0：正常；1：作废
     */
    private Integer invalid;
}
