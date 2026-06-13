package cn.strong.letao.work.order.facade;

import cn.strong.common.exception.ForbiddenException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.response.privatechat.PrivateChatContentResponse;
import cn.strong.letao.work.order.model.response.privatechat.SelectPrivateChatWorkOrderResponse;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.model.auth.BaseUserInfo;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/20 13:50.
 */
@Component
public class PrivateChatWorkOrderSelectFacade {
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private WorkorderProcessService workorderProcessService;

    public List<PrivateChatContentResponse> selectPrivateChatWorkOrderProcess(Long workOrderId, BaseUserInfo userInfo) {
        WorkorderInfo workorderInfo = workorderInfoService.getById(workOrderId);
        Asserts.notNullAndReturn(workorderInfo, "工单不存在:"+workOrderId);

        if (!workorderInfo.getBelongUserId().equals(userInfo.getUserId())) {
            throw new ForbiddenException();
        }

        if (!workorderInfo.getType().equals(WorkOrderType.BD_REPLY.getCode())) {
            workorderInfo = workorderInfoService.getById(workorderInfo.getParentId());
            Asserts.notNullAndReturn(workorderInfo, "工单不存在:"+workOrderId);
        }
        List<WorkorderInfo> children = workorderInfoService.getWorkOrderByParentId(workorderInfo.getId());
        Set<Long> ids = new HashSet<>();
        for (WorkorderInfo child : children) {
            ids.add(child.getId());
        }
        ids.add(workorderInfo.getId());

        List<WorkorderProcess> list = workorderProcessService.selectByWorkOrderIds(ids);
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream()
                .sorted(Comparator.comparing(WorkorderProcess::getCreatedOn))
                .map(this::convert).collect(Collectors.toList())
                ;
    }

    private PrivateChatContentResponse convert(WorkorderProcess process) {
        PrivateChatContentResponse response = JsonUtils.parseObject(process.getContent(), PrivateChatContentResponse.class);
        List<PrivateChatContentResponse.Message> messages = response.getMessages();
        if (messages != null) {
            response.setMessages(messages.stream().sorted(Comparator.comparing(PrivateChatContentResponse.Message::getCreateTime))
                    .collect(Collectors.toList()));
        }

        response.setTitle(process.getProcessTitle());
        response.setState(process.getProcessState());
        response.setSubState(process.getSubState());
        response.setCreateTime(process.getCreatedOn());
        return response;
    }

    public SelectPrivateChatWorkOrderResponse selectWorkOrderDetail(Long workOrderId, BaseUserInfo userInfo) {
        WorkorderInfo info = workorderInfoService.getById(workOrderId);
        Asserts.notNullAndReturn(info, "工单不存在"+workOrderId);
        if (!info.getBelongUserId().equals(userInfo.getUserId())) {
            throw new ForbiddenException();
        }
        SelectPrivateChatWorkOrderResponse response = new SelectPrivateChatWorkOrderResponse();
        response.setSessionId(getSessionId(info));
        return WorkOrderUtils.convertDetail(info, response);
    }

    public String getSessionId(WorkorderInfo info) {
        if (info.getType().equals(WorkOrderType.BD_REPLY.getCode()) || info.getType().equals(WorkOrderType.DA_FOLLOW.getCode())) {
            List<WorkorderProcess> processes = workorderProcessService.selectByWorkOrderIds(Collections.singleton(info.getId()));
            for (WorkorderProcess process : processes) {
                PrivateChatContentResponse content = JsonUtils.parseObject(process.getContent(), PrivateChatContentResponse.class);
                if (content != null && content.getSessionId() != null) {
                    return content.getSessionId();
                }
            }
        }
        return null;
    }


}
