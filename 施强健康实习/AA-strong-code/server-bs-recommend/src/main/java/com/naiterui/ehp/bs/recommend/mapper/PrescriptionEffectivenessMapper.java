package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionEffectiveness;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 处方有效性统计表 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2023-09-05
 */
@Mapper
public interface PrescriptionEffectivenessMapper extends BaseMapper<PrescriptionEffectiveness> {

    List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTOByFollowUpPlanIdList(@Param("followUpPlanIdList") List<Long> followUpPlanIdList);


    List<PrescriptionEffectiveness> selectByIdRangePage(@Param("startId") Long startId,
                                                        @Param("endId") Long endId,
                                                        @Param("offset") int offset,
                                                        @Param("batchSize") int batchSize);

    List<PrescriptionEffectiveness> selectByCreateTimeRangePage(@Param("startTime")Date startTime,
                                                                @Param("endTime")Date endTime,
                                                                @Param("offset") int offset,
                                                                @Param("batchSize") int batchSize);


    List<PrescriptionEffectiveness> dealHistoryV2CountRangePage(@Param("batchSize")int batchSize);
}
