package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.product.remote.model.SkuChineseAgencyDTO;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionBusinessRelation;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecomDetail;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.RecomNum;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Set;


@DS(DsName.EHP)
public interface PrescriptionRecomDetailMapper extends BaseMapper<PrescriptionRecomDetail> {

    void insertBatch(@Param("list") List<PrescriptionRecomDetail> list);

    @Transactional(readOnly = true)
    List<PrescriptionRecomDetail> selectByRecomIds(@Param("recomIds") List<Long> recomIds);

    @Transactional(readOnly = true)
    List<PrescriptionRecomDetail> selectByRecomId(@Param("recomId") Long recomId);

    @Transactional(readOnly = true)
    List<RecomNum> selectCountByRecomIds(@Param("recomIds") List<Long> recomIds);

    void deleteByRecomIds(@Param("recomIds") List<Long> recomIds);

    void deleteByPrescriptionRecomId(@Param("prescriptionRecomId") Long prescriptionRecomId);

    void logicDeleteByPrescriptionRecomId(@Param("prescriptionRecomId") Long prescriptionRecomId, @Param("changedAt") Date changedAt, @Param("changedBy") String changedBy);

    void deleteByMedicineId(@Param("medicineId") Long medicineId);

    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Transactional(readOnly = true)
    List<Long> selectRecomIdByMedicineId(@Param("medicineId") Long medicineId);

    void updateMedicineIdByMedicineId(@Param("originalMedicineId") Long originalMedicineId,
                                      @Param("medicineId") Long medicineId,
                                      @Param("medicineCode") String medicineCode,
                                      @Param("medicineName") String medicineName,
                                      @Param("medicineNum") Integer medicineNum,
                                      @Param("medicineCycle") Double medicineCycle,
                                      @Param("medicineCycleUnit") String medicineCycleUnit);

    void updateEffective(@Param("id") Long id, @Param("effective") Integer effective);

    @Transactional(readOnly = true)
    List<PrescriptionRecomDetail> selectAll();

    Integer updateEffectiveByMedicineIdAndAgencyId(@Param("request") List<SkuChineseAgencyDTO> request, @Param("effective") Integer effective);

    /**
     * # 查询无效效处方
     * @return
     */
    Set<Long> selectMedicineIdByEffective();

    List<PrescriptionBusinessRelation> queryRecommendPrescriptionRelationPrescription(String prescriptionSn);
}
