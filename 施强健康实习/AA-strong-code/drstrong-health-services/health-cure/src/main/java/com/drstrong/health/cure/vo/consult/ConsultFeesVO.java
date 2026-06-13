package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class ConsultFeesVO {

    /**
     * @see com.drstrong.health.cure.enums.ConsultTypeEnum
     */
    @ApiModelProperty("问诊类型：问诊类型：0图文问诊、1音视频问诊、2电话问诊")
    @NotNull(message = "医生id不能为空")
    private Integer consultType;

    /**
     * 医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;

    /**
     * 患者id
     * 如果是0标识医生的全局诊费
     */
    @ApiModelProperty("患者id，如果是0表示医生的全局诊费")
    private Long patientId;

    @ApiModelProperty("图文/电话咨询配置id")
    private Long consultFeeConfigId;
    @ApiModelProperty("问诊对话次数(-1表示无限次)")
    private Long times;
    @ApiModelProperty("问诊时长，单位：分")
    private Long duration;
    /**
     * 收费金额（单位分）
     */
    @ApiModelProperty("收费金额（单位分）")
    private Integer charge;

    @ApiModelProperty("门诊患者首次免费开关 0:是 1:否")
    private Integer firsCureFree;

    /**
     * 是否被拉黑
     */
    @ApiModelProperty("是否被拉黑")
    private boolean blockFlag;

    @ApiModelProperty("图文/电话咨询文案内容")
    private String consultGuideContent;
}
