package com.drstrong.health.cure.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author xushaohua
 * @since 2022/6/29
 */
@Data
public class CureReserveUpdateRequest {

    @ApiModelProperty(value = "医生id 医生处理时必传")
    private Long ucDoctorId;

    @ApiModelProperty(value = "销售erpId 销售处理时必传")
    private String erpId;

    @ApiModelProperty(value = "线下预约挂号id", required = true)
    private Long reserveId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改后的预约时间", required = true)
    @NotNull(message = "修改后的预约时间不能为空")
    private Date reserveDate;

}
