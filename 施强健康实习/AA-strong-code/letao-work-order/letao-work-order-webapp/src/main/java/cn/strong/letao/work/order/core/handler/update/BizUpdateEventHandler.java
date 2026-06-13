package cn.strong.letao.work.order.core.handler.update;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.order.BizUpdateReq;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author Mars
 * @date 2024/6/24 10:41
 */
@Api("工单修改事件处理器")
@Component
@Slf4j
public class BizUpdateEventHandler implements WorkOrderEventHandler<BizUpdateReq, Object> {

    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private WorkorderProcessService workorderProcessService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Override
    public BizUpdateReq parseRequest(String request) {
        return JsonUtils.parseObject(request, BizUpdateReq.class);
    }

    private void checkParam(WorkOrderEvent<BizUpdateReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        BizUpdateReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getWorkOrderId(), "工单id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    public void handle(WorkOrderEvent<BizUpdateReq, Object> event) {
        checkParam(event);

        BizUpdateReq request = event.request();
        WorkorderInfo workorderInfo = workorderInfoService.getById(request.getWorkOrderId());
        if (Objects.isNull(workorderInfo)) {
            return;
        }
        WorkorderInfo updateWorkorderInfo = BeanUtil.copyProperties(request, WorkorderInfo.class, "content");
        updateWorkorderInfo.setId(request.getWorkOrderId());
        workorderInfoService.updateById(updateWorkorderInfo);

        WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo, request.getContent(), WorkOrderEventType.BIZ_UPDATE_EVENT.getCode(), workorderInfo.getState(), workorderInfo.getSubState());
        workorderProcess.setProcessTitle(StringUtils.defaultString(request.getProcessTitle(), ProcessTitleConstant.BIZ_UPDATE));
        workorderProcessService.save(workorderProcess);
    }
}
