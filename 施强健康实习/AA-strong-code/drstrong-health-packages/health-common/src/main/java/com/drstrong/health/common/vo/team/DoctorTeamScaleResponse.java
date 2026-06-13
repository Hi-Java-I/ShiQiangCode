package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel("医生团队数据-问卷收集明细列表")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamScaleResponse {

    @ApiModelProperty(value = "问卷id")
    private Long activityProjectScaleRecordId;

    @ApiModelProperty(value = "业务ID")
    private String businessId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者ucId")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生头像")
    private String doctorHeadImg;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者真实姓名")
    private String patientName;

    @ApiModelProperty(value = "患者昵称")
    private String nickName;

    @ApiModelProperty(value = "展示的 患者姓名")
    private String formatPatientName;

    @ApiModelProperty(value = "发送时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date sendTime;

    @ApiModelProperty("问卷名称")
    private String scaleName;

    @ApiModelProperty(value = "问卷详情url")
    private String scaleDetailUrl;

}
