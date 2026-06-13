package com.naiterui.ehp.bs.recommend.vo.chinese.req.sub;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel(value = "用法用量")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Usage implements Serializable {

    private static final long serialVersionUID = -1664377017127865762L;

    @ApiModelProperty(value = "用药方式：内服 外敷")
    private String mode;

    @ApiModelProperty(value = "贴数")
    @NotNull(message = "贴数不能为空")
    @Min(1)
    private Integer postsNum;

    @ApiModelProperty(value = "服用方式")
    private String takeMode;

    @ApiModelProperty(value = "服用时间")
    private String takeTime;

    /**
     * 以下为协定方特有用法用量字段，需要计算
     */
    @ApiModelProperty(value = "用药频次")
    private String medicationFrequency;

    @ApiModelProperty(value = "用药频次值，用于计算")
    private Double frequencyValue;

    @ApiModelProperty(value = "用药数量")
    private Double useQuantity;

    @ApiModelProperty(value = "用药数量单位")
    private String useQuantityUnit;

    @ApiModelProperty(value = "用药周期")
    private Double cycle;

    @ApiModelProperty(value = "用药周期单位")
    private String cycleUnit;

    @ApiModelProperty(value = "规格值")
    private Double specValue;

    @ApiModelProperty(value = "规格单位")
    private String specUnit;

    @ApiModelProperty(value = "用药方式：0 内服 1 外用")
    private Integer modeFlag;

    @ApiModelProperty(value = "用药频次备注")
    private String medicationFrequencyRemark;

    @ApiModelProperty(value = "用药数量备注")
    private String useQuantityUnitRemark;

    @ApiModelProperty(value = "用药方式备注")
    private String usageMethodRemark;

    @ApiModelProperty(value = "用药时间备注")
    private String usageTimeRemark;

    public String getMedicationFrequencyRemark() {
        if (StrUtil.isEmpty(medicationFrequencyRemark)) {
            return CharSequenceUtil.EMPTY;
        }
        return medicationFrequencyRemark;
    }

    public String getUseQuantityUnitRemark() {
        if (StrUtil.isEmpty(useQuantityUnitRemark)) {
            return CharSequenceUtil.EMPTY;
        }
        return useQuantityUnitRemark;
    }

    public String getUsageMethodRemark() {
        if (StrUtil.isEmpty(usageMethodRemark)) {
            return CharSequenceUtil.EMPTY;
        }
        return usageMethodRemark;
    }

    public String getUsageTimeRemark() {
        if (StrUtil.isEmpty(usageTimeRemark)) {
            return CharSequenceUtil.EMPTY;
        }
        return usageTimeRemark;
    }

    public Integer getModeFlag() {
        return PrescriptionConstant.useModeList.contains(mode) ? 1 : 0;
    }
}
