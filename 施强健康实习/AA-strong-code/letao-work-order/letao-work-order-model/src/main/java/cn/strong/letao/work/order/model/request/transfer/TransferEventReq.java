package cn.strong.letao.work.order.model.request.transfer;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class TransferEventReq extends WorkOrderEventReq {

    @ApiModelProperty(value = "工单id", required = true)
    private List<Long> workOrderIdList;

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;

    @ApiModelProperty(value = "茴茴ucUserId", required = true)
    private Long belongUserId;

    @ApiModelProperty(value = "坐班状态：1：休息中 2：坐班中", required = true)
    private Integer onDutyType;

    @ApiModelProperty(value = "转交备注")
    private String remark;

    @ApiModelProperty(value = "转交人姓名")
    private String transferName;

    @ApiModelProperty(value = "接收人姓名")
    private String receiveName;

    @ApiModelProperty("完成处理中的失效工单 0:否 1:是")
    private Integer isCompleteDoingInvalid=0;

    @ApiModelProperty("工单完成原因map<id,完成原因>  1-已解决 2-未解决 3-无需解决")
    private Map<Long,Integer> completeStateMap;

}