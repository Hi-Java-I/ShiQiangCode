package com.drstrong.health.cure.vo.consult;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ConsultDoctorStatisticsDetailVO {

    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty(value = "问诊id")
    private Long consultId;

    @ApiModelProperty(value = "医患群id")
    private String groupId;

    @ApiModelProperty(value = "问诊状态：2已完成、34已取消")
    private Integer consultStatus;

    @ApiModelProperty(value = "问诊来源：0在线问诊 1预约挂号 6是医生主动续方，7是患者申请续方")
    private Integer consultSource;

    @ApiModelProperty(value = "医生用户中心id")
    private Long doctorId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long patientId;

    @ApiModelProperty(value = "患者id")
    private Long oldPatientId;

    @Fen2Yuan
    @ApiModelProperty(value = "诊费，单位元")
    private Integer price;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "问诊创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "问诊创建时间yyyy-MM")
    private String createdAtStr;

    @ApiModelProperty(value = "问诊开始时间")
    private Date startTime;

    @ApiModelProperty(value = "问诊结束时间")
    private Date endTime;


}
