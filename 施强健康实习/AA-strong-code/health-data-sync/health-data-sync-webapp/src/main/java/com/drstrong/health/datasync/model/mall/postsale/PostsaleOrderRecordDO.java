package com.drstrong.health.datasync.model.mall.postsale;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 售后订单原因记录
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("mall_postsale_order_record")
public class PostsaleOrderRecordDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 售后单主键ID
     */
    private Long postsaleId;

    /**
     * 售后单编号
     */
    @TableField(value = "mall_postsale_sn")
    private String postsaleSn;

    /**
     * 记录类型:1-发起售后单原因,2-取消售后原因,3-确认收货备注,4-确认退款备注
     */
    private Integer recordType;

    /**
     * 原因字典id
     */
    private Long postsaleReasonId;

    /**
     * 备注说明
     */
    private String remark;

    private Long createdBy;

    private LocalDateTime createdAt;

    private Long changedBy;

    private LocalDateTime changedAt;

    private Integer delFlag;
}
