package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description MedicalGuideInfoVO
 * @since 2024/11/28
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("患者导诊记录信息")
public class MedicalGuideInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("是否使用AI")
    @Builder.Default
    private Boolean useAIFlag = Boolean.FALSE;

    @ApiModelProperty("患者是否绑定医生")
    private Boolean bindDoctorFlag;

    @ApiModelProperty("是否展示人工服务按钮")
    @Builder.Default
    private Boolean showmanualServiceButton = Boolean.FALSE;

    @ApiModelProperty("导诊是否结束")
    @Builder.Default
    private Boolean guideCloseFlag = Boolean.FALSE;
}
