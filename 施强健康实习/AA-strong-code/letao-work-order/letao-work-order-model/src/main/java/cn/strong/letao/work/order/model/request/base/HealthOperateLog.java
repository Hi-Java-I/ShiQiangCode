package cn.strong.letao.work.order.model.request.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 工单内容
 */
@Data
public class HealthOperateLog implements Serializable {
    @ApiModelProperty("操作时间")
    private Date operateTime;

    @ApiModelProperty("需处理人名称(流转对象)")
    private String processorName;

    @ApiModelProperty("操作行为")
    private Integer operateAction;

    @ApiModelProperty("详情")
    private String detail;

    @ApiModelProperty("操作账号")
    private String operateAccount;
}
