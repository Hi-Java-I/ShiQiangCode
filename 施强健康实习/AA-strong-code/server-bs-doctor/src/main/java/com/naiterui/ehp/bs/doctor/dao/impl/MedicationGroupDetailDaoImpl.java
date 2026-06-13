package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrMedicationGroupDetail;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IMedicationGroupDetailDao;

/**
 * 药品分组详情
 * @author : linhf
 * @Date : 2017年6月11日 下午6:10:45
 */
@Repository
public class MedicationGroupDetailDaoImpl extends DefaultBaseDaoImpl<DrMedicationGroupDetail, Long> implements IMedicationGroupDetailDao {
    /**
     * 批量添加
     * MedicationGroupDetailDaoImpl.saveMedicationByGroupId()
     * <p>@Param : groupId 商品分组ID </p>
     * <p>@Param : doctorId 医生ID</p>
     * <p>@Param : medicationIds 商品ID集合</p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2017年6月12日 上午10:35:03</p>
     * @return :
     */
    @Override
    public void saveMedicationByGroupId(Long groupId, Long doctorId, List<Long> medicationIds) {
        String sql = "insert into dr_medication_group_detail(group_id, doctor_id, medication_id, created_at, created_by, changed_at, changed_by, version) values (?, ?, ?, now(), ?, now(), ?, 0) ";
        if (medicationIds != null && medicationIds.size() > 0) {
            List<Object[]> parameters = new ArrayList<>();
            for (Long medicationId : medicationIds) {
                parameters.add(new Object[] { groupId, doctorId, medicationId, "doctorSystem", "doctorSystem" });
            }
            super.batch(sql, parameters);
        }
    }

    /**
     * 根据分组ID及药品ID删除分组药品
     * MedicationGroupDetailDaoImpl.deletGroupMedictionId()
     * <p>@Param : groupId 商品分组ID </p>
     * <p>@Param : medicationIds 商品ID集合</p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2017年6月14日 下午8:51:24</p>
     * @return :
     */
    @Override
    public void deletGroupMedictionId(Long groupId, String medictionIds) {
        super.executeSQL("delete from dr_medication_group_detail where group_id=" + groupId + " and medication_id in(" + medictionIds + ")");
    }

    /**
     * 根据分组ID及有效药品ID删除无效药品记录
     * MedicationGroupDetailDaoImpl.updateMedicationIds()
     * <p>@Param : groupId 商品分组ID </p>
     * <p>@Param : medicationIds 保留的商品ID集合(删除此商品以外的商品)</p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2017年6月14日 下午9:09:59</p>
     * @return :
     */
    @Override
    public void updateMedicationIds(Long groupId, String medictionIds) {
        super.executeSQL("delete from dr_medication_group_detail where group_id=" + groupId + " and medication_id not in(" + medictionIds + ")");

    }

    /**
     * 根据分组ID查询药品ID列表
     * MedicationGroupDetailDaoImpl.getMedicationIdsByGroupId()
     * <p>@Param : groupId 商品分组ID </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2017年6月15日 上午10:55:24</p>
     * @return :
     */
    @Override
    public List<DrMedicationGroupDetail> getMedicationIdsByGroupId(Long groupId) {
        return this.find("from DrMedicationGroupDetail where groupId = ? order by createdAt desc", groupId);
    }

}
