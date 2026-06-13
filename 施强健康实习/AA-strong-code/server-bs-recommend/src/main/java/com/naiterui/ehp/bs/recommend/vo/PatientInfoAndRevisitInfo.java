package com.naiterui.ehp.bs.recommend.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author Zan
 * @Create 2025/5/29 11:57
 * @ClassName: PatientInfoAndRevisitInfo
 * @Description : 治疗方案回显患者信息和复诊信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("治疗方案回显患者信息和复诊信息")
public class PatientInfoAndRevisitInfo {

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者性别，0女，1男，2未知")
    private Integer patientGender;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("上次复诊具体的开始日期")
    private LocalDateTime limitCureDate;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("预计下次进行复诊的日期")
    private LocalDateTime reserveDate;

    @ApiModelProperty("复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer reserveDateDetail;

    @ApiModelProperty("复诊类型：1上午，2下午")
    private Integer revisitType;

    @ApiModelProperty("复诊预约展示，true展示，false不展示（主要是单健康辅助方不展示）")
    @Builder.Default
    private Boolean followUpDisplay = Boolean.TRUE;

    @ApiModelProperty(value = "是否无需复诊，默认false")
    @Builder.Default
    private Boolean notNeedReserve = Boolean.FALSE;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生名称")
    private String doctorName;

}
