package com.drstrong.ai.assistant.mapper;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.ai.assistant.mapper.query.AiSceneQuery;
import com.drstrong.ai.assistant.model.enums.SceneStateEnum;
import com.drstrong.ai.assistant.model.enums.YesOrNoEnum;
import com.drstrong.ai.assistant.pojo.DO.AiSceneDO;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 医患场景mapper
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:06 2025/7/3
 * @description ：医患场景mapper
 */
public interface AiSceneMapper extends BaseMapper<AiSceneDO> {
    default AiSceneDO queryScene(AiSceneQuery query) {
        return this.selectOne(Wrappers.lambdaQuery(AiSceneDO.class)
                .eq(StrUtil.isNotEmpty(query.getSceneCode()), AiSceneDO::getSceneCode, query.getSceneCode())
                .eq(Objects.nonNull(query.getPatientUserId()), AiSceneDO::getPatientUserId, query.getPatientUserId())
                .eq(Objects.nonNull(query.getDoctorUserId()), AiSceneDO::getDoctorUserId, query.getDoctorUserId())
                .eq(StrUtil.isNotEmpty(query.getBusinessId()), AiSceneDO::getBusinessId, query.getBusinessId())
                .gt(Objects.nonNull(query.getSceneStartTime()), AiSceneDO::getSceneStartTime, query.getSceneStartTime())
                .lt(Objects.nonNull(query.getSceneEndTime()), AiSceneDO::getSceneEndTime, query.getSceneEndTime())
                .ne(AiSceneDO::getSceneState, SceneStateEnum.END.getState())
                .last(" limit 1 "));
    }

    default List<AiSceneDO> querySceneList(AiSceneQuery query) {
        return this.selectList(Wrappers.lambdaQuery(AiSceneDO.class)
                .in(CollectionUtil.isNotEmpty(query.getSceneCodes()), AiSceneDO::getSceneCode, query.getSceneCodes())
                .eq(StrUtil.isNotEmpty(query.getSceneCode()), AiSceneDO::getSceneCode, query.getSceneCode())
                .eq(Objects.nonNull(query.getPatientUserId()), AiSceneDO::getPatientUserId, query.getPatientUserId())
                .eq(Objects.nonNull(query.getDoctorUserId()), AiSceneDO::getDoctorUserId, query.getDoctorUserId())
                .eq(StrUtil.isNotEmpty(query.getBusinessId()), AiSceneDO::getBusinessId, query.getBusinessId())
                .gt(Objects.nonNull(query.getSceneStartTime()), AiSceneDO::getSceneStartTime, query.getSceneStartTime())
                .lt(Objects.nonNull(query.getSceneEndTime()), AiSceneDO::getSceneEndTime, query.getSceneEndTime())
                .gt(YesOrNoEnum.YES.getCode().equals(query.getOpenState()), AiSceneDO::getSceneEndTime, new Date())
                .lt(YesOrNoEnum.NO.getCode().equals(query.getOpenState()), AiSceneDO::getSceneEndTime, new Date())
                .in(CollUtil.isNotEmpty(query.getSceneStates()), AiSceneDO::getSceneState, query.getSceneStates())
                .eq(Objects.nonNull(query.getSceneState()), AiSceneDO::getSceneState, query.getSceneState())
                .ne(Objects.nonNull(query.getNotSceneState()), AiSceneDO::getSceneState, query.getNotSceneState())
                .orderByDesc(AiSceneDO::getId));
    }
}
