package cn.strong.letao.work.order.model.request.task;

import cn.strong.common.base.SortedPageRequest;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@Data
@ApiModel("查询任务列表请求")
public class SelectTaskListReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "最多查询的记录数")
    private Integer limit;

    @ApiModelProperty(value = "排序规则")
    private LinkedHashMap<String, SortedPageRequest.Direction> sortMap;

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("任务ID列表")
    private List<Long> taskIds;

    @ApiModelProperty("父任务ID")
    private Long parentId;

    @ApiModelProperty("执行人ID")
    private Long belongUserId;

    @ApiModelProperty("执行人ID列表")
    private List<Long> belongUserIds;

    @ApiModelProperty("创建用户ID")
    private Long createdBy;

    @ApiModelProperty("创建用户ID列表")
    private List<Long> createdBys;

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

    @ApiModelProperty(value = "任务子状态：6-过期")
    private Integer subStateSecondState;

    @ApiModelProperty(value = "多个任务状态")
    private List<Integer> states;

    @ApiModelProperty("开始时间，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    @ApiModelProperty("开始时间等值查询，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTimeEq;

    @ApiModelProperty("开始时间范围查询的最小值，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTimeFrom;

    @ApiModelProperty("开始时间范围查询的最大值，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTimeTo;

    @ApiModelProperty("结束时间，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    @ApiModelProperty("结束时间等值查询，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime timeoutTimeEq;

    @ApiModelProperty("结束时间范围查询的最小值，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime timeoutTimeFrom;

    @ApiModelProperty("结束时间范围查询的最大值，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime timeoutTimeTo;

    @ApiModelProperty("任务名称（全模糊搜索）")
    private String title;

    @ApiModelProperty("任务类型列表")
    private List<Long> taskTypeIds;

    @ApiModelProperty("对接方的业务唯一id")
    private String bizId;

    @ApiModelProperty("对接方的业务唯一id列表")
    private List<String> bizIds;

}