package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author Mars
 * @date 2023/10/30 10:20
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel("医助工单批量创建请求")
@Data
public class BatchDaFollowCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {

    @ApiModelProperty("健管工单创建请求列表")
    private List<DaFollowCreateEventReq> daFollowCreateEventReqList;
}
