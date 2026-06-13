package com.drstrong.health.user.service.activity.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.constants.ScaleConstant;
import com.drstrong.health.user.dao.RecommendDoctorConfigDao;
import com.drstrong.health.user.entity.RecommendDoctorConfigEntity;
import com.drstrong.health.user.properties.activity.ActivityProperties;
import com.drstrong.health.user.service.activity.IRecommendDoctorConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <p>
 * 推荐医生配置表 服务实现类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2025-03-12
 */
@Service
@Slf4j
public class RecommendDoctorConfigServiceImpl extends ServiceImpl<RecommendDoctorConfigDao, RecommendDoctorConfigEntity> implements IRecommendDoctorConfigService {

    @Resource
    private ActivityProperties activityProperties;

    @Override
    public RecommendDoctorConfigEntity getRecommendDoctorConfig(List<Long> tagIds) {

        if (CollUtil.isEmpty(tagIds)) {
            log.warn("标签ids不能为空");
            return null;
        }
        // 查询符合推荐的医生
        List<RecommendDoctorConfigEntity> configEntities = getOrResetDoctorConfigs(tagIds);
        if (CollUtil.isEmpty(configEntities)) {
            log.warn("未查询到符合推荐的医生,tagIds:{}", tagIds);
            return null;
        }
        List<Long> scaleMentalIssuesTagIds = activityProperties.getScaleMentalIssuesTagIds();
        List<Long> scaleReproductiveIssuesTagIds = activityProperties.getScaleReproductiveIssuesTagIds();

        //返回推荐医生（精神问题推荐优先级最高）
        return getRecommendedDoctor(configEntities, tagIds, scaleMentalIssuesTagIds)
                .orElseGet(() -> getRecommendedDoctor(configEntities, tagIds, scaleReproductiveIssuesTagIds).orElse(null));
    }

    @Override
    public void resetCurrentQuota(List<Long> tagIds) {
        if (CollUtil.isEmpty(tagIds)) {
            //全部重置
            LambdaUpdateWrapper<RecommendDoctorConfigEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(RecommendDoctorConfigEntity::getRecommendType, ScaleConstant.SYSTEM_RECOMMEND_DOCTOR);
            updateWrapper.set(RecommendDoctorConfigEntity::getCurrentQuota, 0);
            this.update(updateWrapper);
        } else {
            //根据tagIds重置
            List<RecommendDoctorConfigEntity> configEntities = this.baseMapper.getRecommendDoctorConfigByTagIds(tagIds, ScaleConstant.SYSTEM_RECOMMEND_DOCTOR);
            Optional.ofNullable(configEntities)
                    .filter(CollUtil::isNotEmpty)
                    .map(list -> list.stream().map(RecommendDoctorConfigEntity::getId).collect(Collectors.toList()))
                    .filter(CollUtil::isNotEmpty)
                    .ifPresent(ids -> {
                        LambdaUpdateWrapper<RecommendDoctorConfigEntity> updateWrapper = new LambdaUpdateWrapper<>();
                        updateWrapper.in(RecommendDoctorConfigEntity::getId, ids)
                                .set(RecommendDoctorConfigEntity::getCurrentQuota, 0);
                        this.update(updateWrapper);
                    });
        }
    }

    private List<RecommendDoctorConfigEntity> getConformDoctorConfigs(List<Long> tagIds) {
        //1.查询符合推荐的医生
        List<RecommendDoctorConfigEntity> configEntities = this.baseMapper.getRecommendDoctorConfigByTagIds(tagIds, ScaleConstant.SYSTEM_RECOMMEND_DOCTOR);
        if (CollUtil.isEmpty(configEntities)) {
            log.warn("未查询到符合推荐医生,tagIds:{}", JSONUtil.toJsonStr(tagIds));
            return CollUtil.newArrayList();
        }

        //2.筛选当前推荐次数未达配额的医生
        return configEntities.stream().filter(c -> NumberUtil.isLess(NumberUtil.toBigDecimal(c.getCurrentQuota()), NumberUtil.toBigDecimal(c.getRecommendQuota())))
                .sorted(Comparator.comparing(c -> NumberUtil.toBigDecimal(c.getCurrentQuota()))).collect(Collectors.toList());
    }

    private List<RecommendDoctorConfigEntity> getOrResetDoctorConfigs(List<Long> tagIds) {
        List<RecommendDoctorConfigEntity> configEntities = getConformDoctorConfigs(tagIds);
        if (CollUtil.isEmpty(configEntities)) {
            resetCurrentQuota(tagIds);
            configEntities = getConformDoctorConfigs(tagIds);
        }
        return configEntities;
    }

    private Optional<RecommendDoctorConfigEntity> getRecommendedDoctor(List<RecommendDoctorConfigEntity> configEntities, List<Long> tagIds, List<Long> issueTagIds) {
        if (CollUtil.containsAny(issueTagIds, tagIds)) {
            List<RecommendDoctorConfigEntity> filteredDoctors = configEntities.stream()
                    .filter(c -> CollUtil.containsAny(issueTagIds, c.getTagIds()))
                    .sorted(Comparator.comparing(c -> NumberUtil.toBigDecimal(c.getCurrentQuota())))
                    .collect(Collectors.toList());

            if (CollUtil.isEmpty(filteredDoctors)) {
                resetCurrentQuota(issueTagIds);
                return Optional.ofNullable(this.baseMapper.getConformRecommendDoctorConfigByTagIds(issueTagIds, 1));
            }
            return Optional.of(filteredDoctors.get(0));
        }
        return Optional.empty();
    }
}
