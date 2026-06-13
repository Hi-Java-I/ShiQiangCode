/**
 *
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientGroup;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IPatientGroupDao;

@Repository
public class PatientGroupDaoImpl extends CompatibleBaseDaoImpl<PatientGroup, Long> implements IPatientGroupDao {

    @Override
    public List<PatientGroup> getPatientGroupList(Long doctorId) {
        return super.find("from PatientGroup where doctorId = ? order by createdAt desc", doctorId);
    }

    @Override
    public boolean findExistNameByDoctorId(Long doctorId, String groupName, Long groupId) {
        String hql = "select count(*) from PatientGroup where doctorId = ? and name = ? ";
        List<Long> list = super.findForAny(hql, new Object[]{doctorId, groupName});
        if (list != null && list.size() > 0) {
            // 数量>0，表示存在
            return list.get(0) > 0;
        }
        return false;
    }

    /**
     * 批量查询患者分组名称
     * @Author YongYang
     * @Date 2017年3月2日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    @Override
    public List<?> findPatientGroupNameList(String groupIds) {
        String sql = "SELECT name FROM dr_patient_group WHERE id IN(" + groupIds + ")";
        List<?> list = super.findBySQLQuery(sql);
        return list;
    }

    @Override
    public List<PatientGroup> getGroupListByPatient(Long doctorId, Long patientId) {
        String sql = "select g.id, g.name from dr_patient_group g INNER JOIN dr_patient_group_detail gd on g.id=gd.group_id "
                + " where g.doctor_id=? and gd.patient_id=? order by g.created_at desc";
        List<Object[]> result = super.findBySQLQuery(sql, doctorId, patientId);
        List<PatientGroup> groupList = new ArrayList<>();
        if (result != null) {
            for (Object[] objArray : result) {
                // 组id
                Long groupId = Long.valueOf(String.valueOf(objArray[0]));
                // 组名
                String groupName = String.valueOf(objArray[1]);
                PatientGroup group = new PatientGroup();
                group.setId(groupId);
                group.setName(groupName);
                groupList.add(group);
            }
        }
        return groupList;
    }

    @Override
    public long getGroupsCount(Set<Long> groupIds) {
        String hql = "SELECT count(*) from PatientGroup where id in (" + StringUtil.convertListToStr(groupIds) + ")";
        List<Long> list = super.findForAny(hql);
        if (list == null || list.size() <= 0) {
            return 0;
        }
        return list.get(0);
    }
}
