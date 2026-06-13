package cn.strong.letao.work.order.model.request.task;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.model.dto.RemindersDTO;
import cn.strong.letao.work.order.model.dto.RepeatEventDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @author szz
 * @date 2023/5/31 17:40
 */
@ApiModel("个人日程创建事件请求")
@Data
public class PersonScheduledCreateEventReq {

    @NotBlank(message = "个人日程标题不能为空")
    @ApiModelProperty(value = "个人日程标题")
    private String title;

    @ApiModelProperty(value = "任务类型")
    private Integer type;

    @ApiModelProperty(value = "任务子类型")
    private Integer subType;

    @ApiModelProperty(value = "任务等级，10:低;20:中;30:高;")
    private Integer priority;

    @NotNull(message = "开始时间不能为空")
    @ApiModelProperty(value = "任务开始时间，格式：yyyy-MM-dd hh:mm:ss")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @ApiModelProperty(value = "任务超时时间，格式：yyyy-MM-dd hh:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty(value = "任务备注")
    private String remark;

    @ApiModelProperty("扩展信息")
    private ExtraInfoDTO extra;

    @ApiModelProperty(value = "任务事件枚举值", hidden = true)
    private TaskEventEnum taskEventEnum;

    @ApiModelProperty(value = "任务状态")
    private Integer state;

    @ApiModelProperty(value = "重复事件对象")
    private RepeatEventDTO repeatEvent;

    @ApiModelProperty(value = "提醒信息对象")
    private RemindersDTO reminders;

    @NotNull(message = "个人日程分组不能为空")
    @ApiModelProperty(value = "个人日程分组id", required = true)
    private Long personScheduleGroupId;

}
