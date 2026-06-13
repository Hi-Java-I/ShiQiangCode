package com.drstrong.health.user.service.scale;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.scale.ScaleCenterPushDrugEntity;

/**
 * @Author Zan
 * @Create 2025/10/15 14:24
 * @ClassName: IScaleCenterPushDrugService
 * @Description : 量表中心关联推药Service
 */
public interface IScaleCenterPushDrugService extends IService<ScaleCenterPushDrugEntity> {

    /**
     * 根据量表中心ID查询量表推药信息
     *
     * @param scaleCenterId 量表中心ID
     * @return 量表中心关联推药记录
     */
    ScaleCenterPushDrugEntity queryScaleCenterPushDrugByScaleCenterId(Long scaleCenterId);
}
