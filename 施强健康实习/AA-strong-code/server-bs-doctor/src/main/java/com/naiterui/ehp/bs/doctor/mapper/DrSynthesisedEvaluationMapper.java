package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.SynthesisedEvaluationRequest;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bs.doctor.domain.SynthesisedEvaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


/**
 * <p>
 * 医生综合评价 Mapper 接口
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
@Mapper
public interface DrSynthesisedEvaluationMapper extends BaseMapper<SynthesisedEvaluation> {


    Page<SynthesisedEvaluationVO> getSynthesisedEvaluation(IPage<SynthesisedEvaluationVO> page,
                                                           @Param("request") SynthesisedEvaluationRequest request);
}
