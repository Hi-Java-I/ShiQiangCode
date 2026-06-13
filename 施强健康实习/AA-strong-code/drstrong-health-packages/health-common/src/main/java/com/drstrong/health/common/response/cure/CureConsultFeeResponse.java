package com.drstrong.health.common.response.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/10/30 14:26
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医患图文咨询费 响应值")
public class CureConsultFeeResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty("图文咨询配置id")
    private Long consultFeeConfigId;
    @ApiModelProperty("医生id")
    private Long ucDoctorId;
    @ApiModelProperty("患者id")
    private Long ucPatientId;
    @ApiModelProperty("收费金额，单位：分")
    private Long charge;
    @ApiModelProperty("问诊对话次数(-1表示无限次)")
    private Long times;
    @ApiModelProperty("问诊时长，单位：分")
    private Long duration;
    @ApiModelProperty("配置启用状态")
    private Integer configStatus;
}
