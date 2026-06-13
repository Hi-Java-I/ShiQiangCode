package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.enums.CommonErrorCode;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.oaworkflow.OaWorkflowFacade;
import cn.strong.letao.work.order.facade.oaworkflow.model.OaWorkflowCreateProcessContext;
import cn.strong.letao.work.order.model.request.create.OaWorkflowCreateEventReq;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * oa 工作流工单-新增
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/12 上午10:30
 */
@Slf4j
@Component
public class OaWorkflowCreateEventHandler extends CreateEventHandler<OaWorkflowCreateEventReq, Object> {

    @Resource
    private OaWorkflowFacade oaWorkflowFacade;

    @Override
    public OaWorkflowCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, OaWorkflowCreateEventReq.class);
    }

    // 均为远程调用无需开启事务, 后续若持久化, 需要再次开启
    // @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(WorkOrderEvent<OaWorkflowCreateEventReq, Object> event) {
        OaWorkflowCreateEventReq createEventReq = event.request();
        log.info("新增OA流程工单: event={}", JSON.toJSONString(createEventReq));
        OaWorkflowCreateProcessContext context = new OaWorkflowCreateProcessContext()
                .setCreateEventReq(createEventReq);
        context.setOperateErpSn(createEventReq.getOperateErpSn())
                .setWorkflowCode(createEventReq.getWorkflowCode());
        oaWorkflowFacade.create(context);
        if (context.isSuccess()) {
            event.response(context.getResponse());
            return;
        }
        throw new BusinessRequestException(CommonErrorCode.SYSTEM_ERROR.getCode(), String.valueOf(context.getErrorMessage()));
    }

}
