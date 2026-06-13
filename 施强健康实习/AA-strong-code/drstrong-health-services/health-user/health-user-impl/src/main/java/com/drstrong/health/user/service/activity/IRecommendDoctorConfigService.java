package com.drstrong.health.user.service.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.RecommendDoctorConfigEntity;

import java.util.List;

/**
 * <p>
 * 推荐医生配置表 服务类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2025-03-12
 */
public interface IRecommendDoctorConfigService extends IService<RecommendDoctorConfigEntity> {

    /**
     * 根据量表结果标签获取推荐医生
     *
     * @param tagIds
     * @return
     */
    RecommendDoctorConfigEntity getRecommendDoctorConfig(List<Long> tagIds);

    /**
     * 重置推荐次数
     */
    void resetCurrentQuota(List<Long> tagIds);
}
