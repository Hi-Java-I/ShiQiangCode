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
 * 复诊提醒项目
 * </p>
 *
 * @author lx
 * @since 2021-12-08
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Accessors(chain = true)
public class CureReConsultRemindItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    /**
     * 复诊提醒id
     */
    private Long reConsultRemindId;

    /**
     * 项目类型：1随访问卷
     */
    private Integer itemType;

    /**
     * 业务id
     */
    private Long businessId;

    /**
     * 业务名称
     */
    private String businessName;

    /**
     * 业务扩展字段
     */
    private String businessExt;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 删除标记  1表示已删除
     */
    @TableLogic
    private Integer deleteFlag;
}
