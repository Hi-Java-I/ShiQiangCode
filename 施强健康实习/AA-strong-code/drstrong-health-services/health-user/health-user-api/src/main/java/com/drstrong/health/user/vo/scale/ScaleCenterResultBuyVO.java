package com.drstrong.health.user.vo.scale;

import com.drstrong.health.common.vo.prescription.SimpleAdvanceMedicalRecordInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/21 15:39
 * @ClassName: ScaleCenterResultBuyVO
 * @Description : 量表测评结果购买信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterResultBuyVO {

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    @ApiModelProperty("患者名称")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者性别，0-女 1-男 2-未知")
    private Integer patientGender;

    @ApiModelProperty("购买药品信息")
    private List<SimpleAdvanceMedicalRecordInfoVO.MedicineDetailVO> buyMedicineDetailVOList;

    @ApiModelProperty("申请时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;
}
