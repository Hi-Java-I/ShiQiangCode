/**
 *
 */
package com.naiterui.ehp.bs.recommend.dao;

import java.util.List;

import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * @author guoyongxiang
 * @since 2.9.0
 */
public interface IMedicationRecomDiagnosisDao extends IEntityDao<DrMedicationRecomDiagnosis, Long> {
    /**
     * 根据推荐ID获取诊断信息
     * IMedicationRecomDiagnosisDao.getRecomDiagnosisByRecomId()
     * @Date 2017年12月19日
     * @since 2.14
     * @param recommendId
     * @return
     */
    List<DrMedicationRecomDiagnosis> getRecomDiagnosisByRecomId(Long recommendId);

    /**
     * 根据处方id查询处方诊断记录
     * <p>
     *      和上一个方法的逻辑一致，只是去除了 prescription_type 的查询条件
     * </>
     *
     * @author liuqiuyi
     * @date 2022/6/9 16:32
     */
    List<DrMedicationRecomDiagnosis> getRecomByRecomId(Long recommendId);

    List<DrMedicationRecomDiagnosis> getRecomDiagnosisByRecomIdAsc(Long recommendId);

    List<DrMedicationRecomDiagnosis> findByRecommendIdIn(List<Long> recommendIds);

    /**
     * 获取处方诊断列表
     * @param recommendIds
     * @param prescriptionType 0线上、1线下
     * @return
     */
    List<DrMedicationRecomDiagnosis> getRecomDiagnosisByRecomIdAndType(Long recommendIds, Integer prescriptionType);
}
