package cn.strong.letao.work.order.core.createEventHandler;

import cn.hutool.core.util.StrUtil;
import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.component.CreateAgencyEvent;
import cn.strong.letao.work.order.component.Params;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.consts.WorkOrderConst;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.create.CreatePrivateChatWorkOrderReq;
import cn.strong.letao.work.order.utils.TimeUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.alibaba.excel.util.StringUtils;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.redisson.api.RLock;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 患者第一条消息间15分钟无人回复
 * 产生私聊--回复工单
 * @author wangjie
 */
@Api("私聊未回复事件处理器")
@Component
@Slf4j
public class PrivateNoReplyEventHandler extends CreateEventHandler<CreatePrivateChatWorkOrderReq, Object> {

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Resource
    private UserSelectFacade userSelectFacade;

    @Override
    public CreatePrivateChatWorkOrderReq parseRequest(String request) {
        return JsonUtils.parseObject(request, CreatePrivateChatWorkOrderReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<CreatePrivateChatWorkOrderReq, Object> event) {
        Asserts.notNull(event);
        CreatePrivateChatWorkOrderReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getExtraInfo(),"扩展信息不能为空");
        //获取当前医生-患者 存在处理中所有类型的工单
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "患者信息不能为空");
        String erpSn = request.getBelongUserErpSn();
        Asserts.notNull(erpSn, "erpSn不能为空");
        Asserts.notNull(request.getSource(), "工单来源不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
        //针对医患+工单类型增加幂等
        String key = request.getExtraInfo().getUcDoctorId() + StrUtil.UNDERLINE + request.getExtraInfo().getUcPatientId() + StrUtil.UNDERLINE + WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode();
        RLock rLock = globalCommonEventHandler.idempotentOnlyCheck(key, WorkOrderConst.LOCK_WAIT_SECONDS, WorkOrderConst.LOCK_LEASE_SECONDS);
        Asserts.isTrue(globalCommonEventHandler.idempotentCheck(key,WorkOrderConst.PRIVATGROUP_LOCK_TIME), "医患已经在处理了");
        try {
            dealPrivateNoReply(event, request, erpSn);
        } finally {
            globalCommonEventHandler.unLockKey(rLock);
        }

    }

    private void dealPrivateNoReply(WorkOrderEvent<CreatePrivateChatWorkOrderReq, Object> event, CreatePrivateChatWorkOrderReq request, String erpSn) {
        //医生-患者是否存在 待分配、待处理、处理中、已过期的私聊工单
        Set<Integer> stateSet = globalCommonEventHandler.getNoCompleteState();
        long count = workorderInfoService.getWorkOrderCountByUserId(request.getExtraInfo().getUcDoctorId(),
                request.getExtraInfo().getUcPatientId(), stateSet, WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(),null);
        if (count > 0) {
            log.info("存在 待分配/待处理/处理中/已过期的私聊工单,不需要生成新工单，医生id:{},患者id：{}", request.getExtraInfo().getUcDoctorId(), request.getExtraInfo().getUcPatientId());
            return;
        }
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(erpSn);
        //生成私聊--回复工单
        WorkorderInfo workorderInfo = WorkOrderUtils.createEmptyWorkOrder(null, WorkOrderType.BD_REPLY.getCode(),
                request.getSource(), WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
        saveWorkOrder(workorderInfo, request, userInfo);

        //储存聊天记录
        saveWorkOrderProcess(workorderInfo, request, WorkOrderEventType.PRIVATE_NO_REPLY_EVENT, WorkOrderState.PENDING, request.getExtraInfo().getUcBDName());

        //私聊工单创建的时候需要，增加部门的工单记录表
        saveWorkOrderDept(workorderInfo, WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT, userInfo, erpSn);

        //消息代办发送
        sendCreateBdWorkOrderTodo(workorderInfo);
        //异步通知-健康
        bdWorkOrderCreateNotice(request.getBelongUserErpSn());
        // 触发埋点事件
        savePointEvent(workorderInfo, request.getReason());
        event.response(workorderInfo.getId());
    }

    public WorkorderProcess saveWorkOrderProcess(WorkorderInfo info, CreatePrivateChatWorkOrderReq request,
                                                 WorkOrderEventType eventType, WorkOrderState eventState,String bdName) {
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType.getCode());
        process.setProcessState(eventState.getCode());
        if(Objects.nonNull(request.getContent())){
            WorkOrderContent.User user = request.getContent().getUser();
            process.setUserInfo(user==null?"{}":JsonUtils.toJSONString(user));
            process.setContent(JsonUtils.toJSONString(createWorkOrderLog(request.getContent(),bdName)));
        }else {
            process.setUserInfo("{}");
            process.setContent("{}");
        }
        process.setSubState("{}");
//        String patientName = WorkOrderUtils.renamePatientName(request.getExtraInfo().getUcPatientName());
//        String processTitle=String.format(ProcessTitleConstant.PRIVATE_BD_CREATE,patientName,request.getExtraInfo().getUcBDName());
        String processTitle = ProcessTitleConstant.BD_PRIVATE_CREATE;
        process.setProcessTitle(processTitle);
        workorderProcessService.save(process);
        return process;
    }

