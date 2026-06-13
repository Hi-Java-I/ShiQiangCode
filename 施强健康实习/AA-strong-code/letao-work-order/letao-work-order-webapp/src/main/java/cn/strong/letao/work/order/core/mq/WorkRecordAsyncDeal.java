package cn.strong.letao.work.order.core.mq;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.health.AllocateOneWorkOrderRequest;
import cn.strong.letao.work.order.model.request.health.HaveWorkRecordRequest;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 异步处理健管工作痕迹
 * @author wangjie
 */
@Component
@RocketMQMessageListener(topic = "${letao.work.common.topic:letao_workorder_common_topic}",
        selectorExpression = MqProperties.WORK_RECORD_ASYNC_DEAL_TAG,
        consumerGroup = "${work.record.async.deal.consumer.group:work_record_async_deal_consumer_group}")
@Slf4j
public class WorkRecordAsyncDeal implements RocketMQListener<Long> {
    @Resource
    HealthDoctorAssistantClient healthDoctorAssistantClient;
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    WorkorderProcessService workorderProcessService;

    private static final String NOT_HAVE_RECORD = "无痕迹";
    private static final String HAVE_RECORD = "有痕迹";

    @Override
    public void onMessage(Long workOrderId) {

        HaveWorkRecordRequest request = new HaveWorkRecordRequest();
        request.setWorkOrderId(workOrderId);

        JSONObject haveWorkRecordResp = healthDoctorAssistantClient.haveWorkRecord(request);
        log.info("healthDoctorAssistantClient haveWorkRecord, request:{}, haveWorkRecordResp:{}", JSON.toJSONString(request), haveWorkRecordResp);
        if (haveWorkRecordResp == null) {
            return;
        }
        Boolean haveWorkRecord = haveWorkRecordResp.getBoolean("data");
        WorkorderInfo updateWorkOrderInfo = new WorkorderInfo();
        updateWorkOrderInfo.setId(workOrderId);
        updateWorkOrderInfo.setStateTag(StateTagEnum.AUTO_COMPLETE.getCode());
        //有工作痕迹,更新工单标签
        if (BooleanUtil.isTrue(haveWorkRecord)) {
            updateWorkOrderInfo.setStateTag(StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode());
        }
        workorderInfoService.updateById(updateWorkOrderInfo);
        updateWorkOrderProcess(workOrderId, haveWorkRecord);
    }

    private void updateWorkOrderProcess(Long workOrderId, Boolean haveWorkRecord) {
        // 无工作痕迹不处理
        if (BooleanUtil.isFalse(haveWorkRecord)) {
            return;
        }
        List<WorkorderProcess> list = workorderProcessService.selectByWorkOrderIds(Collections.singleton(workOrderId));
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<WorkorderProcess> updateWorkorderProcessList = new ArrayList<>();
        for (WorkorderProcess workorderProcess : list) {
            WorkOrderContent content = JsonUtils.parseObject(workorderProcess.getContent(), WorkOrderContent.class);
            if (StringUtils.isBlank(content.getDetail()) || !content.getDetail().contains(NOT_HAVE_RECORD)) {
                continue;
            }
            WorkorderProcess newWorkOrderProcess = new WorkorderProcess();
            newWorkOrderProcess.setId(workorderProcess.getId());
            content.setDetail(content.getDetail().replace(NOT_HAVE_RECORD, HAVE_RECORD));
            newWorkOrderProcess.setContent(JsonUtils.toJSONString(content));
            updateWorkorderProcessList.add(newWorkOrderProcess);
        }
        if (CollectionUtils.isNotEmpty(updateWorkorderProcessList)) {
            workorderProcessService.updateBatchById(updateWorkorderProcessList);
        }
    }




}
