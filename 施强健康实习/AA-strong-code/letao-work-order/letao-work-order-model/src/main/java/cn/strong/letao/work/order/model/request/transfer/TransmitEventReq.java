package cn.strong.letao.work.order.model.request.transfer;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @author Mars
 * @date 2023/11/18 15:21
 */
@ApiModel("工单转交事件请求对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class TransmitEventReq extends WorkOrderEventReq {

    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "工单所属用户的ERP员工号", required = true)
    private String belongUserErpSn;

    @ApiModelProperty(value = "茴茴ucUserId")
    private Long belongUserId;

    @ApiModelProperty(value = "转交备注")
    private String remark;

    @ApiModelProperty(value = "转交人姓名", required = true)
    private String transferName;

    @ApiModelProperty(value = "转交人ERP档案号", required = true)
    private String transferErpSn;

    @ApiModelProperty(value = "接收人姓名", required = true)
    private String receiveName;

    @ApiModelProperty("完成处理中-自动完成工单 0:否 1:是")
    private Integer isCompleteDoingInvalid = 0;

    @ApiModelProperty("工单完成原因map<id,完成原因>  1-已解决 2-未解决 3-无需解决")
    private Map<Long, Integer> completeStateMap;

}