    /**
     * 保存聊天工单（私聊未回复事件）
     */
    private void saveWorkOrder(WorkorderInfo workorderInfo, CreatePrivateChatWorkOrderReq request, CommonUserInfo userInfo){
        WorkOrderPriority priority = workOrderProperties.getBdReplyPriority();
        String title=getTitle(request);
        workorderInfo.setTitle(title);
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, request.getPriority());
        workorderInfo.setPriority(priorityCode == null ? priority.getCode() : priorityCode.getCode());
        workorderInfo.setSource(request.getSource());
        workorderInfo.setBelongUserId(userInfo.getUserId());
        workorderInfo.setState(WorkOrderState.PENDING.getCode());
        workorderInfo.setStartTime(LocalDateTime.now());
//        workorderInfo.setTimeoutTime(DateUtil.tomorrowLocalDateStartTime());
        workorderInfo.setTimeoutTime(LocalDateTime.now().plusHours(1L));

        workorderInfo.setParentId(0L);
        workorderInfo.setRemark(Strings.isEmpty(request.getRemark()) ? "" : request.getRemark());
        request.getExtraInfo().setErpSn(request.getBelongUserErpSn());
        request.getExtraInfo().setRequestId(request.getRequestId());
        workorderInfo.setExtraInfo(JsonUtils.toJSONString(request.getExtraInfo()));
        workorderInfoService.save(workorderInfo);
        log.info("工单创建成功，id={}", workorderInfo.getId());
    }

    private String getTitle(CreatePrivateChatWorkOrderReq request) {
        String workOrderName= WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getName();
        // 设置工单标题
        String titleTemplate = workOrderProperties.getContentTemplate().getReplyTitleTemplate();
        String ucPatientName = request.getExtraInfo().getUcPatientName();
        if (StringUtils.isNotBlank(ucPatientName)) {
            String rename = WorkOrderUtils.renamePatientName(ucPatientName);
            return String.format(titleTemplate, rename)+workOrderName;
        } else {
            return workOrderProperties.getContentTemplate().getNoNameReplyTitleTemplate()+workOrderName;
        }
    }

    /**
     * 消息代办发送
     */
    private void sendCreateBdWorkOrderTodo(WorkorderInfo info) {
        log.info("准备工单消息代办，workOrderId={},type={},userId={}", info.getId(), info.getType(), info.getBelongUserId());
        HealthExtraInfo extraInfo = JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);

        String sessionId = extraInfo.getAssistantPatientGroupId();
        //超过多少时间没有回复(15分钟)s
        long expireTime = 15 * 60L;
        CreateAgencyEvent createAgencyEvent = new CreateAgencyEvent(info)
                .setAgencyType(info.getType())
                .setWorkOrderId(info.getId())
                .setUserIds(info.getBelongUserId())
                .setParams(
                        Params.create()
                                .setUsername(WorkOrderUtils.renamePatientName(extraInfo.getUcPatientName()))
                                .setSessionId(sessionId)
                                .setExpiretime(TimeUtil.getText(expireTime))
                                .getParamMap()
                );
        applicationEventPublisher.publishEvent(createAgencyEvent);
    }

}
