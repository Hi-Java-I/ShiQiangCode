package com.drstrong.health.common.request;

import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author chuangyin
 * @date 2025/12/8 15:57
 * @description 填写意图用药返回类
 */
@Data
public class IntentMedicationRequest {
    @ApiModelProperty("药品详情")
    private List<PrescriptionSkuVO> prescriptionSkuVOList;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "其它药品说明")
    private String otherText;

    @ApiModelProperty(value = "填写的卡片消息ID")
    private String msgId;

}
