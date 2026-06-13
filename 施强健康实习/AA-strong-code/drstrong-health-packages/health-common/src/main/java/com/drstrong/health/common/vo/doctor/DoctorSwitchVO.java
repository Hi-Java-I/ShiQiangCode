package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zzw
 * @since 2024/10/12
 */
@Data
public class DoctorSwitchVO implements Serializable {

    @ApiModelProperty("收入提醒开关")
    private Integer incomeReminderSwitch;

}
