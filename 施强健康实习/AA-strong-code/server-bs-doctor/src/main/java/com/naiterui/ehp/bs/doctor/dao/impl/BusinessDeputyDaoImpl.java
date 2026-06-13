/**
 *
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.BusinessDeputy;
import com.naiterui.ehp.bs.doctor.dao.IBusinessDeputyDao;

@Repository
public class BusinessDeputyDaoImpl extends DefaultBaseDaoImpl<BusinessDeputy, Long> implements IBusinessDeputyDao {

    @Override
    public BusinessDeputy getBusinessByPhone(String phone) {
        List<BusinessDeputy> list = this.find("from BusinessDeputy where phoneNum=?", phone);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    /**
     * 根据商代ID查询商代信息
     * IBusinessDeputyDao.getBusinessById()
     * <p>@Param : businessId 商务代表id </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年9月2日 上午11:33:59</p>
     *
     * @return :
     */
    @Override
    public BusinessDeputy getBusinessById(Long businessId) {
        List<BusinessDeputy> list = this.find("from BusinessDeputy where id=?", businessId);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }
}
