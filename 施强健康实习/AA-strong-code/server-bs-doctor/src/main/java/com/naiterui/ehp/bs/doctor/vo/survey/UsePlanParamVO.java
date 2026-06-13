package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 使用计划参数
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/23 下午8:41
 * @since 1.0.0
 */
@Data
public class UsePlanParamVO implements Serializable {
    private static final long serialVersionUID = 3103677329821497678L;
    @ApiModelProperty(value = "计划ID")
    private Long planId;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "群聊id" )
    private Long groupId;

    @ApiModelProperty(value = "问诊id" )
    private Long consultId;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
