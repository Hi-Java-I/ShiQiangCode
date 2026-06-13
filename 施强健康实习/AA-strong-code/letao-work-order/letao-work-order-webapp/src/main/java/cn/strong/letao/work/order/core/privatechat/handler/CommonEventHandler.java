package cn.strong.letao.work.order.core.privatechat.handler;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.time.DateHelper;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.erp.query.model.DptLeaderInfo;
import cn.strong.erp.query.remote.api.StructureRemoteApi;
import cn.strong.letao.user.center.remote.api.ErpRemoteApi;
import cn.strong.letao.work.order.component.CreateAgencyEvent;
import cn.strong.letao.work.order.component.Params;
import cn.strong.letao.work.order.component.UpdateAgencyEvent;
import cn.strong.letao.work.order.config.WorkOrderProperties;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.privatechat.PrivateChatWorkOrderEventHandler;
import cn.strong.letao.work.order.dao.mybatis.WorkorderInfoMapper;
import cn.strong.letao.work.order.facade.PrivateChatWorkOrderSelectFacade;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.*;
import cn.strong.letao.work.order.model.request.prviatechat.CreatePrivateChatWorkOrderRequest;
import cn.strong.letao.work.order.model.request.prviatechat.PrivateChatContent;
import cn.strong.letao.work.order.service.*;
import cn.strong.letao.work.order.utils.TimeUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.logging.log4j.util.Strings;
import org.springframework.context.ApplicationEventPublisher;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/15 14:57.
 */
@Slf4j
public abstract class CommonEventHandler<REQ, RESP> implements PrivateChatWorkOrderEventHandler<REQ, RESP> {

    @Resource
    protected WorkorderInfoService workorderInfoService;
    @Resource
    protected WorkorderProcessService workorderProcessService;
    @Resource
    protected ApplicationEventPublisher applicationEventPublisher;
    @Resource
    protected UserSelectFacade userSelectFacade;


    /**
     * 更新消息代办状态为已处理
     *
     * @param info 工单信息
     */
    void sendMessageSetTodoFinish(WorkorderInfo info) {
        log.info("准备更新workOrderId={},type={},userId={}的消息代办状态变为已完成", info.getId(), info.getType(), info.getBelongUserId());
        UpdateAgencyEvent updateAgencyEvent = new UpdateAgencyEvent(info)
                .setAgencyType(info.getType())
                .setUserIds(info.getBelongUserId())
                .setWorkOrderId(info.getId());
        applicationEventPublisher.publishEvent(updateAgencyEvent);
    }

    /**
     * 获取workOrder中的扩展信息
     */
    protected CreatePrivateChatWorkOrderRequest.ExtraInfo getExtraInfo(WorkorderInfo info) {
        if (info.getExtraInfo().length() == 0 || (!info.getType().equals(WorkOrderType.BD_REPLY.getCode()) && !info.getType().equals(WorkOrderType.DA_FOLLOW.getCode()))) {
            return new CreatePrivateChatWorkOrderRequest.ExtraInfo();
        }
        return JsonUtils.parseObject(info.getExtraInfo(), CreatePrivateChatWorkOrderRequest.ExtraInfo.class);
    }

}
