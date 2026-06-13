package com.drstrong.health.user.service.scale;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.scale.ScaleCenterDrugSettingEntity;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/15 14:15
 * @ClassName: IScaleCenterDrugSettingService
 * @Description : 量表中心关联推荐药品配置Service
 */
public interface IScaleCenterDrugSettingService extends IService<ScaleCenterDrugSettingEntity> {

    /**
     * 根据量表中心ID查询推荐药品配置
     *
     * @param scaleCenterId 量表中心ID
     * @return 推荐药品配置记录
     */
    List<ScaleCenterDrugSettingEntity> queryScaleCenterDrugSettingByScaleCenterId(Long scaleCenterId);
}
