package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.BusinessDeputy;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IBusinessDeputyDao extends IEntityDao<BusinessDeputy, Long> {

    BusinessDeputy getBusinessByPhone(String phone);

    /**
     * 根据商代ID查询商代信息
     * IBusinessDeputyDao.getBusinessById()
     * <p>@Param : businessId 商务代表id </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年9月2日 上午11:33:59</p>
     * @return :
     */
    BusinessDeputy getBusinessById(Long businessId);
}