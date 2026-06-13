package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.GuideConsultEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * @author wangjie
 */
@Api("导诊咨询事件处理器")
@Component
@Slf4j
public class GuideConsultCreateEventHandler extends CreateEventHandler<GuideConsultEventReq,Object> {

    @Override
    public GuideConsultEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, GuideConsultEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<GuideConsultEventReq, Object> event) {
        checkParam(event);
        GuideConsultEventReq request=event.request();
        long count=workorderInfoService.queryCountByPatientBusinessType(request.getExtraInfo().getUcPatientId(), WorkOrderBusinessType.GUIDE_CONSULT.getCode(),globalCommonEventHandler.getNoCompleteState());
        if(count>0){
            log.info("患者导诊咨询工单已存在,ucPatientId="+request.getExtraInfo().getUcPatientId());
            return;
        }
        //生成工单
        WorkorderInfo workorderInfo=createHealthWorkOrder(WorkOrderBusinessType.GUIDE_CONSULT.getCode(),request.getSource(),request.getTitle(),
                request.getPriority(),request.getRemark(),request.getExtraInfo(),request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workorderInfo, addWorkOrderLog(request.getContent()), WorkOrderEventType.GUIDE_CONSULT_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        event.response(workorderInfo.getId());
        // 触发埋点事件
        savePointEvent(workorderInfo, request.getReason());
    }

    private void checkParam(WorkOrderEvent<GuideConsultEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        GuideConsultEventReq request=event.request();
        Asserts.notNull(event.request(),"参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"工单创建已经处理过了");
    }
}
