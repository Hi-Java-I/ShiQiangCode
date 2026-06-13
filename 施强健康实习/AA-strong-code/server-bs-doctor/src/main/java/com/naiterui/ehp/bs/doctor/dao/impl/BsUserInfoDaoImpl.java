package com.naiterui.ehp.bs.doctor.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IBsUserInfoDao;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BsUserInfoDaoImpl extends DefaultBaseDaoImpl<BsUserInfo, Long> implements IBsUserInfoDao {

    @Override
    public BsUserInfo getBsUserInfoByUcId(Long ucUserId) {
        List<BsUserInfo> list = super.find("from BsUserInfo where uc_user_id=?", ucUserId);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public BsUserInfo getBsUserInfoByStaffSn(String staffSn) {
        List<BsUserInfo> list = super.find(String.format("from BsUserInfo where erp_id=%s and flag=0", staffSn));
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }
}