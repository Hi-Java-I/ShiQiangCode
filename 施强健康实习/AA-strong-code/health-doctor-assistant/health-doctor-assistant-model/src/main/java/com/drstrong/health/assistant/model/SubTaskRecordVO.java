package com.drstrong.health.assistant.model;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.assistant.enums.SubTaskStatusEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description SubTaskRecordVO
 * @since 2024/11/14
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("子待办信息(目前只针对复诊提醒工单)")
public class SubTaskRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("子工单ID")
    private Long id;

    @ApiModelProperty("工单Id")
    private Long workOrderId;

    @ApiModelProperty("工单类型")
    private Integer businessType;

    @ApiModelProperty("工单类型名称")
    private String businessTypeName;

    @ApiModelProperty("子工单类型")
    private Integer followBusinessType;

    @ApiModelProperty("子工单类型名称")
    private String followBusinessName;

    @ApiModelProperty("子待办状态")
    private Integer status;

    @ApiModelProperty("子待办状态名称")
    private String statusName;

    @ApiModelProperty("操作人")
    private Long operatorId;

    @ApiModelProperty("操作人名称")
    private String operatorName;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String ucPatientName;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String ucDoctorName;

    @ApiModelProperty("子待办创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ApiModelProperty("子待办处理时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dealTime;

    @ApiModelProperty("子待办过期时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty("子待办完成时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @ApiModelProperty("子待办失效时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime failureTime;

//    @ApiModelProperty("医院名称")
//    private String hospitalFollowName = "杭州桐庐施强互联网医院";
//
//    @ApiModelProperty("医院图片")
//    private String hospitalFollowUrl = "https://file.drstrong.cn/frontend/hospital-zj/strong.png";

    public LocalDateTime getCompleteTime() {
        if (ObjectUtil.equals(SubTaskStatusEnum.FINISHED_STR.getCode(), status)) {
            return completeTime;
        } else {
            return null;
        }
    }

    public LocalDateTime getFailureTime() {
        if (ObjectUtil.equals(SubTaskStatusEnum.NO_EFFECT_STR.getCode(), status)) {
            return failureTime;
        } else {
            return null;
        }
    }

}
