package cn.strong.letao.work.order.model.request.distribute;

import cn.strong.letao.work.order.model.dto.DistributeRollbackDTO;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author Mars
 * @date 2023/11/2 13:50
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel("回滚工单到分配池")
@Data
public class DistributeRollbackReq extends WorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "要回滚到分配池的工单参数列表不能为空")
    @ApiModelProperty("要回滚到分配池的工单参数列表")
    private List<DistributeRollbackDTO> distributeRollbackList;

    @NotNull(message = "工单日志内容不能为空")
    @ApiModelProperty(value = "工单日志内容", required = true)
    private WorkOrderContent content;

    @ApiModelProperty("是否强制回滚")
    private Boolean hasForceRollback;
}
