package com.drstrong.health.order.dao.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 订单扩展表：订单包含的西药/中药/健康辅助方信息主表扩展的中药类型订单明细表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Accessors(chain = true)
@TableName("oms_order_chinese_prescription")
public class OrderChinesePrescriptionDO {

    private static final long serialVersionUID=1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 剂量类型：1颗粒剂量；2饮片剂量
     */
    private Integer dosageType;

    /**
     * 贴数
     */
    private Integer postsNum;

    /**
     * 制作费用（分）
     */
    private Integer productCostAmount;

    /**
     * 开放金额
     */
    private Integer prescriptionAmount;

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
     * 是否删除：0：正常 1：删除
     */
    private Boolean delFlag;



}
