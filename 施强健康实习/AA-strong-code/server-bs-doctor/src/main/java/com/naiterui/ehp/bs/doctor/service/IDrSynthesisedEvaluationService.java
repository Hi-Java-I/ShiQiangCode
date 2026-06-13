package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.evaluation.SynthesisedEvaluationDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.SynthesisedEvaluationRequest;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.domain.SynthesisedEvaluation;

import java.util.List;

/**
 * <p>
 * 医生综合评价 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
public interface IDrSynthesisedEvaluationService extends IService<SynthesisedEvaluation> {

    /**
     * 添加评价
     */
    Boolean addEvaluation(SynthesisedEvaluationDTO evaluationDTO) throws BusinessException;

    /**
     * 批量保存综合评价
     *
     * @param evaluations
     */
    void batchSaveEvaluation(List<SynthesisedEvaluation> evaluations);

    /**
     * 删除已统计记录
     */
    void delEvaluationByDoctorIdAndMonth(List<Long> doctorIds, String month);

    /**
     * 评价分页列表
     *
     * @param request
     * @return
     */
    PageResult<SynthesisedEvaluationVO> getEvaluationList(SynthesisedEvaluationRequest request) throws BusinessException;
}
