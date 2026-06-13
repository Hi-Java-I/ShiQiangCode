package com.drstrong.health.user.service.activity.bindStrategy;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.user.dao.ActivityProjectPatientDao;
import com.drstrong.health.user.dto.BindUserSourceInfo;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

@Component
@Slf4j
public class WoMenStrategy extends AbstractBindStrategy {

    @Resource
    private ActivityProjectPatientDao activityProjectPatientDao;

    @Resource
    private IUcUserService ucUserService;

    @Override
    public UcUserSourceEnum getStrategyType() {
        return UcUserSourceEnum.WORKING_WOMEN_SOURCE;
    }

    @Override
    public ActivityEnum getActivityEnum() {
        return ActivityEnum.WORK_WOMEN;
    }

    @Override
    @Dlock(
            prefix = RedisKeyGenerator.ACTIVITY_PROJECT_BIND_DOCTOR_LOCK,
            name = "#ucUserSourceInfo.unionId",
            waitTime = 1,
            leaseTime = 2
    )
    public void handle(BindUserSourceInfo ucUserSourceInfo) {
        log.info("处理女性协定项目 : {}", JSONObject.toJSONString(ucUserSourceInfo));
        checkParam(ucUserSourceInfo);
        SpringUtil.getBean(WoMenStrategy.class).doHandleLock(ucUserSourceInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doHandleLock(BindUserSourceInfo ucUserSourceInfo) {
        LambdaQueryWrapper<ActivityProjectPatientEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectPatientEntity::getUnionId, ucUserSourceInfo.getUnionId())
                .eq(ActivityProjectPatientEntity::getUserType, ucUserSourceInfo.getUserType())
                .eq(ActivityProjectPatientEntity::getProjectId, ucUserSourceInfo.getProjectId())
                .eq(ActivityProjectPatientEntity::getOrgId, ucUserSourceInfo.getOrgId())
                .eq(ActivityProjectPatientEntity::getDelFlag, 0)
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                .orderByDesc(ActivityProjectPatientEntity::getId);
        ActivityProjectPatientEntity activityProjectPatientEntity = activityProjectPatientDao.selectList(queryWrapper).stream().findFirst().orElse(null);
        if (activityProjectPatientEntity == null) {
            UcUserEntity ucUserEntity = ucUserService.selectByUnionId(ucUserSourceInfo.getUnionId());
            activityProjectPatientEntity = new ActivityProjectPatientEntity();
            activityProjectPatientEntity.setProjectId(ucUserSourceInfo.getProjectId());
            activityProjectPatientEntity.setOrgId(ucUserSourceInfo.getOrgId());
            activityProjectPatientEntity.setUnionId(ucUserSourceInfo.getUnionId());
            activityProjectPatientEntity.setUserType(ucUserSourceInfo.getUserType());
            activityProjectPatientEntity.setBindSource(ucUserSourceInfo.getBindType());
            //老用户扫码直接绑定ucUserId
            activityProjectPatientEntity.setUcUserId(Objects.isNull(ucUserEntity) ? 0 : ucUserEntity.getId());
            activityProjectPatientDao.insert(activityProjectPatientEntity);
        }
    }

    private void checkParam(BindUserSourceInfo ucUserSourceInfo) {
        if (ucUserSourceInfo.getProjectId() == null || ucUserSourceInfo.getOrgId() == null) {
            log.error("参数错误 项目id或者机构id为null : {}", JSONObject.toJSONString(ucUserSourceInfo));
            throw new RuntimeException("参数错误 项目id或者机构id为null");
        }
        if (ucUserSourceInfo.getUserType() == null) {
            log.error("参数错误 用户类型为null : {}", JSONObject.toJSONString(ucUserSourceInfo));
            throw new RuntimeException("参数错误 用户类型为null");
        }
        if (StrUtil.isBlank(ucUserSourceInfo.getUnionId())) {
            log.error("参数错误 unionId为null : {}", JSONObject.toJSONString(ucUserSourceInfo));
            throw new RuntimeException("参数错误 unionId为null");
        }
    }

    @Override
    public Integer joinProjectCount(String projectCode) {
        //职业女性项目参与人数 只计算患者
        if (StrUtil.isNotBlank(projectCode)) {
            return activityProjectPatientDao.getJoinProjectCount(projectCode, AccountTypeEnum.PATIENT.getValue());
        }
        return 0;
    }
}
