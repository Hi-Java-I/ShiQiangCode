package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.request.IntelligenceRecomRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.IntelligenceRecomVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS(DsName.EHP)
public interface DiagnosisMapper {

    /**
     * 获取中医处方诊断
     * @return
     */
    List<DiagnosisRecomVO> getCnDiagnosisList(@Param("searchKey") String searchKey);

    /**
     * 获取西医处方诊断
     *
     * @return
     */
    List<DiagnosisRecomVO> getDrDiagnosisList(@Param("searchKey") String searchKey, @Param("dataVersion") Integer dataVersion);

    /**
     * 根据诊断获取处方信息
     * @param request
     * @return
     */
    List<IntelligenceRecomVO> queryRecomInfoByDiagnosisIds(@Param("request") IntelligenceRecomRequest request);

}
