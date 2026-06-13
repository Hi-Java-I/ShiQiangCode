package com.naiterui.ehp.bs.cms.modules.recommend.entity;


import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("recom_audit_config")
public class RecomAuditConfig implements Serializable {

    /**
     * 审核类型-系统自动
     */
    public static final Integer AUDIT_TYPE_AUTO = 1;
    /**
     * 审核类型-人工
     */
    public static final Integer AUDIT_TYPE_MANUAL = 2;

    /**
     * 主键
     */
    private Long id;

    /**
     * 审核类型(1:系统审核,2:人工审核)
     */
    private Integer auditType;

    /**
     * 操作备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 乐观锁
     */
    private Integer version;

}
