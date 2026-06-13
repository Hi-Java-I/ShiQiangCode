package com.drstrong.health.common.response.cure;

import com.drstrong.health.common.dto.cure.HospitalCardInfoDTO;
import com.drstrong.health.common.dto.cure.HospitalPatientInfoDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/20 15:15
 */
@Data
public class HospitalPatientInfoResult {
    @ApiModelProperty(value = "医院患者信息")
    private HospitalPatientInfoDTO patientInfo;
    @ApiModelProperty(value = "就诊卡信息")
    private List<HospitalCardInfoDTO> cardInfo;
    @ApiModelProperty(value = "返回信息")
    private HospitalResult result;
}
