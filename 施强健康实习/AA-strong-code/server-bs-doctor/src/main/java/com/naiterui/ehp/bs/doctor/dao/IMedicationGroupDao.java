package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.MedicationGroup;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IMedicationGroupDao extends IEntityDao<MedicationGroup, Long> {

    /**
     * <根据医生ID查询药品分组>
     * @param doctorId
     * @return List<MedicationGroup> <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-22 上午11:17:15 by guoyongxiang
     */
    List<MedicationGroup> getGroupByDr(Long doctorId);

    /**
     * <批量删除分组>
     * @param ids void <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-26 下午6:34:10 by guoyongxiang
     */
    void removeGroupByIds(Long doctorId, String ids);

    /**
     * <根据doctorId查询分组名>
     * @param doctorId
     * @param name
     * @return long <返回值描述>
     * @Throws 异常信息
     * @History 2015-7-27 下午6:10:48 by guoyongxiang
     */
    long getCountByGroupName(Long doctorId, String name);

}