package com.drstrong.health.cure.vo.servicepack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author xialiang
 * @Description
 * @date Created in 9:28 2021/9/11
 */
@Data
@ApiModel
public class CureServiceOrderPayInfoVO {
    @ApiModelProperty(value = "医生userId")
    private Long ucDoctorId;
    @ApiModelProperty(value = "服务包id")
    private Long packId;
    @ApiModelProperty(value = "服务包价格")
    private Integer price;

    private String token;
    private String ip;
    Integer origin;
    Long ucPatientId;

}
