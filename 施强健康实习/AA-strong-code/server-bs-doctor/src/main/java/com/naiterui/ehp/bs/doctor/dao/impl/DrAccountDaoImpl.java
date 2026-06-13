/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrAccount;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrAccountDao;

/**
 * 账户服务持久层
 * @author guoyongxiang
 * @since 2.0.0
 */
@Repository
public class DrAccountDaoImpl extends DefaultBaseDaoImpl<DrAccount, Long> implements IDrAccountDao {

    /**
     * @Author guoyongxiang
     * @Date 2016年1月13日
     * @since 2.0.0
     * @param doctorId
     * @return
     * @see IDrAccountDao#getDrAccountById(Long)
     */
    @Override
    public DrAccount getDrAccountById(Long doctorId) {
        String hql = "from DrAccount where doctorId=?";
        List<DrAccount> account = super.find(hql, doctorId);
        if (account.size() > 0) {
            return account.get(0);
        }
        return null;
    }

    /**
     * @Author guoyongxiang
     * @Date 2016年1月13日
     * @since 2.0.0
     * @param doctorId
     * @return
     * @see IDrAccountDao#getDrAccountByIdLock(java.lang.Long)
     */
    @Override
    public DrAccount getDrAccountByIdLock(Long doctorId) {
        String hql = "from DrAccount where doctorId=?";
        List<DrAccount> account = super.findByLock(hql, doctorId);
        if (account.size() > 0) {
            return account.get(0);
        }
        return null;
    }

}
