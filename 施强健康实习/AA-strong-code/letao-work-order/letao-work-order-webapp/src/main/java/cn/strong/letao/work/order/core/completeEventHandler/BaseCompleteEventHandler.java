package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Objects;

/**
 * 工单完成公共处理器
 * @author wangjie
 */
@Slf4j
public abstract class BaseCompleteEventHandler<REQ, RESP> implements WorkOrderEventHandler<REQ, RESP> {
    @Resource
    public WorkorderInfoService workorderInfoService;
    @Resource
    public GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    public EventRecordService eventRecordService;

    /**
     * 工单完成的标题
     */
    String getProcessTitle(WorkorderInfo workorderInfo, String processTitle) {
        if (Objects.nonNull(processTitle)) {
            return processTitle;
        }
        //销售工单
        if (WorkOrderType.BD_REPLY.getCode().equals(workorderInfo.getType())) {
            if (WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode().equals(workorderInfo.getBusinessType())) {
                return ProcessTitleConstant.BD_SUPPLEMENT_MEDICAL_RECORD_COMPLETE;
            } else if (WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode().equals(workorderInfo.getBusinessType())) {
                return ProcessTitleConstant.BD_PRIVATE_COMPLETE;
            } else if (WorkOrderBusinessType.OPEN_RESERVATION.getCode().equals(workorderInfo.getBusinessType())) {
                return ProcessTitleConstant.BD_OPEN_RESERVATION_COMPLETE;
            } else if (WorkOrderBusinessType.TO_BE_PAY.getCode().equals(workorderInfo.getBusinessType())) {
                return ProcessTitleConstant.TO_BE_PAY_ASSISTANT_COMPLETE;
            }
            return ProcessTitleConstant.BD_OTHER_COMPLETE;
        } else if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            //医助工单
            return ProcessTitleConstant.ASSISTANT_COMPLETE;
        }
        return "";
    }

    WorkOrderContent getWorkOrderContent(WorkOrderContent content, WorkorderInfo workorderInfo) {
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
        if (content == null) {
            content = new WorkOrderContent();
        }
        content.setOperateTime(new Date());
        content.setOperateAccount(healthExtraInfo.getAcceptorName());
        content.setOperateErpSn(healthExtraInfo.getErpSn());
        content.setOperateAction(OperateActionEnum.COMPLETE.getCode());
        content.setProcessorName("-");
        content.setDetail("工单已完成");
        return content;
    }

    void updateWorkOrderInfo(WorkorderInfo workorderInfo) {
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workorderInfo.getId());
        update.setState(WorkOrderState.FINISHED.getCode());
        update.setCompleteTime(LocalDateTime.now());
        update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());

        workorderInfoService.updateById(update);
    }

    public void saveWorkOrderCompleteProcess(WorkorderInfo workorderInfo,String processTitle,WorkOrderEventType workOrderEventType) {
        //工单处理过程
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, new WorkOrderContent(), workOrderEventType, WorkOrderState.FINISHED, processTitle);
    }

}
