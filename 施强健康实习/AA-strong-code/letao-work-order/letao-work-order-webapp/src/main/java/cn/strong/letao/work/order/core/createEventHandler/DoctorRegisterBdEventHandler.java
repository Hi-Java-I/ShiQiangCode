package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.leke.common.utils.StringUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DoctorRegisterEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Objects;

/**
 * @ClassName: DoctorRegisterBDEventHandler
 * @Description: 医生注册健管手动创建BD工单
 * @Author: yaofeng
 * @create: 2024-07-16 13:55
 **/
@Api("医生注册工单--BD")
@Component
@Slf4j
public class DoctorRegisterBdEventHandler extends CreateEventHandler<DoctorRegisterEventReq, Object> {

    @Resource
    private UserSelectFacade userSelectFacade;

    @Override
    public DoctorRegisterEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DoctorRegisterEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<DoctorRegisterEventReq, Object> event) {
        this.checkParam(event);
        DoctorRegisterEventReq request = event.request();
        HealthExtraInfo extraInfo = event.request().getExtraInfo();
        //通过erpid查询bd的用户中心id
        CommonUserInfo commonUserInfo = userSelectFacade.selectUserInfoByErpStaffSn(extraInfo.getErpSn());
        if (Objects.isNull(commonUserInfo)){
            log.error("bd的erpsn={}未查询到相关用户信息",extraInfo.getErpSn());
        }
        if (Objects.nonNull(hasRegisterWorkOrder(extraInfo.getUcDoctorId(),commonUserInfo.getUserId()))) {
            log.error("该医生已经存在医生注册成功工单，无法再次推送工单,医生id={},销售id={}",extraInfo.getUcDoctorId(),commonUserInfo.getUserId());
            return;
        }
        WorkorderInfo workorderInfo = createHealthBDWorkOrder(WorkOrderBusinessType.DOCTOR_REGISTER.getCode(), request.getSource(), request.getTitle(),
                request.getPriority(), request.getRemark(), request.getExtraInfo(), request.getRequestId(), commonUserInfo.getUserId());
        //保存工单流程
        saveWorkOrderProcess(workorderInfo, createWorkOrderLog(request.getContent(),request.getExtraInfo().getUcBDName()), WorkOrderEventType.DOCTOR_REGISTER_BD_EVENT, WorkOrderState.PENDING);
        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
        // 触发埋点事件
        savePointEvent(workorderInfo, request.getReason());
    }

    private WorkorderInfo hasRegisterWorkOrder(Long ucDoctorId,Long belongUserId) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("business_type", WorkOrderBusinessType.DOCTOR_REGISTER.getCode());
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("type",WorkOrderType.BD_REPLY.getCode());
        queryWrapper.eq("belong_user_id",belongUserId);
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<DoctorRegisterEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        DoctorRegisterEventReq request = event.request();
        Asserts.notNull(event.request(), "医生注册工单不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getAssistantDoctorGroupId(), "医生私聊群组id不能为空");
        Asserts.notEmpty(request.getExtraInfo().getWorkOrderTask(), "工单任务不能为空");
        Asserts.notEmpty(request.getExtraInfo().getErpSn(), "BDerpID不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "医生注册工单创建已经处理过了");
    }

    WorkorderInfo createHealthBDWorkOrder(Integer businessType, Integer source, String title, Integer priority, String remark,
                                          HealthExtraInfo healthExtraInfo, Long requestId, Long belongUserId) {
        WorkorderInfo workorderInfo = WorkOrderUtils.createEmptyWorkOrder(0L, WorkOrderType.BD_REPLY.getCode(), source, businessType);
        workorderInfo.setTitle(getReplyTitle(healthExtraInfo.getUcDoctorName(), businessType));
        if (Strings.isNotEmpty(title)) {
            workorderInfo.setTitle(title);
        }
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, priority);
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setBelongUserId(belongUserId);
        workorderInfo.setState(WorkOrderState.PENDING.getCode());
        workorderInfo.setRemark(StringUtils.isEmpty(remark) ? "" : remark);
        workorderInfo.setSource(WorkOrderSource.USER.getCode());
        workorderInfo.setParentId(healthExtraInfo.getParentWorkOrderId());
        if (requestId != null) {
            healthExtraInfo.setRequestId(requestId);
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
        }
        workorderInfoService.save(workorderInfo);
        log.info("工单创建成功，id={}", workorderInfo.getId());
        return workorderInfo;
    }
}
