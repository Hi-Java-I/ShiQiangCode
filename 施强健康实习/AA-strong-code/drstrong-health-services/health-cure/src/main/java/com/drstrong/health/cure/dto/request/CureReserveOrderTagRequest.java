package com.drstrong.health.cure.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
public class CureReserveOrderTagRequest {

    private static final long serialVersionUID = 1L;

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_PAGE_SIZE = 999;

    /**
     * 患者ucid
     */
    @ApiModelProperty("患者ucid")
    private Long ucPatientId;

    /**
     * 患者ucid
     */
    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;



    /**
     * 预约日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("预约日期开始时间")
    private Date reserveDateMin;

    /**
     * 预约日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("预约日期结束时间")
    private Date reserveDateMax;
    /**
     * 医生ucid
     */
    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;
    /**
     * true：开方/补充诊疗  false: 日程表
     */
    @ApiModelProperty("true：开方/补充诊疗  false: 日程表")
    private Boolean prescribe;


}
