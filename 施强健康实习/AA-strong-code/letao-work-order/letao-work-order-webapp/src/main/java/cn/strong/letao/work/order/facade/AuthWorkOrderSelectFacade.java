package cn.strong.letao.work.order.facade;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.exception.ForbiddenException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.auth.AuthContentResponse;
import cn.strong.letao.work.order.model.response.auth.SelectAuthWorkOrderResponse;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.model.auth.BaseUserInfo;
import com.google.common.collect.Sets;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/20 13:50.
 */
@Component
public class AuthWorkOrderSelectFacade {

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private WorkorderProcessService workorderProcessService;

    @Resource
    private WorkOrderSelectFacade workOrderSelectFacade;

    @Resource
    private UserSelectFacade userSelectFacade;



    public SelectAuthWorkOrderResponse selectWorkOrderDetail(Long workOrderId, BaseUserInfo userInfo) {
        WorkorderInfo info = workorderInfoService.getById(workOrderId);
        Asserts.notNullAndReturn(info, "工单不存在");
        if (!info.getBelongUserId().equals(userInfo.getUserId()) && !info.getCreatedBy().equals(userInfo.getUserId())) {
            throw new ForbiddenException();
        }
        SelectAuthWorkOrderResponse response = new SelectAuthWorkOrderResponse();
        HealthExtraInfo healthExtraInfo= JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
        if (Objects.nonNull(healthExtraInfo)) {
            response.setSessionId(healthExtraInfo.getAssistantPatientGroupId());
            response.setDoctorId(healthExtraInfo.getDoctorId());
            response.setPatientId(healthExtraInfo.getPatientId());
        }

        WorkOrderUtils.convertDetail(info, response);
        response.setBusinessTypeName(BaseCode.getByCode(WorkOrderBusinessType.class,info.getBusinessType()).getName());
        // 自定义工单需要展示附件信息和工单接收人名称
        if (Objects.equals(info.getType(), WorkOrderType.CUSTOM.getCode())) {
            response.setExtraInfo(info.getExtraInfo());

            Set<Long> userIds = Sets.newHashSet(info.getBelongUserId(), info.getCreatedBy());
            Map<Long, String> userIdAndNameMap = userSelectFacade.getUserIdAndNameMap(userIds);

            response.setBelongUserName(userIdAndNameMap.get(info.getBelongUserId()));
            response.setSourceUserName(userIdAndNameMap.get(info.getCreatedBy()));

            workOrderSelectFacade.setHasExpired(info);
            response.setHasExpired(info.getHasExpired());
        }

        return response;
    }

    public List<AuthContentResponse> selectWorkOrderProcessRecord(Long workOrderId, BaseUserInfo userInfo) {
        WorkorderInfo workorderInfo = workorderInfoService.getById(workOrderId);
        Asserts.notNullAndReturn(workorderInfo, "工单不存在");

        if (!workorderInfo.getBelongUserId().equals(userInfo.getUserId()) && !workorderInfo.getCreatedBy().equals(userInfo.getUserId())) {
            throw new ForbiddenException();
        }

        if (!workorderInfo.getType().equals(WorkOrderType.BD_REPLY.getCode()) && !workorderInfo.getType().equals(WorkOrderType.CUSTOM.getCode())) {
            workorderInfo = workorderInfoService.getById(workorderInfo.getParentId());
            Asserts.notNull(workorderInfo, "工单不存在");
        }
        List<WorkorderInfo> children = workorderInfoService.getWorkOrderByParentId(workorderInfo.getId());
        Set<Long> ids = new HashSet<>();
        for (WorkorderInfo child : children) {
            ids.add(child.getId());
        }
        ids.add(workorderInfo.getId());

        List<WorkorderProcess> list = workorderProcessService.selectByWorkOrderIds(ids);
        // 新增逻辑：待分配的工单信息不展示出来
        list = list.stream().filter(e -> !Objects.equals(WorkOrderState.TO_BE_ALLOCATE.getCode(), e.getProcessState())
                && !Objects.equals(WorkOrderState.DELETED.getCode(), e.getProcessState())).collect(Collectors.toList());
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        List<AuthContentResponse> resultList = list.stream()
                .sorted(Comparator.comparing(WorkorderProcess::getCreatedOn))
                .map(this::convert).collect(Collectors.toList());

        Collection<WorkorderInfo> workOrderInfos = org.apache.commons.collections4.CollectionUtils.union(children, Collections.singletonList(workorderInfo));
        Map<Long, Integer> workOrderIdAndBusinessTypeMap = CollectionUtils.toMap(workOrderInfos, WorkorderInfo::getId, WorkorderInfo::getBusinessType);
        resultList.forEach(e -> e.setBusinessType(workOrderIdAndBusinessTypeMap.get(e.getWorkorderId())));

        return resultList;
    }

    private AuthContentResponse convert(WorkorderProcess process) {
        AuthContentResponse response = null;
        if (Objects.equals(WorkOrderType.CUSTOM.getCode(), process.getWorkorderType())) {
            response = new AuthContentResponse();
            response.setContent(process.getContent());
        } else {
            response = JsonUtils.parseObject(process.getContent(), AuthContentResponse.class);
            List<AuthContentResponse.Message> messages = response.getMessages();
            if (messages != null) {
                response.setMessages(messages.stream().sorted(Comparator.comparing(AuthContentResponse.Message::getCreateTime))
                        .collect(Collectors.toList()));
            }
        }

        response.setTitle(process.getProcessTitle());
        response.setState(process.getProcessState());
        response.setSubState(process.getSubState());
        response.setCreateTime(process.getCreatedOn());
        response.setWorkorderId(process.getWorkorderId());
        response.setType(process.getWorkorderType());
        response.setProcessEventType(process.getProcessEventType());
        return response;
    }

}
