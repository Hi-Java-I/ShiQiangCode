package com.drstrong.ai.assistant.mapper;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.ai.assistant.pojo.DO.AiKeyWordDO;

import java.util.ArrayList;
import java.util.List;

/**
 * ai关键词mapper
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:43 2025/8/11
 * @description ：ai关键词mapper
 */
public interface AiKeyWordMapper extends BaseMapper<AiKeyWordDO> {
    default List<AiKeyWordDO> selectByKeyWordType(String type) {
        return selectList(Wrappers.lambdaQuery(AiKeyWordDO.class)
                .eq(AiKeyWordDO::getKeyWordType, type));
    }

    default List<AiKeyWordDO> listByKeyWordTypes(List<String> types) {
        if (CollUtil.isEmpty(types)) {
            return new ArrayList<>();
        }
        return selectList(Wrappers.lambdaQuery(AiKeyWordDO.class)
                .in(AiKeyWordDO::getKeyWordType, types));
    }

}
