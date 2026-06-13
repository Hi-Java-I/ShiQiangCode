package com.drstrong.health.assistant.strategy.backlog.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.entity.BacklogEntity;
import com.drstrong.health.assistant.strategy.BacklogGetuiPushHandler;
import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description 复诊预约待办处理类
 * @since 2024/6/5
 */
@Slf4j
@Component("BacklogDoctorTomorrowCure")
public class DoctorCureReserveImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Resource
    private BacklogGetuiPushHandler backlogGetuiPushHandler;

    @Value("${doctor.tomorrow.cure.backlog.switch}")
    private boolean flag;

    @Override
    public Result<Void> handle(BacklogMqMsg request) {
        if (!flag) {
            return Result.success();
        }
        log.info("start invoke DoctorCureReserveImpl.handle,request:{}", JSONObject.toJSONString(request));
        //防重
        int count = backlogService.count(Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBusinessType, request.getBusinessType())
                .eq(BacklogEntity::getOwnerId, request.getOwnerId())
                .eq(BacklogEntity::getBusinessId, request.getBusinessId()));
        if (count > 0) {
            log.warn("该医生已经生成明天复诊预约的待办,无需重复处理,request:{}", JSONObject.toJSONString(request));
            return Result.success();
        }
        BacklogEntity backlogEntity = new BacklogEntity();
        BeanUtils.copyProperties(request, backlogEntity);
        backlogService.save(backlogEntity);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(backlogEntity.getId()), Boolean.FALSE);
        return Result.success();
    }

    @Override
    protected boolean support() {
        return flag;
    }
}
