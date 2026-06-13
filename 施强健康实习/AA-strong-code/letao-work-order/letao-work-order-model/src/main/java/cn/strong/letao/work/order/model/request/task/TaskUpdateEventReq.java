package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

@ApiModel("任务修改事件请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskUpdateEventReq extends TaskEditEventReq {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "任务ID不能为空")
    @ApiModelProperty(value = "任务ID", required = true)
    private Long taskId;

    @ApiModelProperty(value = "对齐任务信息策略")
    private String alignInfoStrategy;

    @ApiModelProperty(value = "对齐任务信息字段")
    private List<String> alignInfoFields;

    @ApiModelProperty("是否删除关联任务")
    private Boolean hasDeleteRelationTask;

    @ApiModelProperty("删除关联类型列表")
    private List<Integer> deleteRelationTypeList;

    @ApiModelProperty("修改关联任务列表")
    private List<RelationTaskUpdateReq> updateRelationTaskList;

    @ApiModelProperty("是否仅更新数据，为空时不设置数据库默认值")
    private Boolean hasOnlyUpdate;

    @ApiModelProperty("是否更新提醒")
    private Boolean hasUpdateRemind;

    @ApiModelProperty("是否更新延时任务")
    private Boolean hasUpdateDelayTask;

}
