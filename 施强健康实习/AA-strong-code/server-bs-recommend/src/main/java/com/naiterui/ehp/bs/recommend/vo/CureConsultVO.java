package com.naiterui.ehp.bs.recommend.vo;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel
public class CureConsultVO {

    private Long consultId;

    private Integer consultType;

    private String groupId;

    private Integer consultStatus;

    private BigDecimal price;

    private Integer free;

    private Date consultCreateTime;

    private CureDoctorVO doctor;


    private Integer consultOrderStatus;
}
