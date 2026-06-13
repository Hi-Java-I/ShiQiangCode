package cn.strong.letao.work.order.model.response.task;

import cn.strong.letao.work.order.model.dto.TaskTypeConfigDTO;
import cn.strong.letao.work.order.model.request.task.ExtraInfoDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Data
@ApiModel(value = "待办/日程任务响应")
public class ToDoTaskResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("任务名称")
    private String title;

    @ApiModelProperty("任务类型")
    private Integer type;

    @ApiModelProperty("优先级：10-低；20-中；30-高")
    private Integer priority;

    @ApiModelProperty("开始时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("超时时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty("执行人ID")
    private Long belongUserId;

    @ApiModelProperty("创建人ID")
    private Long createdBy;

    @ApiModelProperty("创建人名称")
    private String createdByName;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdOn;

    @ApiModelProperty("修改人ID")
    private Long modifiedBy;

    @ApiModelProperty("修改时间")
    private LocalDateTime modifiedOn;

    @ApiModelProperty("任务状态")
    private Integer state;

    @ApiModelProperty("任务子状态中的二级状态")
    private Integer subStateSecondState;

    @ApiModelProperty("扩展信息对象")
    private ExtraInfoDTO extraInfoDTO;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("跳转路由参数，json格式")
    @JsonIgnore
    private String taskExtraInfo;

    @ApiModelProperty("任务类型配置")
    private TaskTypeConfigDTO taskTypeConfigDTO;

    @ApiModelProperty("信息文案")
    private String messageContent;

    @ApiModelProperty("跳转应用id")
    private String appId;

    @ApiModelProperty("应用名称")
    private String typeName;

    @ApiModelProperty("业务编码")
    private String businessCode;

    @ApiModelProperty("是否已读")
    private Boolean hasRead;

    @ApiModelProperty("信息标题")
    private String messageTitle;

    @ApiModelProperty("所属机构ID")
    private Long orgRootId;

    @ApiModelProperty("所属机构名称")
    private String orgRootName;

    @ApiModelProperty("标签文案")
    private String labelText;

    @ApiModelProperty(value = "辅助排序日期---仅限于后端排序使用，无意义", hidden = true)
    private LocalDate sortLocalDate;

    @ApiModelProperty("应用类型：1-乐桃；2-我的日程；3-乐桃学园；4-乐课")
    private Integer appType;

    @ApiModelProperty("是否是全天，true为全天，空或者false为非全天")
    private Boolean isAllDay;

}
