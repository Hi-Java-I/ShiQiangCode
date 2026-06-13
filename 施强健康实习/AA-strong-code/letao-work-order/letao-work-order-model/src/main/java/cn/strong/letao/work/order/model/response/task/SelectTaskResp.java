package cn.strong.letao.work.order.model.response.task;

import cn.strong.letao.work.order.model.dto.TaskTypeConfigDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Data
@ApiModel(value = "查询任务响应")
public class SelectTaskResp implements Serializable {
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

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("开始时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("超时时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty("执行人ID")
    private Long belongUserId;

    @ApiModelProperty("创建人ID")
    private Long createdBy;

    @ApiModelProperty("修改人ID")
    private Long modifiedBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    private LocalDateTime modifiedOn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("完成时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @ApiModelProperty("任务状态")
    private Integer state;

    @ApiModelProperty("任务子状态中的二级状态")
    private Integer subStateSecondState;

    @ApiModelProperty("扩展信息")
    private String extraInfo;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("任务类型ID")
    private Long taskTypeId;

    @ApiModelProperty("父任务ID")
    private Long parentId;

    @ApiModelProperty("任务路由")
    private String parentPath;

    @ApiModelProperty("对接方的业务id")
    private String bizId;

    @ApiModelProperty("任务类型配置")
    private TaskTypeConfigDTO taskTypeConfigDTO;
}
