package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author Mars
 * @date 2023/9/15 19:55
 */
@ApiModel("提醒列表信息对象")
@Data
public class ReminderDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("提醒人id，多人以逗号隔开")
    private String remindUserIds;

    @ApiModelProperty("提醒内容")
    private String remindContent;

    @ApiModelProperty("提醒时间")
    private LocalDateTime remindTime;

    @ApiModelProperty("提醒类型：0-消息通知")
    private Integer remindType;

    @ApiModelProperty("扩展信息")
    private String extraInfo;

    @ApiModelProperty("根机构ID")
    private Long orgRootId;

}
