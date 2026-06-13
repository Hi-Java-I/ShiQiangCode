package com.naiterui.ehp.bs.cms.modules.evaluation.strategy.export.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bs.cms.modules.evaluation.model.DaEvaluationExcel;
import com.naiterui.ehp.bs.cms.modules.evaluation.strategy.export.IEvaluationExportStrategy;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.WesternMedicineExcel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component("daEvaluationExport")
public class DaEvaluationExportImpl implements IEvaluationExportStrategy {

    @Override
    public void exportEvaluationRecords(HttpServletResponse response, List<SynthesisedEvaluationVO> recordVOList) throws IOException {
        List<DaEvaluationExcel> daEvaluationExcels = new ArrayList<>();
        if (ArrayUtil.isNotEmpty(recordVOList)) {
            daEvaluationExcels = BeanUtil.copyToList(recordVOList, DaEvaluationExcel.class);
        }
        EasyExcel.write(response.getOutputStream(), DaEvaluationExcel.class).sheet("健管评价记录导出明细").doWrite(daEvaluationExcels);
    }
}
