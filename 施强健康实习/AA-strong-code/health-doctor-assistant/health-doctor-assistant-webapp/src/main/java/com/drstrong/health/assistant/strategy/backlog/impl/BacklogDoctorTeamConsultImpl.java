package com.drstrong.health.assistant.strategy.backlog.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.entity.BacklogEntity;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.strategy.BacklogGetuiPushHandler;
import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2025/5/14 17:51
 */
@Slf4j
@Component("BacklogDoctorTeamConsult")
public class BacklogDoctorTeamConsultImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Value("${da.backlog.doctor.team.consult.switch:true}")
    private boolean on;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private BacklogGetuiPushHandler backlogGetuiPushHandler;

    @Override
    protected boolean support() {
        return this.on;
    }


    @Override
    public Result<Void> handle(BacklogMqMsg request) {
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case DOCTOR_TEAM_CONSULT_GENERATE:
                this.generateBacklogs(request);
                break;
            case DOCTOR_TEAM_CONSULT_CLOSE:
                // todo 医生抢单逻辑待补充
                break;
            default:
                log.error("BacklogDoctorTeamConsult 未匹配到合适操作类型, request={}", request);
        }
        return Result.success();
    }

    private boolean generateBacklogs(BacklogMqMsg request) {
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
                .eq(BacklogEntity::getBusinessId, request.getBusinessId())
                .eq(BacklogEntity::getBacklogStatus, 0));
        if (count > 0) {
            log.warn("已处理该请求，不需要重复处理：request={}", request);
            return false;
        }
        if (CollUtil.isEmpty(request.getUcOwnerIds())) {
            log.warn("待办消息中没有医生id，无法生成待办");
            return false;
        }
        List<DoctorVO> vos = doctorFeignPlus.selectByUcUserId(request.getUcOwnerIds());
        if (CollUtil.isEmpty(vos)) {
            log.warn("查询不到医生信息，无法生成待办");
            return false;
        }
        List<BacklogEntity> entityList = vos.stream().map(i -> {
            BacklogEntity backlogEntity = new BacklogEntity();
            BeanUtils.copyProperties(request, backlogEntity);
            backlogEntity.setOwnerId(i.getId());
            backlogEntity.setUcOwnerId(i.getUcUserId());
            return backlogEntity;
        }).collect(Collectors.toList());
        backlogService.saveBatch(entityList);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(entityList.stream().map(BacklogEntity::getId).collect(Collectors.toList()), Boolean.FALSE);
        return Boolean.TRUE;
    }
}
