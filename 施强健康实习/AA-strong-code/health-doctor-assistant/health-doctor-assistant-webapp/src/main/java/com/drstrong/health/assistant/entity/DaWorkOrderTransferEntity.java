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
 * 医生助手工单转交信息表
 * </p>
 *
 * @author liping
 * @since 2022-03-21
 */
@Data
@TableName("da_work_order_transfer")
public class DaWorkOrderTransferEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 工单id
     */
    private Long workOrderId;

    /**
     * 发起转交人id
     */
    private Long transferLaunchId;

    /**
     * 被转交人id
     */
    private Long transferAllotId;

    /**
     * 转交备注
     */
    private String transferRemark;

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
