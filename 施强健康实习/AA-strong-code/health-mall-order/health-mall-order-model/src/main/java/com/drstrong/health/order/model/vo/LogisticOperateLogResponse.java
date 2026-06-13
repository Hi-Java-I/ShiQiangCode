package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName: LogisticOperateLogResponse
 * @Author:fant
 * @Description: 手动更新物流操作日志
 * @Date:Create in 20:12 2021/12/2
 * @version: v1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class LogisticOperateLogResponse extends OrderBaseVO implements Serializable {
    private static final long serialVersionUID = 3229013014753089321L;

    @ApiModelProperty("操作时间")
    private Date operateTime;
    @ApiModelProperty("操作人")
    private String operateName;
    @ApiModelProperty("操作内容")
    private String operateContent;
    @ApiModelProperty("操作状态")
    private String operateStatus;

}
