package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecomDiagnosisHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
* 处方推荐诊断修改历史记录表
*
* @author zzw
* @date 2021-11-02 15:37:12
*/
@Mapper
@DS(DsName.EHP)
public interface PrescriptionRecomDiagnosisHistoryMapper extends BaseMapper<PrescriptionRecomDiagnosisHistory>{

    void insertBatch(List<PrescriptionRecomDiagnosisHistory> list);

    @Transactional(readOnly = true)
    List<PrescriptionRecomDiagnosisHistory> selectByRecomIdAndHistoryId(@Param("recomId") Long recomId,@Param("historyId") Long historyId);
}