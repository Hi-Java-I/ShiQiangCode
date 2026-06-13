package com.naiterui.ehp.bs.recommend.dto.im;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2024/8/30 10:52
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("联合处方 IM 消息")
public class SendPrescriptionInvalidMsgDTO implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("患者 id")
    private Long patientId;

    @ApiModelProperty("uc患者 id")
    private Long ucPatientId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("uc医生id")
    private Long ucDoctorId;

    @ApiModelProperty("医生名称")
    private String doctorName;

    @ApiModelProperty("联合处方编号")
    private String parentPrescriptionSn;

    @ApiModelProperty("联合处方时,子处方实例的集合")
    private Map<Integer, Set<Long>> prescriptionTypeRecommendIdsMap;
}
