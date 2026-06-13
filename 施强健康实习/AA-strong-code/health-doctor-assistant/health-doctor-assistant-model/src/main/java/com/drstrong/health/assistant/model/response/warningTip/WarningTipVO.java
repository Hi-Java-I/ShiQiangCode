package com.drstrong.health.assistant.model.response.warningTip;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liping
 * @version 1.0
 * @title WarningTipPageVO
 * @description
 * @create 2023/11/23
 */
@Data
@ApiModel("预警VO类")
public class WarningTipVO implements Serializable  {

    private static final long serialVersionUID = -8879219761956571068L;

    @ApiModelProperty("预警类型：1-超2小时工单未分配，2-超3次工单未处理")
    private Integer warningType;

    @ApiModelProperty("预警创建时间")
    private Date warningTime;

    @ApiModelProperty("预警关联业务id")
    private Long warningBusinessId;

    @ApiModelProperty("预警头部内容")
    private String warningHeader;

    @ApiModelProperty("预警内容")
    private String warningContent;

}
