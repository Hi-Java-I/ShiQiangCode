package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.dto.PatientFollowDTO;
import com.drstrong.health.user.entity.PatientFollowupPhase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 心身临观-患者随访阶段(PatientFollowupPhase)表数据库访问层
 *
 * @author wuheng
 * @since 2025-03-13 15:41:52
 */
@Mapper
public interface PatientFollowupPhaseMapper extends BaseMapper<PatientFollowupPhase> {


    /**
     *  根据状态查患者
     * @param status  已完成
     * @return
     */
    List<PatientFollowDTO> queryPatienIdByCondition(@Param("status") Integer status, @Param("projectId") Long projectId, @Param("observationGroupId") Long observationGroupId, @Param("phaseCount") Integer phaseCount);

}

