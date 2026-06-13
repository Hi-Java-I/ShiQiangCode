package cn.strong.letao.work.order.core.mq;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.core.remote.HealthAssistantClient;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.dto.InvalidInfoDto;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author wangjie
 * 2023/3/22 16:39
 */
@Component
@RocketMQMessageListener(topic = "${letao.work.common.topic:letao_workorder_common_topic}",
        selectorExpression = MqProperties.WORK_ORDER_INVALID_TAG,
        consumerGroup = "${health.work.order.invalid.notice.consumer.group:health_work_order_invalid_notice_consumer_group}")
@Slf4j
public class HealthWorkOrderInvalidNotice implements RocketMQListener<List<Long>> {
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    HealthAssistantClient healthAssistantClient;


    @Override
    public void onMessage(List<Long> workOrderInfoIds) {
        if(CollectionUtils.isEmpty(workOrderInfoIds)){
            return;
        }
        //查询工单列表
        List<WorkorderInfo> invalidWorkOrderInfoList=workorderInfoService.getByIds(workOrderInfoIds);
        //处理其他工单
        invalidCommunicateDeal(invalidWorkOrderInfoList);
    }

    private void invalidCommunicateDeal(List<WorkorderInfo> workOrderInfoList) {
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        //转换数据结构
        List<InvalidInfoDto> infoDtoList=convertInvalidInfo(workOrderInfoList);
        //调用施强健康接口
        List<InvalidInfoDto> communicateInfoList=healthAssistantClient.setIsCommunicateBatch(infoDtoList);
        //批量修改工单沟通信息
        updateWorkOrderInfoList(workOrderInfoList,communicateInfoList);
    }

    private void updateWorkOrderInfoList(List<WorkorderInfo> workOrderInfoList, List<InvalidInfoDto> communicateInfoList) {
        if(CollectionUtils.isEmpty(communicateInfoList)){
            return;
        }
        Map<Long,Integer> communicateInfoMap=communicateInfoList.stream().collect(Collectors.toMap(InvalidInfoDto::getWorkOrderInfoId,InvalidInfoDto::getIsCommunicate));
        //设置是否沟通
        for(WorkorderInfo workorderInfo:workOrderInfoList){
            Integer isCommunicate=communicateInfoMap.get(workorderInfo.getId());
            if(isCommunicate==null){
                continue;
            }
            HealthExtraInfo extraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
            extraInfo.setIsCommunicate(isCommunicate);
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(extraInfo));
        }
        updateWorkOrderInfoBatch(workOrderInfoList);

    }
    private void updateWorkOrderInfoBatch(List<WorkorderInfo> workOrderInfoList){
        //批量更新是否交流字段
        List<WorkorderInfo> updateList=new ArrayList<>();
        workOrderInfoList.forEach(workOrderInfo -> {
            WorkorderInfo updateInfo=new WorkorderInfo();
            updateInfo.setId(workOrderInfo.getId());
            updateInfo.setExtraInfo(workOrderInfo.getExtraInfo());
            updateList.add(updateInfo);
        });
        workorderInfoService.updateBatchById(updateList);
    }

    private List<InvalidInfoDto> convertInvalidInfo(List<WorkorderInfo> workOrderInfoList) {
        List<InvalidInfoDto> infoDtoList=new ArrayList<>();
        for(WorkorderInfo workOrderInfo:workOrderInfoList){
            HealthExtraInfo extraInfo= JsonUtils.parseObject(workOrderInfo.getExtraInfo(),HealthExtraInfo.class);
            InvalidInfoDto invalidInfoDto= new InvalidInfoDto();
            invalidInfoDto.setWorkOrderInfoId(workOrderInfo.getId());
            invalidInfoDto.setUcPatientId(extraInfo.getUcPatientId());
            invalidInfoDto.setUcDoctorId(extraInfo.getUcDoctorId());
            invalidInfoDto.setUcBDId(extraInfo.getUcBDId());
            invalidInfoDto.setBusinessType(workOrderInfo.getBusinessType());
            invalidInfoDto.setCreatedOn(workOrderInfo.getCreatedOn());
            invalidInfoDto.setCompleteTime(workOrderInfo.getCompleteTime());

            infoDtoList.add(invalidInfoDto);
        }
        return infoDtoList;
    }
}
