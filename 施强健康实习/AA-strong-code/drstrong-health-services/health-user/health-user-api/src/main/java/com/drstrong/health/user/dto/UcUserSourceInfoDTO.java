package com.drstrong.health.user.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel("用户来源信息请求类")
public class UcUserSourceInfoDTO implements Serializable {
    private static final long serialVersionUID = 1683617218900133929L;

    @ApiModelProperty("微信授权码")
    private String code;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "来源标记 0 未知 1 解螺旋 2 公众号 3 他人代付 4 自主注册", required = true)
    private Integer source;

    @ApiModelProperty("微信场景值")
    private String wechatScene;

    @ApiModelProperty("用户微信unionId")
    private String unionId;

    @ApiModelProperty("备注")
    private String remarks;

    @ApiModelProperty("受邀请者用户类型 1 患者 2 医生 3医助 4销售")
    private Integer inviteeAccountType;

    @ApiModelProperty("邀请者用户类型 1 患者 2 医生 3医助 4销售")
    private Integer inviterAccountType;

    @ApiModelProperty("邀请者ID")
    private Long inviteeId;

    @ApiModelProperty("邀请者ID")
    private Long inviterId;

    @ApiModelProperty("是否不绑定")
    private Boolean unBound;

    @ApiModelProperty(value = "项目id")
    private Long projectId;

    @ApiModelProperty(value = "机构id")
    private Long orgId;

    @ApiModelProperty(value = "联合处方编号")
    private String prescriptionSn;
}
