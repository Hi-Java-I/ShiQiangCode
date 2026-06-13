package com.naiterui.ehp.bs.recommend.vo.prescription.offline;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 医助端线下临观处方详情
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class PresOfflineSimpleVO {

    /**
     * 用药周期
     */
    @ApiModelProperty(value = "用药周期",required = true)
    private Integer medicineCycle;

    /**
     * 线下处方id
     */
    @ApiModelProperty(value = "线下处方id",required = true)
    private Long prescriptionId;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id",required = true)
    private Long patientId;

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    private Long doctorId;

    /**
     * 线下处方笺编号
     */
    @ApiModelProperty(value = "线下处方笺编号",required = true)
    private String serialNumber;

    /**
     * 购药时间
     */
    @ApiModelProperty(value = "购药时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date purchaseTime;

    /**
     * 提交时间
     */
    @ApiModelProperty(value = "提交时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

}
