package cn.strong.letao.work.order.model.request.task;

import cn.strong.common.base.SortedPageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("查询任务分页请求")
public class SelectTaskPageReq extends SortedPageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("机构Id")
    private Long orgId;

    @ApiModelProperty("任务ID列表")
    private Set<Long> taskIds;

    @ApiModelProperty("父任务ID")
    private Long parentId;

    @ApiModelProperty("创建人ID")
    private Long createdBy;

    @ApiModelProperty("创建人ID列表")
    private Set<Long> createdBys;

    @ApiModelProperty("执行人ID")
    private Long belongUserId;

    @ApiModelProperty("执行人ID列表")
    private List<Long> belongUserIds;

    @ApiModelProperty("任务类型")
    private Integer type;

    @ApiModelProperty("任务类型列表")
    private Set<Integer> types;

    @ApiModelProperty("任务子类型")
    private Integer subType;

    @ApiModelProperty("任务子类型列表")
    private Set<Integer> subTypes;

    @ApiModelProperty(value = "任务状态")
    private Integer state;

    @ApiModelProperty(value = "任务状态列表")
    private List<Integer> states;

    @ApiModelProperty(value = "任务子状态：6-过期")
    private Integer subStateSecondState;

    @ApiModelProperty(value = "是否组合状态搜索")
    private Boolean hasCompositeStateQuery;

    @ApiModelProperty("开始时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @ApiModelProperty("任务名称（全模糊搜索）")
    private String title;

    @ApiModelProperty("任务类型Ids")
    private List<Long> taskTypes;

    @ApiModelProperty("标签类型：1-待办；2-日程")
    private Integer tagType;

    @ApiModelProperty("对接方的业务唯一id")
    private String bizId;

    @ApiModelProperty("对接方的业务唯一id列表")
    private List<String> bizIds;

    @ApiModelProperty("终态任务状态列表，默认已完成、已撤回为状态")
    private List<Integer> finalTaskStates;

    @ApiModelProperty(value = "终态的任务状态列表", hidden = true)
    private Collection<Integer> finalStates;

    @ApiModelProperty(value = "非终态的任务状态列表", hidden = true)
    private Collection<Integer> unFinalStates;

    @ApiModelProperty("或者任务ID列表")
    private Set<Long> orTaskIds;

    @ApiModelProperty("修改时间排序规则")
    private String modifiedOnSort;

    @ApiModelProperty("任务ID排序规则")
    private String idSort;

}