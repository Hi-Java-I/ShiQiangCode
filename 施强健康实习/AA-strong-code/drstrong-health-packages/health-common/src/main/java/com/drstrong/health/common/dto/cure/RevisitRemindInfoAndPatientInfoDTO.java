package com.drstrong.health.common.dto.cure;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/5/30 9:22
 * @ClassName: RevisitRemindInfoAndPatientInfoDTO
 * @Description : 复诊提醒相关数据信息
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RevisitRemindInfoAndPatientInfoDTO {

    @ApiModelProperty("处方SN")
    private String prescriptionSn;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者性别, 0女，1男，2未知")
    private Integer patientGender;

    @ApiModelProperty("患者是否完善信息or实名认证")
    private Boolean patientInfoFlag;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊日期")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "是否无需复诊，默认false")
    private Boolean notNeedReserve = Boolean.FALSE;

    @ApiModelProperty(value = "确认同意 不同意时需要传其他字段设置意向复诊时间的字段")
    private Boolean confirmed;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("复诊预约展示，true展示，false不展示（主要是单健康辅助方不展示）")
    private Boolean followUpDisplay;
}
