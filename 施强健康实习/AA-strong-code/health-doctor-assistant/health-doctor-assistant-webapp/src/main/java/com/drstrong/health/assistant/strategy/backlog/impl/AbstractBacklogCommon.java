package com.drstrong.health.assistant.strategy.backlog.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.entity.BacklogEntity;
import com.drstrong.health.assistant.service.IBacklogService;
import com.drstrong.health.assistant.strategy.BacklogGetuiPushHandler;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xushaohua
 * @since 2022/7/5
 * 待办相关公共方法
 */
@Slf4j
public abstract class AbstractBacklogCommon {

    @Autowired
    protected IBacklogService backlogService;

    @Resource
    private BacklogGetuiPushHandler backlogGetuiPushHandler;

    protected boolean handleRepeatable(BacklogMqMsg request) {
        return true;
    }

    protected abstract boolean support();

    protected boolean generateBacklog(BacklogMqMsg request) {
        if (!handleRepeatable(request)) {
            log.error("重复请求");
            return false;
        }
        if (!support()) {
            log.error("暂不支持生成此类型待办, businessType={}", request.getBusinessType());
            return false;
        }
        // 防止重复消费
        int count = backlogService.count(Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBusinessType, request.getBusinessType())
                .eq(BacklogEntity::getBusinessId, request.getBusinessId()));
        if (count > 0) {
            log.warn("已处理该请求，不需要重复处理：request={}", request);
            return false;
        }

        BacklogEntity backlogEntity = new BacklogEntity();
        BeanUtils.copyProperties(request, backlogEntity);
        backlogService.save(backlogEntity);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(backlogEntity.getId()), Boolean.FALSE, request.getIsAutoRequire());
        return Boolean.TRUE;
    }

    protected boolean invalidBacklog(Long businessId, Integer businessType, Integer businessStatus) {
        List<BacklogEntity> backlogEntityList = backlogService.list(Wrappers.<BacklogEntity>lambdaUpdate()
                .eq(BacklogEntity::getBusinessId, businessId)
                .eq(BacklogEntity::getBusinessType, businessType)
                .eq(BacklogEntity::getBusinessStatus, businessStatus)
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO));
        if (CollectionUtil.isEmpty(backlogEntityList)) {
            return Boolean.TRUE;
        }
        backlogService.update(Wrappers.<BacklogEntity>lambdaUpdate()
                .eq(BacklogEntity::getBusinessId, businessId)
                .eq(BacklogEntity::getBusinessType, businessType)
                .eq(BacklogEntity::getBusinessStatus, businessStatus)
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .set(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_DONE)
                .set(BacklogEntity::getCompleteTime, new Date()));
        backlogEntityList.forEach(s -> backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(s.getId()), Boolean.TRUE));
        return Boolean.TRUE;
    }

    protected boolean invalidBacklogByBusinessIdAndType(Long businessId, Integer businessType) {
        List<BacklogEntity> backlogEntityList = backlogService.list(Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBusinessId, businessId)
                .eq(BacklogEntity::getBusinessType, businessType)
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO));
        if (CollectionUtil.isEmpty(backlogEntityList)) {
            return Boolean.TRUE;
        }
        backlogService.update(Wrappers.<BacklogEntity>lambdaUpdate()
                .eq(BacklogEntity::getBusinessId, businessId)
                .eq(BacklogEntity::getBusinessType, businessType)
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .set(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_DONE)
                .set(BacklogEntity::getCompleteTime, new Date()));
        backlogEntityList.forEach(s -> backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(s.getId()),Boolean.TRUE));
        // 特殊待办处理逻辑
        // 发送个推（电话咨询待通话 / 视频咨询待通话）
        if (ObjectUtil.equals(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue(), businessType)
                || ObjectUtil.equals(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue(), businessType)) {
            backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(backlogEntityList.stream().map(BacklogEntity::getId).collect(Collectors.toList())), Boolean.FALSE, Boolean.FALSE);
        }
        return Boolean.TRUE;
    }

    /**
     * 待办失效，自动过期
     *
     * @param businessId   业务标识
     * @param businessType 业务类型
     * @return boolean
     */
    protected boolean expireBacklogByBusinessIdAndType(Long businessId, Integer businessType) {
        List<BacklogEntity> backlogEntityList = backlogService.list(Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBusinessId, businessId)
                .eq(BacklogEntity::getBusinessType, businessType)
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO));
        if (CollectionUtil.isEmpty(backlogEntityList)) {
            return Boolean.TRUE;
        }
        backlogService.update(Wrappers.<BacklogEntity>lambdaUpdate()
                .eq(BacklogEntity::getBusinessId, businessId)
                .eq(BacklogEntity::getBusinessType, businessType)
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .set(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_EXPIRE)
                .set(BacklogEntity::getExpiredTime, new Date()));
        backlogEntityList.forEach(s -> backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(s.getId()), Boolean.TRUE));
        return Boolean.TRUE;
    }
}
