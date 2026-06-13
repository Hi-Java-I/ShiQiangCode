package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 疗效跟踪(待跟进) 入参
 * @author wangjie
 * 2023/2/8 9:45
 */
@Data
public class FollowingEventReq extends CreateWorkOrderRequest<WorkOrderContent>{

    @ApiModelProperty("扩展信息")
    private HealthExtraInfo extraInfo;

    @ApiModelProperty("创建类型 1:6h小时未填写 2:患者选择不好且未问诊/私聊")
    private Integer createType;
}
