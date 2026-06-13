package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.MedicationGroupRecomRel;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IMedicationGroupRecomRelDao;

@Repository
public class MedicationGroupRecomRelDaoImpl extends DefaultBaseDaoImpl<MedicationGroupRecomRel, Long> implements IMedicationGroupRecomRelDao {

    @Override
    public MedicationGroupRecomRel getGroupRecomRelByInfo(Long groupId, Long replacePid, Long recomPid) {
        List<MedicationGroupRecomRel> boxList = this.find(" from MedicationGroupRecomRel where groupId = ? and recomPid = ? and pid = ? ", groupId, recomPid, replacePid);
        if (boxList != null && boxList.size() > 0) {
            return boxList.get(0);
        } else {
            return null;
        }
    }

    @Override
    public List<MedicationGroupRecomRel> getGroupRecomRelListByRecomId(Long groupId, Long recomPid) {
        return this.find(" from MedicationGroupRecomRel where groupId = ? and recomPid = ?  ", groupId, recomPid);
    }

    @Override
    public List<MedicationGroupRecomRel> getBoxRecomByGroupId(Long groupId) {
        return this.find(" from MedicationGroupRecomRel where groupId = ?  ", groupId);
    }

}
