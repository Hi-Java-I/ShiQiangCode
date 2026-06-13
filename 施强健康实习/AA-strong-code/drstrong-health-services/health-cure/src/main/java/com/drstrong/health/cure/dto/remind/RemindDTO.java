package com.drstrong.health.cure.dto.remind;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author lx
 * @date 2022/4/14 17:03
 */
@Data
public class RemindDTO {

    @ApiModelProperty("来源id，触发提醒的业务id，可无")
    private Long sourceId;

    @ApiModelProperty("医生id")
    @NotNull(message = "医生id不能为空")
    private Long doctorId;

    @ApiModelProperty("医生uc_id")
    private Long ucDoctorId;

    @ApiModelProperty("患者id")
    @NotNull(message = "患者id不能为空")
    private Long patientId;

    @ApiModelProperty("提醒时间,格式yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "提醒时间不能为空")
    private Date remindTime;
}
