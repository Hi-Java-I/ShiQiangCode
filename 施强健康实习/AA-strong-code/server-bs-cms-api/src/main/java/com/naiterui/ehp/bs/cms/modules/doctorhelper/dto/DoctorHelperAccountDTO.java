package com.naiterui.ehp.bs.cms.modules.doctorhelper.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zzw
 */
@ApiModel("辅助账号")
@Data
public class DoctorHelperAccountDTO implements Serializable {

    @ApiModelProperty(value = "手机")
    @NotBlank(message = "手机号码不能为空")
    private String phone;


    @ApiModelProperty(value = "辅助账号状态")
    @NotNull(message = "账号状态不能为空")
    @Max(value = 1, message = "状态不正确")
    @Min(value = 0, message = "状态不正确")
    private Integer accountStatus;

}
