package cn.strong.letao.work.order.core.queryEventHandler;

import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.Result;
import cn.strong.common.enums.CommonErrorCode;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.CreateEventHandler;
import cn.strong.letao.work.order.facade.oaworkflow.api.OaFormApi;
import cn.strong.letao.work.order.facade.oaworkflow.common.constant.WorkflowStatusEnum;
import cn.strong.letao.work.order.facade.oaworkflow.common.util.OaWorkflowUtil;
import cn.strong.letao.work.order.model.request.query.OaWorkflowStatusQueryEventReq;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * oa 工作流工单-状态查询
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/12 上午10:30
 */
@Slf4j
@Component
public class OaWorkflowStatusQueryEventHandler extends CreateEventHandler<OaWorkflowStatusQueryEventReq, Map<Long, String>> {

    @Override
    public OaWorkflowStatusQueryEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, OaWorkflowStatusQueryEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<OaWorkflowStatusQueryEventReq, Map<Long, String>> event) {
        OaWorkflowStatusQueryEventReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        log.info("oa流程工单状态查询: request={}", JSON.toJSONString(request));
        if (CollUtil.isEmpty(request.getWorkflowIds())) {
            throw new ParamValiateException("流程 id 为空");
        }
        OaFormApi oaFormApi = OaWorkflowUtil.buildFeignApi(OaFormApi.class, null);
        Result<Map<Long, Long>> queryWorkflowStatusResult = oaFormApi.queryWorkflowStatus(
                Joiner.on(",").join(request.getWorkflowIds())
        );
        if (null == queryWorkflowStatusResult) {
            throw new BusinessRequestException(CommonErrorCode.SYSTEM_ERROR.getCode(), "查询失败");
        }
        if (Boolean.FALSE.equals(queryWorkflowStatusResult.getSuccess())) {
            throw new BusinessRequestException(CommonErrorCode.SYSTEM_ERROR.getCode(), queryWorkflowStatusResult.getMessage());
        }

        Map<Long, Long> workflowStatusResultData = queryWorkflowStatusResult.getData();
        if (CollUtil.isEmpty(workflowStatusResultData)) {
            event.response(Collections.emptyMap());
            return;
        }
        Map<Long, String> result = new HashMap<>(workflowStatusResultData.size());
        for (Map.Entry<Long, Long> entry : workflowStatusResultData.entrySet()) {
            WorkflowStatusEnum workflowStatusEnum = WorkflowStatusEnum.getByCode(String.valueOf(entry.getValue()));
            if (null == workflowStatusEnum) {
                workflowStatusEnum = WorkflowStatusEnum.APPROVING;
            }
            result.put(entry.getKey(), workflowStatusEnum.getResult());
        }
        event.response(result);
    }
}
