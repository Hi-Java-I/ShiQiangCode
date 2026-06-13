package com.naiterui.ehp.bs.emr.vo;

import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.emr.dto.ShareDiseaseCaseItemDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author lx
 * @date 2023/3/23 10:12
 */
@Data
@ApiModel(value = "ShareDiseaseCaseVO", description = "分享病例VO")
public class ShareDiseaseCaseVO {

    @ApiModelProperty(value = "分享病例id")
    private Long id;

    @ApiModelProperty(value = "描述")
    private String caseDesc;

    @ApiModelProperty(value = "名称")
    private String caseName;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者环信id")
    private String emPatientId;

    @ApiModelProperty(value = "明细项")
    private List<ShareDiseaseCaseItemDTO> items;

    public String getEmPatientId() {
        return UserUtil.EM_PATIENT_PREFIX + ucPatientId;
    }
}
