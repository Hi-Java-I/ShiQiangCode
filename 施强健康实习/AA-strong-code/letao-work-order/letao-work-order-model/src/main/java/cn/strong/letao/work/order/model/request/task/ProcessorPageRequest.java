package cn.strong.letao.work.order.model.request.task;

import cn.strong.common.base.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "查询任务处理过程分页请求", parent = PageRequest.class)
public class ProcessorPageRequest extends PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty("任务ID")
    private Long taskId;
}
