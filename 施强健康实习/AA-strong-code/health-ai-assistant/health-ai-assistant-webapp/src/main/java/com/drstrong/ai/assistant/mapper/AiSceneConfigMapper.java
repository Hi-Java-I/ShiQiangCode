package com.drstrong.ai.assistant.mapper;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.ai.assistant.pojo.DO.AiSceneConfigDO;

import java.util.ArrayList;
import java.util.List;

/**
 * ai场景配置mapper
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:52 2025/7/3
 * @description ：ai场景配置mapper
 */
public interface AiSceneConfigMapper extends BaseMapper<AiSceneConfigDO> {
    default AiSceneConfigDO getBySceneCode(String sceneCode) {
        return this.selectOne(Wrappers.lambdaQuery(AiSceneConfigDO.class).eq(AiSceneConfigDO::getSceneCode, sceneCode));
    }

    default List<AiSceneConfigDO> listBySceneCodes(List<String> sceneCodes) {
        if (CollUtil.isEmpty(sceneCodes)) {
            return new ArrayList<>();
        }
        return this.selectList(Wrappers.lambdaQuery(AiSceneConfigDO.class).in(AiSceneConfigDO::getSceneCode, sceneCodes));
    }
}
