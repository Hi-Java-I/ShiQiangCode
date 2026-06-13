package com.naiterui.ehp.bs.cms.modules.settlement.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/13 19:24
 */
@Data
@ApiModel(value = "OperateLogResponse", description = "操作日志响应体")
public class OperateLogResponse implements Serializable {
    private static final long serialVersionUID = 2239055174653637678L;
    @ApiModelProperty("操作时间")
    private Date operateTime;
    @ApiModelProperty("操作人")
    private String operateName;
    @ApiModelProperty("操作行为")
    private String operateContent;
    @ApiModelProperty("备注")
    private String remarks;
}
