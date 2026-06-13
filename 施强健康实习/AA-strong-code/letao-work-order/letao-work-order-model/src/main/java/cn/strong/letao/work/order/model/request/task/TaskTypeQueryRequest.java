package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

@Data
@ApiModel("任务类型配置参数")
public class TaskTypeQueryRequest {
    /**
     * @see cn.strong.letao.work.order.constants.task.TagTypeEnum
     */
    @ApiModelProperty("待办日程")
    private Integer tagType;
    /**
     * appId
     */
    private String appId;

    @ApiModelProperty("业务编码，用户方自定义")
    private String businessCode;

    @ApiModelProperty("机构ID")
    private Long orgRootId;

    @ApiModelProperty("任务类型ID列表")
    private Set<Long> ids;

    @ApiModelProperty("是否查询默认类型配置")
    private Boolean hasQueryDefault = Boolean.TRUE;
}
