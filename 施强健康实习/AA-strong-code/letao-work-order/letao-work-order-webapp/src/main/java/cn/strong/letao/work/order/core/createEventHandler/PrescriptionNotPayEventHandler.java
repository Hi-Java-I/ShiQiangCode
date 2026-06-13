package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.dao.mybatis.WorkorderInfoPostGreMapper;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.PrescriptionNotPayEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Objects;

/**
 * 处方未购买事件--BD触发
 * @author wangjie
 */
@Component
@Slf4j
public class PrescriptionNotPayEventHandler extends CreateEventHandler<PrescriptionNotPayEventReq,Object>{
    
    @Resource
    private UserSelectFacade userSelectFacade;
    @Resource
    private WorkorderInfoPostGreMapper workorderInfoPostGreMapper;

    /**
     * 工单超时时间:单位(分钟)
     */
    @Value("${work.order.toBePay.timeoutTime:2}")
    private Integer timeoutTime;

    @Override
    public PrescriptionNotPayEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,PrescriptionNotPayEventReq.class);
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<PrescriptionNotPayEventReq, Object> event) {
        checkParam(event);
        PrescriptionNotPayEventReq requestDto = event.request();
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(requestDto.getBelongUserErpSn());
        Long userId = userInfo.getUserId();

        distributedLockUtil.run(() -> doHandle(event, userId), WorkOrderEventConst.PRESCRIPTION_NOT_PAY_EVENT + ":" + requestDto.getExtraInfo().getPrescriptionId());
    }

    private void doHandle(WorkOrderEvent<PrescriptionNotPayEventReq, Object> event, Long userId) {
        PrescriptionNotPayEventReq request = event.request();

        HealthExtraInfo extraInfo = request.getExtraInfo();
        WorkorderInfo toBePayBdWorkOrder = getToBePayWorkOrder(extraInfo.getUcPatientId(), extraInfo.getUcDoctorId(), extraInfo.getPrescriptionId());
        if(Objects.nonNull(toBePayBdWorkOrder)) {
            log.warn("待支付工单已存在, 不再生成工单");
            return;
        }

        //创建工单
        WorkorderInfo workorderInfo = WorkOrderUtils.
                createEmptyWorkOrder(0L, WorkOrderType.AGENT.getCode(), request.getSource(), WorkOrderBusinessType.TO_BE_PAY.getCode());
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            saveWorkOrder(workorderInfo, request, userId);
            //工单流程记录
            String processTitle = ProcessTitleConstant.BD_TO_BE_PAY_CREATE;
            globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, createWorkOrderLog(request.getContent(), extraInfo.getUcBDName()), WorkOrderEventType.PRESCRIPTION_NOT_PAY_EVENT, WorkOrderState.PENDING, processTitle);
            // 触发埋点事件
            savePointEvent(workorderInfo, request.getReason());
        });

        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
    }

    public WorkorderInfo getToBePayWorkOrder(Long ucPatientId, Long ucDoctorId, Long prescriptionId) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("extra_info_prescriptionId", prescriptionId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.TO_BE_PAY.getCode());
        queryWrapper.eq("type", WorkOrderType.AGENT.getCode());
        queryWrapper.select("id");
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void saveWorkOrder(WorkorderInfo workorderInfo, PrescriptionNotPayEventReq request, Long userId)  {
        workorderInfo.setTitle(getReplyTitle(request.getExtraInfo().getUcPatientName(),WorkOrderBusinessType.TO_BE_PAY.getCode()));
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, request.getPriority());
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setSource(request.getSource());
        workorderInfo.setBelongUserId(userId);
        workorderInfo.setState(WorkOrderState.PENDING.getCode());
        workorderInfo.setParentId(0L);
        workorderInfo.setTimeoutTime(DateUtil.dateToLocalDateTime(DateUtil.addMinutes(timeoutTime)));
        workorderInfo.setRemark(Strings.isEmpty(request.getRemark()) ? "" : request.getRemark());
        //设置扩展信息字段
        request.getExtraInfo().setErpSn(request.getBelongUserErpSn());
        request.getExtraInfo().setRequestId(request.getRequestId());
        workorderInfo.setExtraInfo(JsonUtils.toJSONString(request.getExtraInfo()));
        workorderInfoService.save(workorderInfo);
        log.info("待支付工单创建成功，id={}", workorderInfo.getId());
    }

    private void checkParam(WorkOrderEvent<PrescriptionNotPayEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        PrescriptionNotPayEventReq request = event.request();
        Asserts.notNull(request,"待支付事件不能为空");
        Asserts.notNull(request.getExtraInfo(),"待支付事件extraInfo不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "医生ucId不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "患者ucId信息不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        String erpSn = request.getBelongUserErpSn();
        Asserts.notNull(erpSn, "erpSn不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"待支付工单创建已经处理过了");
    }
}
