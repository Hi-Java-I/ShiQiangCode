package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class RecomAuditConfigVO {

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

}
