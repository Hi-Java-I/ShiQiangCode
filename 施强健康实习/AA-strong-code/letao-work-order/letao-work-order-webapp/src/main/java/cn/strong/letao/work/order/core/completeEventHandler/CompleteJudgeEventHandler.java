package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.CompleteJudgeEventReq;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 工单完成判定事件-异步
 * 健管点击完成--判断工单是否有效
 * @author wangjie
 * 2023/2/6 11:12
 */
@Api("工单完成判定事件-异步")
@Component
public class CompleteJudgeEventHandler extends BaseCompleteEventHandler<CompleteJudgeEventReq, Object> {

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public CompleteJudgeEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,CompleteJudgeEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<CompleteJudgeEventReq, Object> event) {
        checkParam(event);
        CompleteJudgeEventReq request = event.request();
        WorkorderInfo workorderInfo = updateWorkOrderInfo(request);

        String processTitle=ProcessTitleConstant.ASSISTANT_COMPLETE;
        WorkOrderContent content=getAssistantWorkOrderContent(request.getIsValid());
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, content, WorkOrderEventType.COMPLETE_EVENT, WorkOrderState.FINISHED,processTitle);
    }

    private WorkorderInfo updateWorkOrderInfo(CompleteJudgeEventReq request) {
        WorkorderInfo workorderInfo = workorderInfoService.getById(request.getWorkOrderId());
        Asserts.notNull(workorderInfo, "未找到工单，workOrderId=" + request.getWorkOrderId());
        HealthExtraInfo extraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
        extraInfo.setIsValid(request.getIsValid());
        workorderInfo.setExtraInfo(JsonUtils.toJSONString(extraInfo));
        workorderInfoService.updateById(workorderInfo);
        return workorderInfo;
    }

    public void checkParam(WorkOrderEvent<CompleteJudgeEventReq, Object> event){
        Asserts.notNull(event,"事件不能为空");
        CompleteJudgeEventReq request = event.request();
        Asserts.notNull(request,"请求不能为空");
        Asserts.notNull(request.getWorkOrderId(),"工单id不能为空");
        Asserts.notNull(request.getIsValid(),"是否失效不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }

    private WorkOrderContent getAssistantWorkOrderContent(Integer isValid) {
        WorkOrderContent content=new WorkOrderContent();
        content.setOperateTime(new Date());
        content.setOperateAccount("系统");
        content.setOperateAction(OperateActionEnum.DETERMINE.getCode());
        content.setProcessorName("-");
        content.setDetail(isValid==1?"有效工单":"无效工单");
        return content;
    }
}
