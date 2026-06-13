/**
 *
 */
package com.naiterui.ehp.bs.recommend.dao.impl;

import com.google.common.collect.Lists;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDiagnosisDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

/**
 * @author guoyongxiang
 * @since 2.9.0
 */
@Repository
public class MedicationRecomDiagnosisDaoImpl extends DefaultBaseDaoImpl<DrMedicationRecomDiagnosis, Long> implements IMedicationRecomDiagnosisDao {

    private static final Logger log = LoggerFactory.getLogger(MedicationRecomDiagnosisDaoImpl.class);

    /**
     * 根据推荐ID获取诊断信息
     *
     * @param recommendId
     *
     * @return
     *
     * @Date 2017年12月19日
     * @see IMedicationRecomDiagnosisDao#getRecomDiagnosisByRecomId(java.lang.Long)
     * @since 2.14
     */
    @Override
    public List<DrMedicationRecomDiagnosis> getRecomDiagnosisByRecomId(Long recommendId) {
        String hql = " from DrMedicationRecomDiagnosis where prescriptionType = 0 and recommendId=? ";
        List<DrMedicationRecomDiagnosis> list = super.find(hql, recommendId);
        return list;
    }

    /**
     * 根据处方id查询处方诊断记录
     * <p>
     * 和上一个方法的逻辑一致，只是去除了 prescription_type 的查询条件
     * </>
     *
     * @param recommendId 处方id
     * @author liuqiuyi
     * @date 2022/6/9 16:32
     */
    @Override
    public List<DrMedicationRecomDiagnosis> getRecomByRecomId(Long recommendId) {
        if (Objects.isNull(recommendId)) {
            log.warn("invoke getRecomByRecomId() param is null!");
            return Lists.newArrayList();
        }
        String hql = " from DrMedicationRecomDiagnosis where recommendId=? ";
        return super.find(hql, recommendId);
    }

    @Override
    public List<DrMedicationRecomDiagnosis> getRecomDiagnosisByRecomIdAsc(Long recommendId) {
        String hql = " from DrMedicationRecomDiagnosis where prescriptionType = 0 and recommendId=? order by id asc";
        List<DrMedicationRecomDiagnosis> list = super.find(hql, recommendId);
        return list;
    }

    @Override
    public List<DrMedicationRecomDiagnosis> findByRecommendIdIn(List<Long> recommendIds) {
        return super.find("from DrMedicationRecomDiagnosis where prescriptionType = 0 and recommendId in (" + StringUtil.convertListToStr(recommendIds) + ")");
    }

    @Override
    public List<DrMedicationRecomDiagnosis> getRecomDiagnosisByRecomIdAndType(Long recommendId, Integer prescriptionType) {
        String hql = " from DrMedicationRecomDiagnosis where recommendId=? and prescriptionType=?";
        List<DrMedicationRecomDiagnosis> list = super.find(hql, recommendId, prescriptionType);
        return list;
    }
}
