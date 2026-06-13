package com.drstrong.health.common.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 病情描述
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-10-31
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicalConditionDescriptionDTO implements Serializable {

    @ApiModelProperty("医生账户中心Id,为0表示全局默认")
    private Long ucDoctorId;

    @ApiModelProperty("患者账户中心Id,为0表示全局默认")
    private Long ucPatientId;

    @ApiModelProperty("业务类型")
    private Integer businessType;

    @ApiModelProperty("业务ID")
    private Long businessId;

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("检查单ID")
    private Long checklistId;

    @ApiModelProperty("描述内容")
    private String description;

    @ApiModelProperty("提醒次数")
    private Integer reminderCount;

    @ApiModelProperty("检查单图片")
    private List<FileDTO> urlList;

    @ApiModelProperty("提交时间")
    private Date addTime;

    @ApiModelProperty("提交状态 0：未提交 1已提交")
    private Integer addState;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("修改人")
    private Long changedBy;

}
