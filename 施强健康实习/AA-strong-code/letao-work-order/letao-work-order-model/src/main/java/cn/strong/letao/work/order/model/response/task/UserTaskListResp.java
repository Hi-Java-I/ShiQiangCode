package cn.strong.letao.work.order.model.response.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @ClassName: UserTaskListResp
 * @Description:
 * @Author: yaofeng
 * @create: 2023-03-30 14:23
 **/
@Data
@ApiModel("用户任务列表响应体")
public class UserTaskListResp implements Serializable {

    @ApiModelProperty("任务id")
    private Long taskId;

    @ApiModelProperty("任务标题")
    private String  title;

    @ApiModelProperty("任务类型：工单类型,999:自定义工单;1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单")
    private Integer type;

    @ApiModelProperty("任务状态：1:待分配 100:待处理;101:处理中 200:已完成;;300:已过期;400:已失效;500:已撤回;600:已拒绝")
    private Integer state;

    @ApiModelProperty(value = "负责人Id")
    private Long responsibleId;

    @ApiModelProperty(value = "开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "处理人Id")
    private Long belongUserId;

}
