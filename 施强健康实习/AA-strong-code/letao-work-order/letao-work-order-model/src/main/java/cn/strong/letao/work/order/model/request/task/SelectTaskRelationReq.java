package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@Data
@ApiModel("查询任务关联请求")
public class SelectTaskRelationReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("任务ID列表")
    private List<Long> taskIds;

    @ApiModelProperty("关联资源ID")
    private Long relationId;

    @ApiModelProperty("关联资源ID列表")
    private List<Long> relationIds;

    @ApiModelProperty("关联类型")
    private Integer relationType;

    @ApiModelProperty("关联类型列表")
    private List<Integer> relationTypes;

}