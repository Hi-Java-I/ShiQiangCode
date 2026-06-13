package com.naiterui.ehp.bs.emr.dto;


import com.drstrong.health.common.dto.FileDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * @author zws
 * 检查单图片
 */
@Data
@Accessors(chain = true)
public class PictureChecklistSendDTO {

    @ApiModelProperty("检查单id")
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

    @ApiModelProperty("是否临观检查单 0否 1是")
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
}

