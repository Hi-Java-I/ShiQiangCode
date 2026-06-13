package com.drstrong.health.cure.vo.consult;

import com.drstrong.health.cure.vo.patient.CurePatientVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@ApiModel()
@ToString(callSuper = true)
public class CureConsultListVO extends CureConsultVO{

    @ApiModelProperty("患者")
    private CurePatientVO patient;

    @ApiModelProperty("问诊订单号")
    private String orderNo;

    @ApiModelProperty("评价状态 0 待评价 1 已评价")
    private Integer evaluateStatus;

    @ApiModelProperty("评价id")
    private Long evaluationId;

    @ApiModelProperty("0患者发起、1医生发起、2医助发起")
    private Integer creatorType;

    @ApiModelProperty("确认状态")
    private Integer confirmStatus;

    @ApiModelProperty("通话状态")
    private Integer performStatus;

    @ApiModelProperty("期望开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expectedEndTime;

    @ApiModelProperty("期望结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date confirmTime;

}
