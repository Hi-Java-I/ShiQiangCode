package com.drstrong.health.common.request.bd;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author liuyi
 */
@Data
public class BdUserRemarkUpdateRequest {

    @ApiModelProperty("备注人id(如果是协同备注 remarkId=0)")
    private Long remarkId;

    @ApiModelProperty("备注人用户中心id(如果是协同备注 remarkUserId=0)")
    private Long remarkUserId;

    @ApiModelProperty("备注人类别 1:BD 2:健管")
    private Integer remarkUserType;

    @ApiModelProperty("备注对象id")
    private Long beRemarkId;

    @ApiModelProperty("备注对象用户中心id")
    private Long beRemarkUserId;

    @ApiModelProperty("备注对象类别 1:患者 2:医生")
    private Integer beRemarkUserType;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("协同备注")
    private String synergyRemark;

    @ApiModelProperty("医生用户中心id")
    private Long businessId;

    @ApiModelProperty("备注人角色")
    private String remarkRole;

    @ApiModelProperty("备注人名称")
    private String remarkName;

    @ApiModelProperty("修改时间")
    private Date changedAt;
}
