package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.thread.ThreadUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.assistant.dao.EffectiveWorkMapper;
import com.drstrong.health.assistant.entity.EffectiveWork;
import com.drstrong.health.assistant.entity.WorkPoint;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.service.IEffectiveWorkService;
import com.drstrong.health.assistant.service.IWorkPointService;
import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.collections.SynchronizedQueue;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 数据初始化service
 */
@Service
@Slf4j
public class InitDataService {

    @Resource
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Resource
    private IEffectiveWorkService effectiveWorkService;

    @Resource
    private IWorkPointService workPointService;

    @Resource
    private EffectiveWorkMapper effectiveWorkMapper;



    public void syncWorkOrder()  {
        List<Long> sumIds = effectiveWorkMapper.findWorkIdByBusinessType(0);
        log.info("当前需要拉取:{}条数据",sumIds.size());
        BlockingQueue<Long> queue = new LinkedBlockingQueue<>(sumIds);
        log.info("当前需要拉取:{}条数据",queue.size());
        List<WorkOrderInfoRespDto> sumDto = new ArrayList<>();
        batchGetWorkOrderInfoRespDto(sumDto,queue);
        while (queue.size()>0){
            batchGetWorkOrderInfoRespDto(sumDto,queue);
        }
        log.info("获取中台信息完成===========开始遍历同步数据");
        sumDto = sumDto.stream().filter(i -> {
            return i.getId() != null && i.getBusinessType() != null;
        }).collect(Collectors.toList());
        log.info("当前需要同步:{}条数据",sumDto.size());
        int count = 0;
        for (WorkOrderInfoRespDto dto : sumDto){
            effectiveWorkService.update(new LambdaUpdateWrapper<EffectiveWork>()
                    .set(EffectiveWork::getBusinessType,dto.getBusinessType())
                    .eq(EffectiveWork::getWorkOrderId,dto.getId())
            );
            workPointService.update(new LambdaUpdateWrapper<WorkPoint>()
                    .set(WorkPoint::getBusinessType,dto.getBusinessType())
                    .eq(WorkPoint::getWorkOrderId,dto.getId())
            );
            log.info("剩余:{}",sumDto.size()- ++count);
        }
    }


    // 分批拉取中台数据
    public void batchGetWorkOrderInfoRespDto(List<WorkOrderInfoRespDto> sumDto, BlockingQueue<Long> queue) {
        List<Long> idList = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            idList.add(queue.poll());
        }
        log.info("剩余：{}", queue.size());
        sumDto.addAll(syncWorkOrder(idList));
    }

    public List<WorkOrderInfoRespDto> syncWorkOrder(List<Long> idList){
        if (CollectionUtils.isEmpty(idList)){
            log.info("同步完成");
            return Collections.emptyList();
        }
        List<WorkOrderInfoRespDto> resultList = new ArrayList<>();
        try {
            Result<List<WorkOrderInfoRespDto>> result = workOrderCenterFeignClient.queryWorkOrderByIds(idList);
            resultList = result.getData();
        } catch (Exception e) {
            log.error("获取中台工单信息失败 e:{}", e.toString());
        }
        return resultList;
    }




}
