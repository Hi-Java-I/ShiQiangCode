package com.naiterui.ehp.bs.doctor.vo.survey;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <pre>
 * 随访计划列表条件信息
 */
@Data
public class GaugeQueryVO implements Serializable {
    private static final long serialVersionUID = 5300097952805417044L;
    @NotNull
    @ApiModelProperty(value = "医生ID不能为空" ,required = true)
    private Long doctorId;
    @NotNull
    @ApiModelProperty(value = "患者用户中心ID不能为空",required = true)
    private Long patientId;
    @ApiModelProperty(value = "处方Id")
    private Long recomId;
    @ApiModelProperty(value = "处方类型：0-线上，1-线下")
    private Integer onLine;
}
