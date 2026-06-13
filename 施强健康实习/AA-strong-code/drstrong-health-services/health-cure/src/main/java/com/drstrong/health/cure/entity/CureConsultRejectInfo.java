package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 问诊拒绝信息
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("cure_consult_reject_info")
@Builder
public class CureConsultRejectInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 拒绝类型：1太忙没时间，2其他原因
     */
    private Integer rejectType;

    /**
     * 拒绝理由
     */
    private String reason;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 修改时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记  1表示已删除
     */
    @TableLogic
    private Integer deleteFlag;


}
