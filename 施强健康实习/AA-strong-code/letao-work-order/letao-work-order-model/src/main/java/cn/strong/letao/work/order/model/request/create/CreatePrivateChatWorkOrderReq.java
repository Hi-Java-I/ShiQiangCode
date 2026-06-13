package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author ：jiangHaoTing
 * @date ：2022/9/14 10:32
 */
@Data
@ApiModel("私聊工单请求")
public class CreatePrivateChatWorkOrderReq extends CreateWorkOrderRequest<WorkOrderContent> implements Serializable {

    @ApiModelProperty("扩展信息")
    protected HealthExtraInfo extraInfo;

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;

}
