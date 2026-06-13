/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrEasemobAccount;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrEasemobAccountDao;

/**
 * 环信账户表持久层
 * @author guoyongxiang
 * @since 1.0.0
 */
@Repository
public class DrEasemobAccountDaoImpl extends DefaultBaseDaoImpl<DrEasemobAccount, Long> implements IDrEasemobAccountDao {

    /**
     * @Author guoyongxiang
     * @Date 2017年2月22日
     * @since 1.0.0
     * @param appName
     * @param doctorId
     * @return
     * @see IDrEasemobAccountDao#getAccountByUsername(java.lang.String,
     *      java.lang.String)
     */
    @Override
    public DrEasemobAccount getAccountByUsername(String appName, String username) {
        List<DrEasemobAccount> list = super.find("from DrEasemobAccount where appName=? and username=?", appName, username);
        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

}
