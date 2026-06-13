package cn.strong.letao.work.task.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName: TaskTree
 * @Description:
 * @Author: yaofeng
 * @create: 2023-04-03 15:00
 **/
@Data
public class TaskTree implements Serializable {

    /**
     * 子节点值
     */
    @ApiModelProperty(name="children", value = "字节点值")
    private List<TaskTree> children = new ArrayList<>();

    @ApiModelProperty("任务ID")
    private Long id;

    @ApiModelProperty("父任务ID")
    private Long parentId;


    @ApiModelProperty("任务名称")
    private String title;

    @ApiModelProperty("任务类型1:私聊工单;2:建档工单;3:随访确认工单;4:疗效跟踪工单;5:待支付工单;6:复诊提醒工单;7:预约挂号工单;8:待接诊工单;9:退款工单;10:导诊咨询工单;20:点对点工单")
    private Integer businessType;

    @ApiModelProperty("10:低;20:中;30:高")
    private Integer priority;

    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    private LocalDateTime completeTime;

    @ApiModelProperty("创建人ID")
    private Long createdBy;

    @ApiModelProperty("执行人Id")
    private Long belongUserId;

    @ApiModelProperty("负责人Id")
    private Long participantUserId;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdOn;

    @ApiModelProperty("任务状态 1:待分配 100:待处理;101:处理中 200:已完成;;300:已过期;400:已失效;500:已撤回;600:已拒绝")
    private Integer state;

    /**
     * 子状态  json  second_state 子状态:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6已过期 7无法处理'
     */
    private Integer subStateSecondState;

    private String remark;

}
