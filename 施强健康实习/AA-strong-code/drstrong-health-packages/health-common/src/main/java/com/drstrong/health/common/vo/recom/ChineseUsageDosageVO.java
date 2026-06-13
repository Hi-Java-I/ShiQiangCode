package com.drstrong.health.common.vo.recom;

import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "中药用法用量VO")
public class ChineseUsageDosageVO extends UsageDosageVO implements Serializable {

    private static final long serialVersionUID = -192849612565691328L;

    @ApiModelProperty(value = "用药方式：内服 外敷")
    private String mode;

    @ApiModelProperty(value = "贴数")
    private Integer postsNum;

    @ApiModelProperty(value = "服用方式")
    private String takeMode;

    @ApiModelProperty(value = "服用时间")
    private String takeTime;

    @ApiModelProperty(value = "用药周期")
    private String usageDosage;

    @ApiModelProperty(value = "用药方式：0 内服 1 外用")
    private Integer modeFlag;

    public Integer getModeFlag() {
        return PrescriptionConstant.useModeList.contains(mode) ? 1 : 0;
    }
}
