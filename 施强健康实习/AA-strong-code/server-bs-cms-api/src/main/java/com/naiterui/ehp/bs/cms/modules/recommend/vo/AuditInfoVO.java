package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author guoyongxiang
 * @date 2019-06-18 17:16
 * @since 1.0.0
 */
@Data
public class AuditInfoVO {

    /**
     * 审核状态(0:待审核,1:通过,2:不通过)
     */
    @ApiModelProperty(value = "审核状态(0:待审核,1:通过,2:不通过)")
    private Integer status;

    /**
     * 审核类型(1:系统,2:人工)
     */
    @ApiModelProperty(value = "审核类型(1:系统,2:人工)")
    private Integer auditType;

    /**
     * 审核人
     */
    @ApiModelProperty(value = "审核人")
    private String auditUser;

    /**
     * 审核时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "审核时间")
    private Date auditTime;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

}
