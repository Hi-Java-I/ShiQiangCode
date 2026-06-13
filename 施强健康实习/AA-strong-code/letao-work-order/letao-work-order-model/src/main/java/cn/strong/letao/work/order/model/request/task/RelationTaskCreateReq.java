package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@ApiModel("关联任务创建请求")
@Data
public class RelationTaskCreateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("关联任务")
    private TaskCreateEventReq taskCreateEventReq;

    @ApiModelProperty("关联任务类型")
    private Integer relationType;

    @ApiModelProperty("关联id")
    private Long relationId;

}


