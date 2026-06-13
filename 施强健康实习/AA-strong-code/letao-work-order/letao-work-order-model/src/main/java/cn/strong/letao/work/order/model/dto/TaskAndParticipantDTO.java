package cn.strong.letao.work.order.model.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
@ApiModel(value = "任务和负责人传输对象")
public class TaskAndParticipantDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("任务ID")
    private Long taskId;

    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("父任务ID")
    private Long parentId;

    @ApiModelProperty("任务名称")
    private String title;

    @ApiModelProperty("任务类型")
    private Integer type;

    @ApiModelProperty("任务业务类型")
    private Integer businessType;

    @ApiModelProperty("优先级：10-低；20-中；30-高")
    private Integer priority;

    @ApiModelProperty("开始时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("超时时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty("完成时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @ApiModelProperty("执行人ID")
    private Long belongUserId;

    @ApiModelProperty("创建人ID")
    private Long createdBy;

    @ApiModelProperty("修改人ID")
    private Long modifiedBy;

    @ApiModelProperty("创建时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;

    @ApiModelProperty("修改时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime modifiedOn;

    @ApiModelProperty("任务状态")
    private Integer state;

    @ApiModelProperty("任务子状态中的二级状态")
    private Integer subStateSecondState;

    @ApiModelProperty("扩展信息")
    private String extraInfo;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("负责人ID")
    private Long chargeUserId;

}
