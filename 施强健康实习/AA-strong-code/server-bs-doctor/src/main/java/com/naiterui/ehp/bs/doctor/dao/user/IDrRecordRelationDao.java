package com.naiterui.ehp.bs.doctor.dao.user;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;

import java.util.List;

/**
 * 医生备案结构关系
 * @author 王泽浩
 * @since 1.0.0
 */
public interface IDrRecordRelationDao extends IEntityDao<DrRecordRelation, Long> {

    /**
     * 根据医生ID获取医生备案机构
     * @param doctorId 医生ID
     * @return
     */
    List<DrRecordRelation> getByDoctorId(long doctorId);
}
