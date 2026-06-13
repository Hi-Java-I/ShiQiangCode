package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.SuspendTagEnum;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.dto.InvalidDTO;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.model.request.invalid.BizInvalidReq;
import cn.strong.letao.work.order.model.response.workorder.BizInvalidResp;
import io.swagger.annotations.Api;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Mars
 * @date 2024/6/12 16:53
 */
@Api("业务失效事件处理器")
@Component
public class BizInvalidEventHandler extends InvalidCommonEventHandler<BizInvalidReq, Object> {

    private static final List<Integer> IGNORE_WORK_ORDER_STATES = Arrays.asList(WorkOrderState.FINISHED.getCode(), WorkOrderState.INVALID.getCode());
    private static final List<Integer> COMPLETE_STATUS_TAG_LIST = Arrays.asList(StateTagEnum.AUTO_COMPLETE.getCode(), StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode(), StateTagEnum.DA_COMPLETE.getCode());

    @Override
    public BizInvalidReq parseRequest(String request) {
        return JsonUtils.parseObject(request, BizInvalidReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<BizInvalidReq, Object> event) {
        checkParam(event.request());

        List<BizInvalidResp> invalidRespList = Lists.newArrayList();

        BizInvalidReq request = event.request();
        List<InvalidDTO> invalidList = request.getInvalidList();
        for (InvalidDTO invalidDTO : invalidList) {
            BizInvalidResp bizInvalidResp = invalidWorkOrder(invalidDTO, request);
            if (Objects.nonNull(bizInvalidResp)) {
                invalidRespList.add(bizInvalidResp);
            }
        }
        event.response(invalidRespList);
        eventRecordService.saveBatchEventRecord(createEventRecordReqList(invalidRespList, request));
    }

    private BizInvalidResp invalidWorkOrder(InvalidDTO invalidDTO, BizInvalidReq request) {
        Long workOrderId = invalidDTO.getWorkOrderId();
        WorkorderInfo info = workorderInfoService.getById(workOrderId);
        if (Objects.isNull(info)) {
            return null;
        }

        Set<Integer> whiteStates = request.getWhiteStates();
        if (CollectionUtils.isNotEmpty(whiteStates) && !whiteStates.contains(info.getState())) {
            return null;
        }

        if (IGNORE_WORK_ORDER_STATES.contains(info.getState())) {
            return null;
        }
        // 打上自动完成标签之后，状态不能变成已失效
        if (!globalCommonEventHandler.canBecomeInvalid(info)){
            return null;
        }

        Integer secondState = invalidDTO.getSecondState() == null ? request.getSecondState() : invalidDTO.getSecondState();
        WorkOrderContent workOrderContent = invalidDTO.getContent() == null ? request.getContent() : invalidDTO.getContent();
        Integer eventType = invalidDTO.getEventType() == null ? request.getEventType() : invalidDTO.getEventType();
        String processTitle = invalidDTO.getProcessTitle() == null ? request.getProcessTitle() : invalidDTO.getProcessTitle();

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            WorkorderInfo updateWorkorderInfo = new WorkorderInfo();
            updateWorkorderInfo.setId(workOrderId);
            updateWorkorderInfo.setState(WorkOrderState.INVALID.getCode());
            String subState = globalCommonEventHandler.getSubStateJson(secondState);
            updateWorkorderInfo.setSubState(subState);
            updateWorkorderInfo.setCompleteUserId(0L);
            LocalDateTime nowTime = LocalDateTime.now();
            updateWorkorderInfo.setCompleteTime(nowTime);
            updateWorkorderInfo.setDuration(Duration.between(info.getStartTime(), nowTime).getSeconds());
            if (WorkOrderType.DA_FOLLOW.getCode().equals(info.getType())) {
                updateWorkorderInfo.setSuspendTag(SuspendTagEnum.NOT_SUSPEND.getCode());
            }

            workorderInfoService.updateById(updateWorkorderInfo);

            WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(info, workOrderContent, eventType, WorkOrderState.INVALID.getCode(), subState);
            workorderProcess.setProcessTitle(processTitle == null ? ProcessTitleConstant.ASSISTANT_COMMON_CONDITION_INVALID : processTitle);
            workorderProcessService.save(workorderProcess);
        });

        BizInvalidResp bizInvalidResp = new BizInvalidResp();
        bizInvalidResp.setWorkOrderId(workOrderId);
        bizInvalidResp.setType(info.getType());
        return bizInvalidResp;
    }

    private void checkParam(BizInvalidReq request) {
        Asserts.notNull(request, "事件参数不能为空");
        Asserts.notEmpty(request.getEventName(), "事件名称不能为空");
        Asserts.notEmpty(request.getInvalidList(), "失效列表不能为空");
        for (InvalidDTO invalidDTO : request.getInvalidList()) {
            Asserts.notNull(invalidDTO.getWorkOrderId(), "失效工单id不能为空");
            if (Objects.isNull(request.getSecondState())) {
                Asserts.notNull(invalidDTO.getSecondState(), "失效子状态不能为空");
            }
            if (Objects.isNull(request.getEventType())) {
                Asserts.notNull(invalidDTO.getEventType(), "失效事件类型不能为空");
            }
            if (Objects.isNull(request.getContent())) {
                Asserts.notNull(invalidDTO.getContent(), "工单内容不能为空");
            }
        }
    }

    public List<BusinessEventRecordReq> createEventRecordReqList(List<BizInvalidResp> invalidRespList, BizInvalidReq request) {
        List<BusinessEventRecordReq> businessEventRecordReqs = new ArrayList<>();
        List<Long> ids = invalidRespList.stream().map(BizInvalidResp::getWorkOrderId).collect(Collectors.toList());
        List<WorkorderInfo> infos = workorderInfoService.getByIds(ids);
        Map<Long, InvalidDTO> map = request.getInvalidList().stream().collect(Collectors.toMap(InvalidDTO::getWorkOrderId, Function.identity()));
        for (WorkorderInfo workorderInfo : infos) {
            BusinessEventRecordReq businessEventRecordReq = eventRecordService.initRequestParam(workorderInfo);
            businessEventRecordReq.setEventType(BuriedPointEventType.WORK_ORDER_INVALID_EVENT.getCode());
            businessEventRecordReq.setEventTime(LocalDateTime.now());
            Optional.ofNullable(map.get(workorderInfo.getId())).map(InvalidDTO::getContent).map(WorkOrderContent::getReason).ifPresent(businessEventRecordReq::setEventReason);
            if (!Objects.equals(workorderInfo.getBelongUserId(), 0L)) {
                businessEventRecordReq.setEventUser(workorderInfo.getBelongUserId());
            }
            businessEventRecordReqs.add(businessEventRecordReq);
        }
        return businessEventRecordReqs;
    }
}
