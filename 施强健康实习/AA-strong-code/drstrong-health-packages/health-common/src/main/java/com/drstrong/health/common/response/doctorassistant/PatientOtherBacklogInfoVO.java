package com.drstrong.health.common.response.doctorassistant;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description PatientOtherBacklogInfoVO
 * @since 2025/8/1
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者工作台【其他】待办信息")
public class PatientOtherBacklogInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("待办ID")
    private Long backlogId;

    @ApiModelProperty("待办类型")
    private Integer businessType;

    @ApiModelProperty("待办业务ID")
    private String businessId;

    @ApiModelProperty("待办状态(0:待处理,1:已处理,2:失效)")
    private Integer backlogStatus;

    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("医生头像")
    private String doctorHeadUrl;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("待办标题")
    private String backlogTitle;

    @ApiModelProperty("待办内容")
    private String backlogContent;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("待办创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;

    @ApiModelProperty("待办完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime completeTime;

    @ApiModelProperty("待办失效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime expiredTime;
}
