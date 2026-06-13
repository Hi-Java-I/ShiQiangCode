package com.naiterui.ehp.bs.cms.modules.mall.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 售后订单原因记录表
 *
 */
@Data
@Builder
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "e_postsale_order_record")
public class PostSaleRecord implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 发起售后单原因
     */
    public static final Integer RECORD_TYPE_ADD_POSTSALE_REASON = 1;

    /**
     * 确认收货备注
     */
    public static final Integer RECORD_TYPE_RECEIPT_REMARK = 2;

    /**
     * 确认退款备注
     */
    public static final Integer RECORD_TYPE_REFUND_REMARK = 3;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * 操作内容
     */
    @Column(name = "order_id")
    private Long orderId;

    /**
     * 售后单ID
     */
    @Column(name = "postsale_id ")
    private Long postsaleId;

    /**
     * 记录类型： 1 发起售后单原因 ， 2 确认退款备注  ，3 确认收货备注
     */
    @Column(name = "record_type")
    private Integer recordType;
    /**
     * 售后原因，具体以字典为准
     */
    @Column(name = "sales_selection")
    private Integer salesSelection;

    /**
     * 备注说明
     */
    @Column(name = "sales_reason")
    private String salesReason;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 修改时间
     */
    @Column(name = "changed_at")
    private Date changedAt;

    /**
     * 修改人
     */
    @Column(name = "changed_by")
    private String changedBy;

    /**
     * 是否删除
     */
    @Column(name = "del_flag")
    private Integer delFlag;

}
