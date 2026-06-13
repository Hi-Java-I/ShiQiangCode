package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DoctorRegisterEventReq;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @ClassName: DoctorRegisterEventHandler
 * @Description: 医生注册系统自动创建健管工单
 * @Author: yaofeng
 * @create: 2024-07-15 10:23
 **/
@Api("医生注册工单--健管")
@Component
@Slf4j
public class DoctorRegisterAssistantEventHandler extends CreateEventHandler<DoctorRegisterEventReq, Object> {

    @Override
    public DoctorRegisterEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DoctorRegisterEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<DoctorRegisterEventReq, Object> event) {
        this.checkParam(event);
        DoctorRegisterEventReq request = event.request();
        HealthExtraInfo extraInfo = event.request().getExtraInfo();
        if (Objects.nonNull(hasRegisterWorkOrder(extraInfo.getUcDoctorId()))) {
            log.warn("医生注册工单已存在, 不再生成工单,用户中心医生ID={}",extraInfo.getUcDoctorId());
            return;
        }
        //生成工单
        WorkorderInfo workorderInfo = createHealthWorkOrder(WorkOrderBusinessType.DOCTOR_REGISTER.getCode(), request.getSource(), request.getTitle(),
                request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workorderInfo, addWorkOrderLog(request.getContent()), WorkOrderEventType.DOCTOR_REGISTER_ASSISTANT_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workorderInfo, request.getReason());
        event.response(workorderInfo.getId());
    }

    private WorkorderInfo hasRegisterWorkOrder(Long ucDoctorId) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("business_type", WorkOrderBusinessType.DOCTOR_REGISTER.getCode());
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<DoctorRegisterEventReq, Object> event) {
        Asserts.notNull(event, "医生注册事件不能为空");
        Asserts.notNull(event.request(), "医生注册工单不能为空");
        DoctorRegisterEventReq request = event.request();
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getAssistantDoctorGroupId(), "医生私聊群组id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "医生注册工单创建已经处理过了");
    }

    /**
     * 创建医助工单
     */
    @Override
    WorkorderInfo createHealthWorkOrder(Integer businessType, Integer source, String title, Integer priority, String remark,
                                        HealthExtraInfo healthExtraInfo,Long requestId){

        WorkorderInfo workorderInfo = WorkOrderUtils.createEmptyWorkOrder(0L, WorkOrderType.DA_FOLLOW.getCode(), source, businessType);
        workorderInfo.setTitle(getReplyTitle(healthExtraInfo.getUcPatientName(),businessType));
        if (Strings.isNotEmpty(title)) {
            workorderInfo.setTitle(title);
        }
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, priority);
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setBelongUserId(0L);
        workorderInfo.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());
        workorderInfo.setRemark(remark==null ? "" : remark);
        workorderInfo.setSource(WorkOrderSource.SYSTEM.getCode());
        if (requestId!=null) {
            healthExtraInfo.setRequestId(requestId);
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
        }
        workorderInfoService.save(workorderInfo);
        log.info("工单创建成功，id={}", workorderInfo.getId());
        return workorderInfo;
    }

}
