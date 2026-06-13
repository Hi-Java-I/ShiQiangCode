package com.drstrong.health.user.service.activity.bindStrategy;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.user.dao.ActivityProjectPatientDao;
import com.drstrong.health.user.dto.BindUserSourceInfo;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

@Component
@Slf4j
public class DefaultStrategy extends AbstractBindStrategy {

    @Resource
    private ActivityProjectPatientDao activityProjectPatientDao;

    @Override
    public UcUserSourceEnum getStrategyType() {
        return UcUserSourceEnum.DEFAULT;
    }

    @Override
    public ActivityEnum getActivityEnum() {
        return ActivityEnum.DEFAULT_ACTIVITY;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doHandleLock(BindUserSourceInfo bindUserSourceInfo) {
        LambdaQueryWrapper<ActivityProjectPatientEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectPatientEntity::getUserType, bindUserSourceInfo.getUserType())
                .eq(ActivityProjectPatientEntity::getProjectId, bindUserSourceInfo.getProjectId())
                .eq(ActivityProjectPatientEntity::getOrgId, bindUserSourceInfo.getOrgId())
                .eq(ActivityProjectPatientEntity::getUcUserId, bindUserSourceInfo.getUcUserId())
                .eq(ActivityProjectPatientEntity::getDelFlag, 0)
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                .orderByDesc(ActivityProjectPatientEntity::getId);
        ActivityProjectPatientEntity activityProjectPatientEntity = activityProjectPatientDao.selectList(queryWrapper).stream().findFirst().orElse(null);
        if (activityProjectPatientEntity == null) {
            activityProjectPatientEntity = new ActivityProjectPatientEntity();
            activityProjectPatientEntity.setProjectId(bindUserSourceInfo.getProjectId());
            activityProjectPatientEntity.setOrgId(bindUserSourceInfo.getOrgId());
            activityProjectPatientEntity.setUcUserId(bindUserSourceInfo.getUcUserId());
            activityProjectPatientEntity.setUnionId(Objects.isNull(bindUserSourceInfo.getUnionId()) ? StrUtil.EMPTY : bindUserSourceInfo.getUnionId());
            activityProjectPatientEntity.setUserType(bindUserSourceInfo.getUserType());
            activityProjectPatientEntity.setBindSource(bindUserSourceInfo.getBindType());
            activityProjectPatientDao.insert(activityProjectPatientEntity);
        }
    }

    @Override
    public void handle(BindUserSourceInfo bindUserSourceInfo) {
        log.info("默认-处理项目 : {}", JSONObject.toJSONString(bindUserSourceInfo));
        checkParam(bindUserSourceInfo);
        SpringUtil.getBean(DefaultStrategy.class).doHandleLock(bindUserSourceInfo);
    }

    private void checkParam(BindUserSourceInfo bindUserSourceInfo) {
        if (bindUserSourceInfo.getProjectId() == null || bindUserSourceInfo.getOrgId() == null) {
            log.error("默认-项目参数错误 项目id或者机构id为null : {}", JSONObject.toJSONString(bindUserSourceInfo));
            throw new RuntimeException("职业女性-触达项目参数错误 项目id或者机构id为null");
        }
        if (bindUserSourceInfo.getUserType() == null) {
            log.error("默认-触达项目参数错误 用户类型为null : {}", JSONObject.toJSONString(bindUserSourceInfo));
            throw new RuntimeException("职业女性-触达项目参数错误 用户类型为null");
        }
        if (bindUserSourceInfo.getBindType() == null) {
            log.error("默认-触达项目参数错误 绑定类型为null : {}", JSONObject.toJSONString(bindUserSourceInfo));
            throw new RuntimeException("职业女性-触达项目参数错误 绑定类型为null");
        }
    }

    @Override
    public Integer joinProjectCount(String projectCode) {
        //默认-项目参与人数 只计算患者
        if (StrUtil.isNotBlank(projectCode)) {
            return activityProjectPatientDao.getJoinProjectCount(projectCode, AccountTypeEnum.PATIENT.getValue());
        }
        return 0;
    }
}
