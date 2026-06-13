package com.drstrong.health.common.request.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Set;

/**
 * @Author Zan
 * @Create 2025/1/3 11:04
 * @ClassName: CureChargeFeeRequest
 * @Description : 医生对患者的诊费入参
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("问诊费查询 入参")
public class CureChargeFeeRequest {

    @ApiModelProperty("医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生IDs")
    private Set<Long> ucDoctorIds;

    @ApiModelProperty("患者Ids")
    private Set<Long> ucPatientIds;

    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ApiModelProperty("配置启用状态")
    private Integer configStatus;

    @ApiModelProperty("服务类型 0图文咨询 2电话咨询")
    private Integer serviceType;
}
