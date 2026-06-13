package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.MedicationBoxRecomRel;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IMedicationBoxRecomRelDao;

@Repository
public class MedicationBoxRecomRelDaoImpl extends DefaultBaseDaoImpl<MedicationBoxRecomRel, Long> implements IMedicationBoxRecomRelDao {

    @Override
    public List<MedicationBoxRecomRel> getBoxRecomByDrId(Long doctorId) {
        List<MedicationBoxRecomRel> boxList = this.find(" from MedicationBoxRecomRel where doctorId = ? ", doctorId);
        return boxList;
    }

    @Override
    public List<MedicationBoxRecomRel> getBoxRecomRelByRecomId(Long doctorId, Long recomPid) {
        List<MedicationBoxRecomRel> boxList = this.find(" from MedicationBoxRecomRel where doctorId = ? and recomPid = ? ", doctorId, recomPid);
        return boxList;
    }

    @Override
    public void deleteByPIds(Long doctorId, Set<Long> pids) {
        String sql = "delete from dr_medication_box_recom_rel where doctor_id = ? and recom_pid in (" + StringUtil.convertListToStr(pids) + ") ";
        super.executeSQL(sql, doctorId);
    }

    @Override
    public List<MedicationBoxRecomRel> getRecomListByPids(Long doctorId, List<Long> pidList) {
        String pids = StringUtil.convertListToStr(pidList);
        String hql = " from MedicationBoxRecomRel where doctorId = ? and pid in (" + pids + ")";
        List<MedicationBoxRecomRel> list = this.find(hql, doctorId);
        return list;
    }

    @Override
    public void deleteByIds(Set<Long> ids) {
        String idStr = StringUtil.convertListToStr(ids);
        String sql = " delete from dr_medication_box_recom_rel where id in (" + idStr + ")";
        super.executeSQL(sql);
    }
}
