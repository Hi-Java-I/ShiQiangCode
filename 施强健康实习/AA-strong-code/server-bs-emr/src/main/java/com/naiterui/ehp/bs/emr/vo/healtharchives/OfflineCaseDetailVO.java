package com.naiterui.ehp.bs.emr.vo.healtharchives;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.utils.JacksonUtils;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * @author zkp
 */
@ApiModel(value = "OfflineCaseDetailVO", description = "线下病历详情 VO")
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OfflineCaseDetailVO extends OfflineCaseVO implements Serializable {

    @ApiModelProperty(value = "诊断列表")
    private List<DiagnosisDTO> diagnosisList;

    @ApiModelProperty(value = "病情描述")
    private String description;


    @ApiModelProperty(value = "病历图片")
    private List<String> imgUrls;

    @ApiModelProperty("病历图片id")
    private List<PatientDisease.FileVO> imgUrlList;


    @ApiModelProperty(value = "检查单")
    private List<String> checkList;

    @ApiModelProperty("检查单文件id")
    private List<PatientDisease.FileVO> checklistFileList;

    @ApiModelProperty(value = "是否可编辑 1-是 0-否")
    private Integer audit;

    @ApiModelProperty("图片量表发送记录id")
    private Long surveySendId;

    @ApiModelProperty("图片量表")
    private List<PatientDisease.FileVO> surveySendAnswerList;

    /**
     * 兼容以前的患者上传的线下病历权限，默认都可见
     */
    public void dealPermission() {
        if (Objects.isNull(this.getDoctorPermission())) {
            this.setDoctorPermission(1);
        }
        if (Objects.isNull(this.getPatientPermission())) {
            this.setPatientPermission(1);
        }
        if (Objects.isNull(this.getAssistPermission())) {
            this.setAssistPermission(1);
        }
        if (Objects.isNull(this.getDoctorAssistantPermission())) {
            this.setDoctorAssistantPermission(1);
        }
    }

    @Override
    public String toString() {
        return JacksonUtils.toJsonString(this);
    }
}
