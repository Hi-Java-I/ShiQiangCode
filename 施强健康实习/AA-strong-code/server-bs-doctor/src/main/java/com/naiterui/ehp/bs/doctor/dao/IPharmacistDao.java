package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.Pharmacist;

/**
 * @author guoyongxiang
 * @date 2020/2/26 19:03
 * @since 1.0.0
 */
public interface IPharmacistDao extends IEntityDao<Pharmacist, Long> {

    /**
     * 根据身份证号查询用户
     * @param cardNo
     * @return
     */
    Pharmacist findByCardNo(String cardNo);
}
