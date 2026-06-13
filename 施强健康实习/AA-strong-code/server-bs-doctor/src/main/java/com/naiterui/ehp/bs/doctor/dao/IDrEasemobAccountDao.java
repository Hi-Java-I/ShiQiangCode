package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrEasemobAccount;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IDrEasemobAccountDao extends IEntityDao<DrEasemobAccount, Long> {

    /**
     * 根据医生ID获取环信账户信息
     * DrEasemobAccountDaoImpl.getAccountByDoctorId()
     * @Author guoyongxiang
     * @Date 2017年2月22日
     * @since 1.0.0
     * @param appName
     * @param username
     * @return
     */
    DrEasemobAccount getAccountByUsername(String appName, String username);

}