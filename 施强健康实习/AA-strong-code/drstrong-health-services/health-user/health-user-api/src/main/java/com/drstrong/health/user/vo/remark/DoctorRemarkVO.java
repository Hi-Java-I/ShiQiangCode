package com.drstrong.health.user.vo.remark;

import cn.hutool.core.date.DateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author zhangziyan
 * @since 2024/8/12 11:44
 */
@ApiModel(value = "医生备注VO")
@Data
public class DoctorRemarkVO {

    @ApiModelProperty("备注内容")
    private String beRemarkContent;

    @ApiModelProperty("被备注人id")
    private Long beRemarkId;

    @ApiModelProperty("被备注内容类别：1-名称，2-其他，3-协同备注名称")
    private Integer beRemarkType;

    @ApiModelProperty("被备注人用户中心id")
    private Long beRemarkUcUserId;

    @ApiModelProperty("扩展字段，医助给医生备注时，为医助用户中心id")
    private Long businessId;

    @ApiModelProperty("备注人角色")
    private String remarkRole;

    @ApiModelProperty("备注人名称")
    private String remarkName;

    @ApiModelProperty("修改时间")
    private Date changedAt;
}
