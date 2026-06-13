package com.naiterui.ehp.bs.cms.modules.evaluation.strategy.export;

import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * @author zzw
 * @since 2023/10/19
 * 评价导出接口
 */
public interface IEvaluationExportStrategy {

    /**
     * 导出评价记录
     *
     * @param response
     * @param recordVOList
     * @throws IOException
     */
    void exportEvaluationRecords(HttpServletResponse response, List<SynthesisedEvaluationVO> recordVOList) throws IOException;

}
