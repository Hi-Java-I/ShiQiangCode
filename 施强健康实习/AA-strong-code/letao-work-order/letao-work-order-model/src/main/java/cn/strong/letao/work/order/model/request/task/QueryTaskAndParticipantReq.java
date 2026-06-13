package cn.strong.letao.work.order.model.request.task;

import cn.strong.common.base.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("查询任务和负责人分页请求")
public class QueryTaskAndParticipantReq extends PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("父任务ID")
    private Long parentId;

    @ApiModelProperty("是否排班任务列表查询；临时")
    private Boolean isTask;

    @ApiModelProperty("执行人ID列表")
    private List<Long> belongUserIds;

    @ApiModelProperty("负责人ID列表")
    private List<Long> chargeUserIds;

    @ApiModelProperty("创建人ID列表")
    private List<Long> createUserIds;

    @ApiModelProperty("任务状态列表")
    private List<Integer> states;

    @ApiModelProperty(value = "终态的任务状态列表", hidden = true)
    private Collection<Integer> finalStates;

    @ApiModelProperty(value = "非终态的任务状态列表", hidden = true)
    private Collection<Integer> unFinalStates;

    @ApiModelProperty("反选任务状态列表")
    private List<Integer> inverseStates;

    @ApiModelProperty("任务子状态：6-过期")
    private Integer subStateSecondState;

    @ApiModelProperty("任务类型")
    private Integer type;

    @ApiModelProperty("开始时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @ApiModelProperty("任务名称（全模糊搜索）")
    private String title;

    @ApiModelProperty("ID排序方式")
    private String idSort = "DESC";

    @ApiModelProperty("修改时间排序方式")
    private String modifiedOnSort;

    @ApiModelProperty("优先级")
    private List<Integer> priorities;
}