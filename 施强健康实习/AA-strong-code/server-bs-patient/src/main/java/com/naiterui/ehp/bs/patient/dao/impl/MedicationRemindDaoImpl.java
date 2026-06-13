package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IMedicationRemindDao;
import com.naiterui.ehp.bs.patient.domain.MedicationRemind;

@Repository
public class MedicationRemindDaoImpl extends DefaultBaseDaoImpl<MedicationRemind,Long> implements IMedicationRemindDao {
    /**
     * 获得患者的用药提醒记录
     * @Author fanjd
     * @Date 2018年1月10日
     * @since 1.0.0
     * @param patientId
     * @return
     * @see com.naiterui.ehp.bs.patient.dao.IMedicationRemindDao#getMedicationRemind(java.lang.Long)
     */
    @Override
    public MedicationRemind getMedicationRemind(Long patientId) {
        String hql = "from MedicationRemind where patientId = ?";
        List<MedicationRemind> result = super.find(hql, patientId);
        return result.size() > 0 ? result.get(0) : null;
    }

    /**
     * 根据标签获得否和条件且未过期的用药提醒记录
     * @Author fanjd
     * @Date 2018年1月10日
     * @since 2.14.0
     * @param labelType
     * @return
     */
    @Override
    public List<MedicationRemind> getMedicationRemindList(Integer labelType, Date queryDate) {
        return super.sqlQuery2Bean(MedicationRemind.class, "select patient_id  as patientId ,remind_content  as remindContent, DATEDIFF(expire_at,now())   as surplusDays  from  take_medication_remind  where  label_type = (label_type|?) and   expire_at >= ?", new Object[]{labelType, queryDate});

    }

    @Override
    public void removeMedicationRemind(Long patientId) {
        String sql = "delete from take_medication_remind where patient_id=?";
        super.executeSQL(sql, patientId);
    }
}
