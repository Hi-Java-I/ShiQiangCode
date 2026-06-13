package com.naiterui.ehp.bs.cms.modules.followup.controller.dto;

import com.drstrong.health.common.dto.FileDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author zws
 * 检查单图片
 */
@Data
@Accessors(chain = true)
public class PictureChecklistSendDTO {

    @ApiModelProperty("发送Id")
    private Long id;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("推荐处方id")
    private Long recomId;

    @ApiModelProperty("填写时间")
    private Date writingAt;

    @ApiModelProperty("发送人")
    private String sendName;

    @ApiModelProperty("医助随访计划id")
    private Long adPlanId;

    @ApiModelProperty("子随访ID")
    private Long followUpPlanFlowId;

    @ApiModelProperty("是否临观量表 0否 1是")
    private Integer activityFlag;

    @ApiModelProperty("处方类型 0线上 1线下")
    private Integer onLine;

    @ApiModelProperty("1-医助推送，2-病历，3-BD推送，4-医生推送，5-系统推送")
    private Integer source;

    @ApiModelProperty("检查单图片")
    private List<String> pictureUrlList;

    @ApiModelProperty("检查单图片文件")
    private List<FileDTO> pictureFileList;

    @ApiModelProperty("处方编号")
    private String serialNumber;

    public PictureChecklistSendDTO(Long id, Long adPlanId) {
        this.id = id;
        if (Objects.isNull(id)) {
            this.writingAt = new Date();
        }
        this.adPlanId = adPlanId;
    }
}

