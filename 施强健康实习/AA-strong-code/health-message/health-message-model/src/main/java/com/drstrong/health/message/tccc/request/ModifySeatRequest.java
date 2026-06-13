package com.drstrong.health.message.tccc.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author lx
 * @date 2023/2/8 9:38
 */
@Data
@ApiModel("ModifySeatRequest")
public class ModifySeatRequest {

    @NotBlank(message = "邮箱不能为空")
    @ApiModelProperty(value = "邮箱", required = true)
    private String email;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("昵称")
    private String nick;

    @ApiModelProperty("手机")
    private String phone;

    @ApiModelProperty("是否开启手机外呼开关")
    private Boolean useMobileCallOut;

    @ApiModelProperty("手机接听模式 0 - 关闭 | 1 - 仅离线 | 2 - 始终")
    private Integer useMobileAccept;

    @ApiModelProperty("绑定技能组ID列表")
    private Long[] SkillGroupIds;

}
