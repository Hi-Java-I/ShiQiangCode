package com.drstrong.health.cure.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author: wuheng
 * @decription:  预约号源
 * @date: 2024/12/6 15:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DoctorNumberSourceVO implements Serializable {

    private static final long serialVersionUID = -2347720561331820474L;

    @ApiModelProperty("号源id")
    private String numberSourceId;
    @ApiModelProperty("挂号序号")
    private String registrationNumber;
    @ApiModelProperty("就诊时间：号源预计的时间")
    private String visitTime;
    @ApiModelProperty("就诊时间段：号源预计的就诊时间段")
    private String visitTimeSlot;
}
