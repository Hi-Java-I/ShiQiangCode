package cn.strong.letao.work.order.model.request.task;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.model.dto.DelayTaskDTO;
import cn.strong.letao.work.order.model.dto.ReminderDTO;
import cn.strong.letao.work.order.model.dto.UrlContentDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 任务编辑（包括新建和编辑）事件请求
 *
 * @author Mars
 * @date 2023/4/6 16:33
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskEditEventReq extends TaskBaseEventReq {
    private static final long serialVersionUID = 1L;

    @Length(max = 200, message = "任务名称不能超过200个字")
    @ApiModelProperty(value = "任务名称")
    private String title;

    @ApiModelProperty(value = "任务类型")
    private Integer type;

    @ApiModelProperty(value = "任务子类型")
    private Integer subType = 0;

    @ApiModelProperty(value = "任务等级，10:低;20:中;30:高;")
    private Integer priority;

    @ApiModelProperty(value = "任务执行人ID")
    private Long belongUserId;

    @ApiModelProperty(value = "任务开始时间，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "任务超时时间，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime timeoutTime;

    @Length(max = 500, message = "备注信息最多支持500个字符")
    @ApiModelProperty(value = "任务备注")
    private String remark;

    @ApiModelProperty("扩展信息")
    private String extra;

    @ApiModelProperty(value = "其他角色信息Map，key为角色类型，value为角色人ID列表")
    private Map<Integer, List<Long>> otherRoleMap;

    @ApiModelProperty(value = "父任务ID")
    private Long parentId;

    @ApiModelProperty(value = "任务事件枚举值", hidden = true)
    private TaskEventEnum taskEventEnum;

    @ApiModelProperty(value = "任务状态")
    private Integer state;

    @ApiModelProperty("跳转路由参数")
    private List<UrlContentDTO> urlParams;

    @ApiModelProperty(value = "提醒信息对象")
    private List<ReminderDTO> reminders;

    @ApiModelProperty("子任务创建列表")
    private List<TaskCreateEventReq> childTaskList;

    @ApiModelProperty("关联任务创建列表")
    private List<RelationTaskCreateReq> relationTaskList;

    @ApiModelProperty("延时任务列表")
    private List<DelayTaskDTO> delayTaskList;

    @ApiModelProperty("延时任务的创建时间")
    private LocalDateTime delayTaskCreateTime;

    @ApiModelProperty("任务类型ID")
    private Long taskTypeId;

    @ApiModelProperty(value = "是否需要任务ID到URL")
    private Boolean needTaskIdToUrl;

    @ApiModelProperty(value = "是否忽略超时时间检查")
    private Boolean ignoreTimeoutTimeCheck;

    @ApiModelProperty(value = "完成时的回调地址")
    private String finishCallbackUrl;

    @ApiModelProperty(value = "状态变更时的回调地址")
    private String stateChangeCallbackUrl;
}
