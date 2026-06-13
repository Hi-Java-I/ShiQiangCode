package com.drstrong.health.common.request.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/8/19 20:20
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医患诊疗费配置入参")
public class DoctorConsultationFeeConfigRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "医生ucId不能为空")
    private Long ucDoctorId;

    @NotNull(message = "患者ucId不能为空")
    private Long ucPatientId;

    @NotNull(message = "问诊费不能为空")
    @Min(value = 0, message = "问诊费不能小于0")
    @ApiModelProperty("问诊费,单位：分")
    private Long consultationFee;

    @ApiModelProperty("操作人ucId")
    private Long operatorId;
}
