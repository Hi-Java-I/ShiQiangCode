package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 
 * </p>
 *
 * @author liping
 * @since 2022-04-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("da_work_order_deal_history")
public class DaWorkOrderDealHistoryEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 工单处理人id
     */
    private Long dealAssistantId;

    /**
     * 工单id
     */
    private Long workOrderId;

    /**
     * 转交id
     */
    private Long transferId;

    /**
     * 工单状态 ：空 ：全部 1：待分配 2 待处理 3 处理中 4 已完成 5 已失效
     */
    private Integer orderStatus;

    /**
     * 分配时间
     */
    private Date allotTime;

    /**
     * 处理时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;


}
