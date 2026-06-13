package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.DaSatisfactionEvaluation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.model.request.SatisfactionEvaluationRequest;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationVO;
import org.apache.ibatis.annotations.Param;


/**
 * <p>
 * 满意度评价 Mapper 接口
 * </p>
 *
 * @author zzw
 * @since 2023-02-08
 */
public interface DaSatisfactionEvaluationMapper extends BaseMapper<DaSatisfactionEvaluation> {

    IPage<SatisfactionEvaluationVO> page(Page<SatisfactionEvaluationVO> page, @Param("request") SatisfactionEvaluationRequest request);
}
