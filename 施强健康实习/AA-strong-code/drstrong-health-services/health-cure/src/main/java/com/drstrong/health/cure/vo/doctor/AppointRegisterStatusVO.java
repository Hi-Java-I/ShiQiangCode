package com.drstrong.health.cure.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author: wuheng
 * @decription:  预约状态查询结果
 * @date: 2024/12/6 15:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppointRegisterStatusVO implements Serializable {


    private static final long serialVersionUID = 8872598978592515448L;

    @ApiModelProperty("预约记录id")
    private String appointmentRecordId;
    @ApiModelProperty("预约凭证号")
    private String appointmentTicketNumber;
    @ApiModelProperty("门诊就诊时间")
    private String visitTime;
    @ApiModelProperty("门诊就诊地点")
    private String visitLocation;
    @ApiModelProperty("预约状态")
    private String appointmentState;
}
