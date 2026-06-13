package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.CreateEventHandler;
import cn.strong.letao.work.order.core.mq.dto.OaWorkflowOrderCompleteDto;
import cn.strong.letao.work.order.facade.oaworkflow.common.util.OaWorkflowUtil;
import cn.strong.letao.work.order.model.request.complete.OaWorkflowCompleteEventReq;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * oa 工作流工单-结束
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/12 上午10:30
 */
@Slf4j
@Component
public class OaWorkflowCompleteEventHandler extends CreateEventHandler<OaWorkflowCompleteEventReq, Boolean> {

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Override
    public OaWorkflowCompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, OaWorkflowCompleteEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<OaWorkflowCompleteEventReq, Boolean> event) {
        log.info("oa流程工单完成: event={}", JSON.toJSONString(event.request()));
        sendNotice(event.request());
        event.response(true);
    }

    private void sendNotice(OaWorkflowCompleteEventReq param) {
        OaWorkflowOrderCompleteDto message = new OaWorkflowOrderCompleteDto()
                .setApproval(param.getIsApproval())
                .setOaWorkflowId(param.getWorkflowId())
                .setExtraParams(param.getExtraParams())
                .setWorkflowCode(param.getWorkflowCode());
        rocketMQTemplate.syncSend(OaWorkflowUtil.MQ_DESTINATION, message);
    }
}
