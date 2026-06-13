package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
    import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * '医助工单类型表
 * </p>
 *
 * @author lilinqian@cnstrong.cn
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
@TableName("da_doctor_assistant_type")
public class DaDoctorAssistantTypeEntity implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 1:医助医生 2:测试医助 3:销售医助
     */
    public static final int WORK_TYPE_ASS = 1;
    public static final int WORK_TYPE_TEST = 2;
    public static final int WORK_TYPE_SALE = 3;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 医生助手id
     */
    private Long daDoctorAssistantId;

    /**
     * 医助工单类型 1:医助医生 2:测试医助 3:销售医助
     */
    private Integer workOrderType;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;


}
