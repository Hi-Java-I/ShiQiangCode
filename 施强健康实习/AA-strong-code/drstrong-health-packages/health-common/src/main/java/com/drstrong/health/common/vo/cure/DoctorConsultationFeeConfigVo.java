package com.drstrong.health.common.vo.cure;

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
 * @date 2025/8/19 17:50
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生问诊费配置管理 响应值")
public class DoctorConsultationFeeConfigVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("默认问诊费,单位：分")
    private Long defaultConsultationFee;

    @ApiModelProperty("患者问诊费，单位：分")
    private Long patientConsultationFee;

    @ApiModelProperty("状态(0-未启用,1-启用)")
    private Integer configStatus;

    @ApiModelProperty("服务类型：0-图文问诊，2-电话问诊")
    private Integer serviceType;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;


}
