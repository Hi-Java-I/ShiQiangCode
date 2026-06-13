package com.naiterui.ehp.bs.cms.modules.oms.service;

import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.EvaluationUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.ConsultEvaluationQueryDTO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.ConsultOrderQueryDTO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderConsultVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @Auther: lw
 * @Date: 2020/10/15
 * @Description:
 */
public interface OrderConsultService {
    /**
     * 分页获取药品明细
     * @param pageParamsVO
     * @return
     */
    PageVO<OrderConsultVO> queryPage(NewPageParamsVO pageParamsVO, OrderConsultVO orderConsult);

    /**
     * 导出问诊订单
     * @param pageParamsVO
     * @param request
     * @param response
     * @return
     */
    void export(NewPageParamsVO pageParamsVO, ConsultOrderQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    void exportConsultEvaluate(ConsultEvaluationQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException;

    /**
     * 批量审核
     * @param evaluationUpdateDTO
     */
    CommonResponse<Boolean> auditEvaluation(EvaluationUpdateDTO evaluationUpdateDTO);

    /**
     * 批量发布
     * @param evaluationUpdateDTO
     */
    void chosenEvaluation(EvaluationUpdateDTO evaluationUpdateDTO);

    /**
     * 导出审核评价
     * @param queryDTO
     * @param request
     * @param response
     * @return
     * */
    void exportAuditEvaluate(ConsultEvaluationQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException;

    /**
     * 导出精选或发布评价
     * @param queryDTO
     * @param request
     * @param response
     * @return
     * */
    void exportChosenEvaluate(ConsultEvaluationQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException;
}