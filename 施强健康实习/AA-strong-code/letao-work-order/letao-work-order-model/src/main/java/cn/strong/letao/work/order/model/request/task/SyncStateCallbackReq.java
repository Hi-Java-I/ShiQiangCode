package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel("同步状态回调请求")
@Data
public class SyncStateCallbackReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "待办id不能为空")
    @ApiModelProperty("待办id")
    private Long taskId;

    @ApiModelProperty("变更前的状态")
    private Integer beforeState;

    @NotNull(message = "变更后的状态不能为空")
    @ApiModelProperty("变更后的状态")
    private Integer afterState;

    @ApiModelProperty("业务唯一标识ID")
    private String bizId;

    @ApiModelProperty("健康待办id")
    private String healthTodoId;

}


