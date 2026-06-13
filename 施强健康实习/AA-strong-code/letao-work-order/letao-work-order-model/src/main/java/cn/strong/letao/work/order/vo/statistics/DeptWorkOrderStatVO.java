package cn.strong.letao.work.order.vo.statistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2022/9/22 23:42
 */
@ApiModel("部门维度的工单统计 VO")
@Data
public class DeptWorkOrderStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("部门ID")
    private Long deptId;

    @ApiModelProperty("不同状态的工单数量")
    private WorkOrderStateVO workOrderState;
}
