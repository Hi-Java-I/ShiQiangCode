package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * 问诊状态
 */
@Component
@Slf4j
public class CurePerformanceRole extends BasePerformanceRole {

    @Resource
    private ICureFeignClient cureFeignClient;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        if (info.getConsultId() == null || info.getConsultId() == 0L){
            log.error("没找到问诊ID workCompleteMsg:{}", JSONObject.toJSONString(workCompleteMsg));
            return Boolean.FALSE;
        }
        // 调用问诊服务远程接口 查询问诊状态
        Result<Integer> integerResult = cureFeignClient.getConsultInfoByDoctorAndPatient(info.getConsultId());
        return Arrays.asList(1, 2, 3, 4, 21, 22, 23).contains(integerResult.getData());
    }
}
