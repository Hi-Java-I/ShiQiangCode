/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.MedicationGroup;
import com.naiterui.ehp.bs.doctor.dao.IMedicationGroupDao;

/**
 * @Description 药品分组持久层实现类
 */
@Repository
public class MedicationGroupDaoImpl extends DefaultBaseDaoImpl<MedicationGroup, Long> implements IMedicationGroupDao {

    @Override
    public List<MedicationGroup> getGroupByDr(Long doctorId) {
        return this.find("from MedicationGroup where doctorId = ? order by changedAt desc", doctorId);
    }

    @Override
    public void removeGroupByIds(Long doctorId, String ids) {
        super.executeSQL("delete from dr_medication_group where doctor_id=? and id in(" + ids + ")", doctorId);
    }

    /**
     * <根据doctorId查询分组名>
     * @param doctorId
     * @param name
     * @return long <返回值描述>
     * @Throws 异常信息
     * @History 2015-7-27 下午6:10:48 by guoyongxiang
     */
    @Override
    public long getCountByGroupName(Long doctorId, String name) {
        return this.getCount("from MedicationGroup where doctorId=? and name=?", doctorId, name);
    }
}
