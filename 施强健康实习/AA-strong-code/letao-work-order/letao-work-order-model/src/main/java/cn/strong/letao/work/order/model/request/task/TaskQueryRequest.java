package cn.strong.letao.work.order.model.request.task;

import cn.strong.common.base.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName: TaskQueryRequest
 * @Description:
 * @Author: yaofeng
 * @create: 2023-04-04 11:20
 **/
@Data
@ApiModel("排班列表请求体")
@Validated
public class TaskQueryRequest extends PageRequest implements Serializable {

    @ApiModelProperty("执行人Id")
    private List<Long> belongUserId;

    @ApiModelProperty("创建人Id")
    private List<Long> createUserId;

    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    private LocalDateTime completeTime;

    @ApiModelProperty("角色")
    private Integer type;

    @ApiModelProperty("近似名称")
    private String taskName;

    @ApiModelProperty("任务类型")
    private Integer taskType; //businessType

    @ApiModelProperty("任务子类型;如果有")
    private Integer subType; //type

    @ApiModelProperty("任务状态")
    private List<Integer> stateList;

    @ApiModelProperty("名称近似值")
    private String context;

    @ApiModelProperty("排序方式")
    private Integer sortType;
    @ApiModelProperty("管理类型（未落地概念，目前仅用于筛选值日值周排班）")
    private Integer managerType;

    @ApiModelProperty("关联用户类型")
    private Integer participantType;

    @ApiModelProperty("关联用户ID列表")
    private List<Long> participantUserId;
}
