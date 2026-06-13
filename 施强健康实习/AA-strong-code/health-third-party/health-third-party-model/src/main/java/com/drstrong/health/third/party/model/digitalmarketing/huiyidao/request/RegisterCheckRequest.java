package com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @Author Zan
 * @Create 2025/3/26 9:41
 * @ClassName: RegisterCheckRequest
 * @Description : 用户注册结果查询请求类
 */
@Data
@ApiModel("用户注册结果查询请求类")
public class RegisterCheckRequest {

    @ApiModelProperty(value = "姓名")
    @NotEmpty(message = "userName不能为空")
    private String userName;

    @ApiModelProperty(value = "身份证号")
    @NotEmpty(message = "idCardNo不能为空")
    private String idCardNo;

    @ApiModelProperty(value = "时间戳字符串（毫秒）")
    @NotEmpty(message = "timeStamp不能为空")
    private String timeStamp;
}
