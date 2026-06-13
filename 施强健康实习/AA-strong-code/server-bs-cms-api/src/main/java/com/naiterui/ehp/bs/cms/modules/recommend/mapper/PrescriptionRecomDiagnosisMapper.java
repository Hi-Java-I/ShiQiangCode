package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecomDiagnosis;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;


@DS(DsName.EHP)
public interface PrescriptionRecomDiagnosisMapper extends BaseMapper<PrescriptionRecomDiagnosis> {

    void insertBatch(List<PrescriptionRecomDiagnosis> list);

    @Transactional(readOnly = true)
    List<PrescriptionRecomDiagnosis> selectByRecomIds(@Param("recomIds") List<Long> recomIds);

    @Transactional(readOnly = true)
    List<PrescriptionRecomDiagnosis> selectByRecomId(@Param("recomId") Long recomId);

    @Transactional(readOnly = true)
    List<PrescriptionRecomDiagnosis> getByRecomId(@Param("recomId") Long recomId);

    void deleteByPrescriptionRecomId(@Param("prescriptionRecomId") Long prescriptionRecomId);

    void logicDeleteByPrescriptionRecomId(@Param("prescriptionRecomId") Long prescriptionRecomId, @Param("changedAt") Date changedAt, @Param("changedBy") String changedBy);

    void deleteByRecomIds(@Param("recomIds") List<Long> recomIds);

    void updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
