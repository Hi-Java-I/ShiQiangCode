package com.naiterui.ehp.bs.cms.modules.doctorhelper.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * @author zzw
 */
@ApiModel("辅助账号注册实体")
@Data
public class DoctorHelperDTO implements Serializable {


    private static final long serialVersionUID = -453054417009414765L;

    @ApiModelProperty(value = "辅助账号id")
    private Long id;

    @ApiModelProperty(value = "手机")
    @NotBlank(message = "手机号码不能为空")
    private String phone;

    @ApiModelProperty(value = "密码")
    @NotBlank(message = "密码不能为空")
    private String password;

    @ApiModelProperty(value = "姓名")
    @NotBlank(message = "姓名不能为空")
    @Pattern(regexp = "^[\\u4E00-\\u9FA5A-Za-z0-9]+$", message = "辅助账号姓名不能包含特殊字符")
    @Length(max = 15, message = "辅助账号长度不能超过15")
    private String realName;

    @ApiModelProperty(value = "辅助账号用户中心id")
    private Long doctorHelperUcId;

}
