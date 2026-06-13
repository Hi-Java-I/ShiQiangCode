package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.LabelAnalysisVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS(DsName.ANALYSE)
public interface LabelAnalysisMapper  extends BaseMapper<Object> {

    List<LabelAnalysisVO> findSummaryData(  @Param("pageStart") Integer pageStart, @Param("pageNum") Integer pageNum, @Param("doctorIds") List<Long> doctorIds);

    List<LabelAnalysisVO> exportSummaryData(@Param("dateGte") String dateGte, @Param("dateLte") String dateLte,  @Param("doctorIds") List<Long> doctorIds);
    Long findCountAnalysis( @Param("doctorIds") List<Long> doctorIds);

    List<LabelAnalysisVO> findCmsRecom(@Param("dateGte") String dateGte, @Param("dateLte") String dateLte, @Param("doctorIds") List<Long> doctorIds);
    List<LabelAnalysisVO> findCmsPatient(@Param("dateGte") String dateGte, @Param("dateLte") String dateLte, @Param("doctorIds") List<Long> doctorIds);
    List<LabelAnalysisVO> findCmsInterview(@Param("dateGte") String dateGte, @Param("dateLte") String dateLte, @Param("doctorIds") List<Long> doctorIds);
    List<LabelAnalysisVO> findCmsSales(@Param("dateGte") String dateGte, @Param("dateLte") String dateLte, @Param("doctorIds") List<Long> doctorIds);

}
