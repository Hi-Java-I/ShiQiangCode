package com.naiterui.ehp.bs.cms.modules.oms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.evaluation.remote.domain.vo.PennantRewardRecordDetailVO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.EvaluationUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.EfEvaluation;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.ConsultEvaluationQueryDTO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.EvaluationConsultDetailVO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.EvaluationConsultVO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.PageResult;
import com.xxl.job.core.biz.model.ReturnT;

import java.util.List;

public interface IEvaluationService extends IService<EfEvaluation> {

    /**
     * 定时审核评价
     * @return
     * @param param
     */
    ReturnT<String> evaluationAutoAudit(String param);

    /**
     * 66二期评价任务初始化
     * @return
     * @param param
     */
    // CommonResponse<Object> initEvaluation(String param);

    /**
     * 问诊评价列表
     *
     * @param current
     * @param size
     * @param queryDTO
     * @return {@link CommonResponse <  PageResult <  EvaluationConsultVO >>}
     * @author lx
     * @date 2022/4/15 15:56
     */
    CommonResponse<PageResult<EvaluationConsultVO>> pageEvaluation(Integer current, Integer size, ConsultEvaluationQueryDTO queryDTO);


    /**
     * 问诊评价详情
     *
     * @param evaluationId
     * @return {@link CommonResponse<  EvaluationConsultDetailVO >}
     * @author lx
     * @date 2022/4/15 15:55
     */
    CommonResponse<EvaluationConsultDetailVO> consultEvaluateDetail(Long evaluationId);

    /**
     * 评价记录不分页
     *
     * @param queryDTO
     * @return {@link CommonResponse<  EvaluationConsultVO >}
     * @author lx
     * @date 2022/4/15 15:55
     */
    CommonResponse<List<EvaluationConsultVO>> listEvaluation(ConsultEvaluationQueryDTO queryDTO);

    /**
     * 审核评价
     * @param evaluationUpdateDTO
     * @return
     * */
    CommonResponse<Boolean> auditEvaluation(EvaluationUpdateDTO evaluationUpdateDTO);

    /**
     * 精选/发布评价
     * @param evaluationUpdateDTO
     * @return
     * */
    CommonResponse<Boolean> chosenEvaluation(EvaluationUpdateDTO evaluationUpdateDTO);

    CommonResponse<PennantRewardRecordDetailVO> pennantRewardRecordDetail(Long pennantRewardRecordId);


    // ReturnT<String> handleEvaluationAgencyId(String param);
}
