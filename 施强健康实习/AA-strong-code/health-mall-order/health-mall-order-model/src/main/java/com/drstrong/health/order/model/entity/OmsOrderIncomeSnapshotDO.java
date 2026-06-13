package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 订单收入快照
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2024-01-06
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("oms_order_income_snapshot")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OmsOrderIncomeSnapshotDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 处方编码
     */
    private String prescriptionSn;

    /**
     * 0 平台 1 合作
     */
    private Integer prescriptionType;

    /**
     * 开具人
     */
    private Long issuer;

    /**
     * 权属人
     */
    private Long proprietor;

    /**
     * 开具人比率
     */
    private BigDecimal issuerRate;

    /**
     * 权属人比率
     */
    private BigDecimal proprietorRate;

    /**
     * 权属人比率
     */
    private BigDecimal proprietorRightRate;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 1删除0正常
     */
    private Integer delFlag;

    /**
     * 乐观锁
     */
    private Integer version;

}
