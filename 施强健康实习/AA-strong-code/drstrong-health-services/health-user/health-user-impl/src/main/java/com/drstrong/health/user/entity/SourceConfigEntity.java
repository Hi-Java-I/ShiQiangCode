package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("source_config")
public class SourceConfigEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户类型
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    private Integer userType;

    /**
     * 场景来源
     */
    private Integer userScene;

    /**
     * 策略类名称 STATIC/CODE
     */
    private String handlerBean;

    /**
     * 字段映射
     */
    private String fieldMapping;

    /**
     * 是否启用 0：否 ，1：是
     */
    private Integer isEnabled;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

    /**
     * 备注
     */
    private String remarks;


}
