package com.drstrong.health.common.response.doctorassistant;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/11/13 10:08
 * @ClassName: ConsultReservationBacklogInfoVO
 * @Description : 医生工作台【电话咨询/视频咨询】待办信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生工作台【电话咨询/视频咨询】待办信息")
public class ConsultReservationBacklogInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人头像")
    private String patientHeadUrl;

    @ApiModelProperty("就诊人姓名")
    private String patientName;

    @ApiModelProperty("就诊人性别，0女，1男，2未知")
    private Integer patientGender;

    @ApiModelProperty("就诊人年龄")
    private Integer patientAge;

    @ApiModelProperty("关联电话咨询/视频咨询 问诊ID")
    private String consultId;

    @ApiModelProperty("关联电话咨询/视频咨询状态")
    private Integer consultReservationStatus;

    @ApiModelProperty("关联服务价格，单位：分")
    private Long servicePrice;

    @ApiModelProperty("关联服务时间，单位：毫秒")
    private Long serviceTime;

    @ApiModelProperty("期望通话开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expectedStartTime;

    @ApiModelProperty("期望通话结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expectedEndTime;

    @ApiModelProperty("确认通话时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date confirmTime;

    @ApiModelProperty("病情咨询内容")
    private String description;

    @ApiModelProperty("电话咨询/视频咨询待办创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty("电话咨询/视频咨询待办失效时间")
    private Long expiredSeconds;

    @ApiModelProperty("电话咨询/视频咨询剩余时间")
    private Long remainingDuration;
}
