package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description WorkOrderUserTagVO
 * @since 2024/11/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderUserTagVO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final Integer OLD_PATIENT = 1;

    @ApiModelProperty("工单类型")
    private Integer businessType;

    @ApiModelProperty("用户ID")
    private Long ucUserId;

    @ApiModelProperty("触达类型")
    private Integer accessType;

    @ApiModelProperty("业务信息")
    private String bussinessId;

    @ApiModelProperty("用户标签")
    private Integer tag;
}
