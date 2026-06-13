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
 * 患者回复工单关联表
 * </p>
 *
 * @author liping
 * @since 2023-11-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("da_patient_reply_work_order_relation")
public class DaPatientReplyWorkOrderRelationEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 群聊类型：0-三方群，2-私聊群，3-导诊群
     */
    private Integer groupType;

    /**
     * 群聊id
     */
    private String groupId;

    /**
     * 工单id
     */
    private Long workOrderId;

    /**
     * 患者回复时间
     */
    private Date patientReplyAt;

    /**
     * 删除标记：0-正常未删除，1-已删除
     */
    private Integer deleteFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private String changedBy;

}
