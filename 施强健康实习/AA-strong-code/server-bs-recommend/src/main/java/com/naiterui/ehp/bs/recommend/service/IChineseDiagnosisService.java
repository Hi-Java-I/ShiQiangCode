package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;

import java.io.IOException;
import java.util.List;

/**
 * 中医诊断service
 */
public interface IChineseDiagnosisService {

    /**
     * 常用诊断库(标准诊断)使用更新
     * @param doctorId
     * @param diagnoses
     * @return
     */
    List<DiagnosisVO> updateCommonDiagnosis(Long doctorId, List<Diagnosis> diagnoses) throws BusinessException;
    
    /**
     * 创建中医诊断索引
     * @return
     */
    long createDiagnosisIndexData() throws IOException;

    /**
     * 根据关键字搜索中医诊断
     * @param doctorId
     * @param key
     * @param skuIds
     * @param paramVo
     *
     * @return
     */
    PageVO<DiagnosisVO> searchDiagnosisList(Long doctorId, String key, List<Long> skuIds, PageParamVO paramVo);

    void deleteDiagnosisIndex();

}
