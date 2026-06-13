package com.drstrong.health.cure.vo.consult;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.cure.dto.ef.ConsultEvaluationDTO;
import com.drstrong.health.cure.enums.EvaluationStatusEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

/**
 * @author lx
 * @date 2022/4/2 10:33
 */
@Data
@ApiModel
public class ConsultEvaluationVO {

    @ApiModelProperty("问诊id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("问诊类型：问诊类型：0图文问诊、1音视频问诊")
    private Integer consultType;

    @ApiModelProperty(value = "群组id")
    private String groupId;

    @ApiModelProperty("问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊")
    private Integer consultStatus;

    @ApiModelProperty("是否有通话记录,0-没有 1-有")
    private Integer isCallRecord;

    @Fen2Yuan
    @ApiModelProperty(notes = "价格，单位元")
    private Integer price;

    @ApiModelProperty(notes = "价格，拼接字符串")
    private String priceString;

    @ApiModelProperty("开始时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date startTime;

    @ApiModelProperty("结束时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date endTime;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("支付状态，0：无，1:待支付，2:已支付，3：支付失败，4:支付中 5：订单已关闭 6：退款")
    private Integer payStatus;


    @ApiModelProperty("评价id")
    private Long evaluationId;

    @ApiModelProperty("分值")
    private BigDecimal score;

    @ApiModelProperty("评价状态：0待评价，1已评价")
    private Integer evaluateStatus;

    @ApiModelProperty("互联网医院")
    private String hospital;

    @ApiModelProperty("评价状态详情")
    private String allStatus;

    @ApiModelProperty("评价时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date evaluateTime;

    @ApiModelProperty("患者就诊人信息响应体")
    private PatientProfileCommonVO patientProfileCommonVO;

    public void setAllStatusByEfEvaluationDTO(ConsultEvaluationDTO consultEvaluationDTO){
        consultEvaluationDTO = Optional.ofNullable(consultEvaluationDTO).orElse(new ConsultEvaluationDTO());
        this.setEvaluateTime(consultEvaluationDTO.getEvaluateTime());
        this.setAllStatus(EvaluationStatusEnum.getDesBy(consultEvaluationDTO.getAuditStatus()));
        if(YesNoEnum.isYes(consultEvaluationDTO.getChosenStatus()) && EvaluationStatusEnum.isPass(consultEvaluationDTO.getAuditStatus())){
            this.setAllStatus(EvaluationStatusEnum.SELECT.getDes());
        }
    }

}
