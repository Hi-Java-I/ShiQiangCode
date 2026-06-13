package com.naiterui.ehp.bs.cms.modules.recommend.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.recommend.request.DiagnosisRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.request.IntelligenceRecomRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.IntelligenceRecomVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public interface IDiagnosisService {

    /**
     * 根据处方类型获取诊断
     * @param request
     * @return
     */
    List<DiagnosisRecomVO> getDiagnosisListByRecomType(DiagnosisRequest request);

    /**
     * 智能处方分析查询
     * @param request
     * @return
     */
    List<IntelligenceRecomVO> queryIntelligenceRecomList(IntelligenceRecomRequest request);

    /**
     * 智能处方分析导出
     * @param request
     * @param httpRequest
     * @param httpResponse
     */
    void exportntelligenceRecomList(IntelligenceRecomRequest request,
                                    HttpServletRequest httpRequest,
                                    HttpServletResponse httpResponse) throws IOException, BusinessException;

}
