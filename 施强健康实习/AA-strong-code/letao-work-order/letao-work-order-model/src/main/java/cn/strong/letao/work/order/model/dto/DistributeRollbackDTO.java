package cn.strong.letao.work.order.model.dto;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/11/2 13:50
 */
@ApiModel("回滚工单到分配池")
@Data
public class DistributeRollbackDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "要回滚到分配池的工单id不能为空")
    @ApiModelProperty(value = "要回滚到分配池的工单id", required = true)
    private Long workOrderId;

    @NotNull(message = "工单分配标签不能为空")
    @ApiModelProperty(value = "工单分配标签：1-未处理；2-未处理未完成；3-已处理未完成；", required = true)
    private Integer allocateTag;

    @NotNull(message = "工单日志内容不能为空")
    @ApiModelProperty(value = "工单日志内容", required = true)
    private WorkOrderContent content;
}
