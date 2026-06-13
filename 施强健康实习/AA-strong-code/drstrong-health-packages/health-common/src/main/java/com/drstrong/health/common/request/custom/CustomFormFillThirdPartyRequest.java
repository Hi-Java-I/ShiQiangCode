package com.drstrong.health.common.request.custom;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName CustomFormFillThirdPartyRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/7/30 11:17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomFormFillThirdPartyRequest implements Serializable {
    private static final long serialVersionUID = 202507301118523523L;

    @ApiModelProperty(value = "模板id")
    private String templateId;

    @ApiModelProperty(value = "发送时间")
    private Long sendTime;

    @ApiModelProperty("医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ApiModelProperty("群聊类型")
    private Integer groupType;

    @ApiModelProperty("用户中心的用户id")
    private Long ucUserId;

    @ApiModelProperty("用户类型：1患者、2医生、3销售、4医助")
    private Integer userType;
}
