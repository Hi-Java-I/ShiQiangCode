package com.drstrong.health.user.service.scale;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.scale.ScaleCenterResultAiEntity;

/**
 * @Author Zan
 * @Create 2025/11/24 12:04
 * @ClassName: IScaleCenterResultAiService
 * @Description : 量表中心测评结果AI Service
 */
public interface IScaleCenterResultAiService extends IService<ScaleCenterResultAiEntity> {

    /**
     * @Author Zan
     * @Create 2025/11/24 12:04
     * @ClassName: queryAiResultByScaleResultId
     * @Description : 根据量表结果ID查询AI结果
     * @param scaleResultId
     */
    ScaleCenterResultAiEntity queryAiResultByScaleResultId(Long scaleResultId);
}
