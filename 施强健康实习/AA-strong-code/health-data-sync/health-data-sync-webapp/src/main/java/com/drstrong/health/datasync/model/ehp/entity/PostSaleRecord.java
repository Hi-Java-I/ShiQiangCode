package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 售后订单原因记录表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("e_postsale_order_record")
public class PostSaleRecord {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 操作内容
     */
    private Long orderId;

    /**
     * 售后单ID
     */
    private Long postsaleId;

    /**
     * 记录类型： 1 发起售后单原因 ， 2 确认退款备注  ，3 确认收货备注
     */
    private Integer recordType;
    /**
     * 售后原因，具体以字典为准
     */
    private Integer salesSelection;

    /**
     * 备注说明
     */
    private String salesReason;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 是否删除
     */
    private Integer delFlag;

}
