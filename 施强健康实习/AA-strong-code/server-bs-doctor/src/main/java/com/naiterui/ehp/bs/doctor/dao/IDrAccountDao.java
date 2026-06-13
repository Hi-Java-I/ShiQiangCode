package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrAccount;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IDrAccountDao extends IEntityDao<DrAccount, Long> {

    /**
     * 根据医生ID获取账户
     * DrAccountDaoImpl.getDrAccountById()
     * @Author guoyongxiang
     * @Date 2016年1月13日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    DrAccount getDrAccountById(Long doctorId);

    /**
     * 根据医生ID获取读锁医生账户
     * DrAccountDaoImpl.getDrAccountByIdLock()
     * @Author guoyongxiang
     * @Date 2016年1月13日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    DrAccount getDrAccountByIdLock(Long doctorId);

}