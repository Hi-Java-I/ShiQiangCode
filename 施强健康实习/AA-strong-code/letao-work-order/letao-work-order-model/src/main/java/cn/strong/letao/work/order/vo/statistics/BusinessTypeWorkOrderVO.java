package cn.strong.letao.work.order.vo.statistics;

import cn.strong.common.enums.BaseCode;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

/**
 * @author Mars
 * @date 2022/9/22 23:42
 */
@ApiModel("业务类型工单 VO")
@Data
public class BusinessTypeWorkOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单类型（1-私聊工单 2-建档工单）")
    private Integer businessType;

    @ApiModelProperty("工单类型名称")
    private String businessTypeName;

    @ApiModelProperty("该工单类型的数量")
    private Integer workOrderCnt;

    @ApiModelProperty("不同工单状态下的工单数量统计列表")
    private WorkOrderStateVO workOrderState = new WorkOrderStateVO();

    public String getBusinessTypeName() {
        if (Objects.isNull(businessType)) {
            return null;
        }
        WorkOrderBusinessType workOrderBusinessType = BaseCode.getByCode(WorkOrderBusinessType.class, businessType);
        if (Objects.isNull(workOrderBusinessType)) {
            return null;
        }
        return workOrderBusinessType.getName();
    }

    public Integer getWorkOrderCnt() {
        if (Objects.isNull(workOrderState)) {
            return 0;
        }
        return workOrderState.getPendingWorkOrderCnt() + workOrderState.getCompletedWorkOrderCnt() + workOrderState.getInvalidWorkOrderCnt();
    }
}
