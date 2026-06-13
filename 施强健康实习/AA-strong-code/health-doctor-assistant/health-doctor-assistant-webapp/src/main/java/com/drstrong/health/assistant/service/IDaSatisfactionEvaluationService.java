package com.drstrong.health.assistant.service;

import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.drstrong.health.assistant.entity.DaSatisfactionEvaluation;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.model.request.SatisfactionEvaluationRequest;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationResp;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationVO;
import com.drstrong.health.assistant.model.response.excel.SatisfactionEvaluationExcel;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.EvaluationPushMqMsg;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 满意度评价 服务类
 * </p>
 *
 * @author zzw
 * @since 2023-02-08
 */
public interface IDaSatisfactionEvaluationService extends IService<DaSatisfactionEvaluation> {

    /**
     * 生成满意度评价数据
     *
     * @return
     */
    @Deprecated
    DaSatisfactionEvaluation createEvaluation(Long ucPatientId, Date start, Date end, List<Long> effWorkIds);

    @Transactional(rollbackFor = Exception.class)
    DaSatisfactionEvaluation createEvaluationNew(Long ucPatientId, Date start, Date end, List<WorkOrderInfoRespDto> workOrderInfoRespDtos, Integer pushType);


    void pushEvaluationCard(EvaluationPushMqMsg mqMsg);

    /**
     * 满意度评价分页列表
     *
     * @param request
     * @return
     */
    PageResult<SatisfactionEvaluationVO> evaluationPageList(SatisfactionEvaluationRequest request);

    /**
     * 导出评价数据
     *
     * @param request
     * @return
     */
    List<SatisfactionEvaluationExcel> exportSatisfactionEvaluation(SatisfactionEvaluationRequest request);

    Integer getEvaluationStatus(SatisfactionEvaluationRequest request);

    List<SatisfactionEvaluationResp> listByWorkOrderId(Long workOrderId);

    void evaluationCompensate(LocalDate startDate, LocalDate endDate);
}
