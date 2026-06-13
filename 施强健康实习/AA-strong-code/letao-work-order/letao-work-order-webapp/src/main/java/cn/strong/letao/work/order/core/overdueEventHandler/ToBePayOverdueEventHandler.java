package cn.strong.letao.work.order.core.overdueEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 待支付工单，续方工单过期
 *
 * @author wangjie
 */
@Api("工单过期事件")
@Component
@Slf4j
public class ToBePayOverdueEventHandler implements WorkOrderEventHandler<OverdueEventReq, Object> {

    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    OverdueEventHandler overdueEventHandler;

    @Override
    public OverdueEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, OverdueEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<OverdueEventReq, Object> event) {
        checkParam(event);

        OverdueEventReq overdueEventReq = event.request();
        List<WorkorderInfo> overdueList = workorderInfoService.queryOverDueList(overdueEventReq);
        if (CollectionUtils.isEmpty(overdueList)) {
            return;
        }
        overdueEventHandler.handlerOverDue(overdueList);
    }

    private void checkParam(WorkOrderEvent<OverdueEventReq, Object> event) {
        Asserts.notNull(event.request(), "事件参数不能为空");
        Asserts.notEmpty(event.request().getEventName(), "事件名称不能为空");
        Asserts.notNull(event.request().getTenantId(), "租户id不能为空");
    }
}
