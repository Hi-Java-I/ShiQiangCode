package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.CancelReason;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.ICancelReasonDao;

/**
 * Created by 王泽浩 on 16/7/28.
 */
@Repository
public class CancelReasonDaoImpl extends DefaultBaseDaoImpl<CancelReason, Long> implements ICancelReasonDao {
    @Override
    public List<CancelReason> getListByUserType(int userType) {
        String hql = "FROM CancelReason CR WHERE CR.userType = ? ORDER BY CR.createdAt ASC";
        return super.find(hql, userType);
    }
}
