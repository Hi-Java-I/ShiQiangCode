package cn.strong.letao.work.order.component;

import cn.strong.common.base.Result;
import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.letao.msg.center.constants.MsgCategoryEnum;
import cn.strong.letao.msg.center.constants.MsgSourceEnum;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.msg.center.model.request.AddExtMsgRequest;
import cn.strong.letao.msg.center.model.request.OptMsgRequest;
import cn.strong.letao.msg.center.remote.api.MsgUserRemoteApi;
import cn.strong.letao.work.order.constants.CustomMsgTitle;
import cn.strong.letao.work.order.constants.WorkOrderAgencyContent;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.utils.CustomWorkOrderUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 消息代办相关处理
 *
 * @author: dongzhengbei
 * @since: 2022.07.18 09:56
 */
@Slf4j
@Component
public class MsgComponent implements ApplicationListener {

    public static final String SOURCE_PREFIX = "来自";

    @DubboReference
    private MsgUserRemoteApi msgUserRemoteApi;

    @Autowired
    private StringRedisTemplate redisTemplate;


    //1. 发送待处理的代办
    public Result<Boolean> sendPendingAgency(CreateAgencyEvent data) {
        log.info("发送待处理待办消息, data={}", data.toString());
        Asserts.isTrue(data.paramNotNull(), "发送待处理待办消息缺少必要参数");
        // 对跟进工单暂不处理
        WorkOrderAgencyContent agencyContent = BaseCode.getByCode(WorkOrderAgencyContent.class, data.getAgencyType());
        if (Optional.ofNullable(agencyContent).isPresent()) {
            AddExtMsgRequest req = setAgencyReq(agencyContent, data);
            req.setCategory(MsgCategoryEnum.AGENCY.getCode());
            req.setMsgSource(MsgSourceEnum.WORK_ORDER.getCode());
            req.setMsgStatus(MsgStatusEnum.PENDING.getCode());
            try {
                Result<Boolean> result = msgUserRemoteApi.addMsg(req);

                if (Objects.equals(WorkOrderType.CUSTOM.getCode(), data.getAgencyType())) { // 自定义工单
                    CustomWorkOrderUtil.setCache(data.getWorkOrderId(), data.getStateCode(), req.getUserIdList(), req.getMsgKey());
                }
                return result;
            } catch (Exception e) {
                log.warn("发送待处理待办消息失败，原因：{}", e.getMessage());
                return Result.error(e.getMessage());
            }
        }
        return Result.ok("暂不发送该类型待办消息");
    }

    /**
     * 异常待办消息文案
     * @param data
     * @param defaultTitle
     */
    private String agencyMsgTitle(CreateAgencyEvent data, String defaultTitle) {
        // 自定义工单异常消息文案
        if (Objects.equals(WorkOrderType.CUSTOM.getCode(), data.getAgencyType())) {
            if (Objects.equals(WorkOrderState.EXPIRED.getCode(), data.getStateCode())) {
                return CustomMsgTitle.TIMEOUT_MSG_TITLE;
            } else if (Objects.equals(WorkOrderState.DENY.getCode(), data.getStateCode())) {
                return CustomMsgTitle.DENY_MSG_TITLE;
            }
        }

        return defaultTitle;
    }

    private AddExtMsgRequest setAgencyReq(WorkOrderAgencyContent agencyContent, CreateAgencyEvent event) {
        event.getParams().put("workOrderId", event.getWorkOrderId() + "");
        AddExtMsgRequest req = new AddExtMsgRequest();
        req.setUserIdList(event.getUserIds());
        if (Objects.isNull(event.getMsgKey())) {
            req.setMsgKey("" + event.getWorkOrderId());
        } else {
            req.setMsgKey(event.getMsgKey());
        }
        req.setPhoneHref(replaceParams(agencyContent.getPhoneHref(), event));
        req.setMsgTitle(replaceParams(agencyMsgTitle(event, agencyContent.getTitle()), event));
        req.setMsgContent(replaceParams(agencyContent.getContent(), event));
        Map<String, Object> msgExt = new HashMap<>();
        msgExt.put("extType", event.getAgencyType());
        msgExt.put("extBusinessType", agencyContent.getBusinessType());
        msgExt.put("extTypeStr", agencyContent.getName());
        msgExt.put("phoneMsgTitle", replaceParams(agencyContent.getPhoneTitle(), event));
        msgExt.put("phoneSessionHref", replaceParams(agencyContent.getPhoneSessionHref(), event));
        msgExt.put("extSourceName", SOURCE_PREFIX + event.getSourceName());
        msgExt.put("extBusinessId", event.getWorkOrderId() + "");
        if (StringUtils.isNotBlank(event.getStateName())) {
            msgExt.put("extStateName", event.getStateName());
        }
        req.setMsgExt(msgExt);
        req.setWebHref(replaceParams(agencyContent.getWebHref(), event));
        req.setPhoneHref(replaceParams(agencyContent.getPhoneHref(), event));
        return req;
    }

    private String replaceParams(String content, CreateAgencyEvent data) {
        //1. 确定待拼接参数
        String[] first = content.split("\\$");
        // 大于1说明有分割到
        if (first.length > 1) {
            //过滤非{开始的字符串，去除}后面的部分
            for (String v : first) {
                if (!v.startsWith("{")) {
                    continue;
                }
                String name = v.substring(1, v.indexOf("}"));
                String param = data.getParams().get(name);
                Asserts.notNull(param,"参数集中缺少必要参数");
                content = content.replace("${" + name + "}", param);
            }
        }
        return content;
    }


    //2. 更新代办状态
    public Result<Boolean> updAgencyStatus(UpdateAgencyEvent data) {
        log.info("更新待办消息, data={}", data.toString());
        Asserts.isTrue(data.paramNotNull(), "更新待办消息缺少必要参数");
        //对跟进工单暂不处理
        OptMsgRequest req = new OptMsgRequest();
        if (Objects.isNull(data.getMsgKey())) {
            req.setMsgKey("" + data.getWorkOrderId());
        } else {
            req.setMsgKey(data.getMsgKey());
        }
        req.setMsgStatus(MsgStatusEnum.FINISHED.getCode());
        if (data.getStatus() != null) {
            req.setMsgStatus(data.getStatus());
        }
        req.setUserIdList(data.getUserIds());
        req.setMsgSource(MsgSourceEnum.WORK_ORDER.getCode());
        try {
            Result<Boolean> result = msgUserRemoteApi.optMsgStatus(req);
            // 自定义工单
            if (Objects.equals(WorkOrderType.CUSTOM.getCode(), data.getAgencyType())) {
                Integer msgStatus = req.getMsgStatus();
                // 消息变为删除或完成时删除缓存
                if (Objects.equals(MsgStatusEnum.DELETED.getCode(), msgStatus) || Objects.equals(MsgStatusEnum.FINISHED.getCode(), msgStatus)) {
                    CustomWorkOrderUtil.deleteCache(data.getWorkOrderId(), data.getStateCode(), req.getUserIdList());
                }
            }

            return result;

        } catch (Exception e) {
            log.warn("更新待办消息失败，原因：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        if (event instanceof CreateAgencyEvent) {
            log.info("发送待处理的工单待办消息.....");
            sendPendingAgency((CreateAgencyEvent) event);
        } else if (event instanceof UpdateAgencyEvent) {
            log.info("更新工单待办消息状态.....");
            updAgencyStatus((UpdateAgencyEvent) event);
        }
    }
}
