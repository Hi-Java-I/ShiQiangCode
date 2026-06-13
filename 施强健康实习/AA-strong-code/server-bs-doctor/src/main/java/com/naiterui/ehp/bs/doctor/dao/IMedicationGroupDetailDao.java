package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.DrMedicationGroupDetail;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IMedicationGroupDetailDao extends IEntityDao<DrMedicationGroupDetail, Long> {
    /**
     * 批量添加分组药品
     * IMedicationGroupDetailDao.saveMedicationByGroupId()
     * <p>@Param : groupId 商品分组ID </p>
     * <p>@Param : doctorId 医生ID</p>
     * <p>@Param : medicationIds 商品ID集合</p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2017年6月12日 上午10:30:46</p>
     * @return :
     */
    void saveMedicationByGroupId(Long groupId, Long doctorId, List<Long> medicationIds);

    /**
     * 根据分组ID及药品ID删除分组药品
     * IMedicationGroupDetailDao.deletGroupMedictionId()
     * <p>@Param : groupId 商品分组ID </p>
     * <p>@Param : medicationIds 将要删除的商品ID集合</p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2017年6月14日 下午8:50:13</p>
     * @return :
     */
    void deletGroupMedictionId(Long groupId, String medictionIds);

    /**
     * 根据分组ID及有效药品ID删除无效药品记录
     * IMedicationGroupDetailDao.updateMedicationIds()
     * <p>@Param : groupId 商品分组ID </p>
     * <p>@Param : medicationIds 保留的商品ID集合(删除此商品以外的商品)</p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2017年6月14日 下午9:07:26</p>
     * @return :
     */
    void updateMedicationIds(Long groupId, String medictionIds);

    /**
     * 根据分组ID查询药品ID列表
     * IMedicationGroupDetailDao.getMedicationIdsByGroupId()
     * <p>@Param : groupId 商品分组ID </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2017年6月15日 上午10:54:05</p>
     * @return :
     */
    List<DrMedicationGroupDetail> getMedicationIdsByGroupId(Long groupId);
}
