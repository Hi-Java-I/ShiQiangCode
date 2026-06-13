package com.drstrong.health.cure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.cure.dto.ef.EvaluationQueryDTO;
import com.drstrong.health.cure.entity.ef.EfEvaluation;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.drstrong.health.cure.vo.ef.EvaluationScoreVO;

/**
 * <p>
 * 评价 Mapper 接口
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
public interface EfEvaluationMapper extends BaseMapper<EfEvaluation> {

    /**
     * 计算医生平均满意度及得分
     * @param type
     * @param ucDoctorId
     * @param localDateTime
     * @return
     */
    EvaluationScoreVO score(@Param("type")Integer type, @Param("ucDoctorId")Long ucDoctorId, @Param("localDateTime")LocalDateTime localDateTime);

    /**
     * 根据条件获取评价平均分
     * @param evaluationQueryDTO
     * @return
     */
    BigDecimal getAvgEvaluationByEvaluationQueryDTO(@Param("evaluationQueryDTO") EvaluationQueryDTO evaluationQueryDTO);

    /**
     * 批量根据条件获取评价平均分
     * @param doctorIds
     * @return
     */
    List<EvaluationScoreVO> batchScore(@Param("doctorIds")List<Long> doctorIds,@Param("localDateTime")LocalDateTime localDateTime);

    /**
     * 获取id集合中已评价的数量
     * @param idList
     * @return
     */
    Integer getEvaluateNumberByIdList(@Param("list") List<Long> idList);

    /**
     * 医生平均评价分
     * @param evaluationQueryDTO
     * @return
     */
    List<EvaluationScoreVO> getDoctorAvgEvaluationScore(@Param("evaluationQueryDTO") EvaluationQueryDTO evaluationQueryDTO);
}
