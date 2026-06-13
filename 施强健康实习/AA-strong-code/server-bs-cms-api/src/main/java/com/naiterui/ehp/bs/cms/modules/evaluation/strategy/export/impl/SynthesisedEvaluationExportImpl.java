package com.naiterui.ehp.bs.cms.modules.evaluation.strategy.export.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bs.cms.modules.evaluation.model.SynthesisedEvaluationExcel;
import com.naiterui.ehp.bs.cms.modules.evaluation.strategy.export.IEvaluationExportStrategy;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.WesternMedicineExcel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component("synthesisedEvaluationExport")
public class SynthesisedEvaluationExportImpl implements IEvaluationExportStrategy {

    @Override
    public void exportEvaluationRecords(HttpServletResponse response, List<SynthesisedEvaluationVO> recordVOList) throws IOException {
        List<SynthesisedEvaluationExcel> evaluationExcels = new ArrayList<>();
        if (ArrayUtil.isNotEmpty(recordVOList)) {
            evaluationExcels = BeanUtil.copyToList(recordVOList, SynthesisedEvaluationExcel.class);
        }
        EasyExcel.write(response.getOutputStream(), SynthesisedEvaluationExcel.class).sheet("综合评价记录导出明细").doWrite(evaluationExcels);
    }

}
