package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IPharmacistDao;
import com.naiterui.ehp.bs.doctor.domain.Pharmacist;

/**
 * @author guoyongxiang
 * @date 2020/2/26 19:04
 * @since 1.0.0
 */
@Repository
public class PharmacistDaoImpl extends DefaultBaseDaoImpl<Pharmacist, Long> implements IPharmacistDao {

    @Override
    public Pharmacist findByCardNo(String cardNo) {
        List<Pharmacist> pharmacistList = super.find("from Pharmacist where cardNo=?", cardNo);
        if(pharmacistList != null && pharmacistList.size() > 0){
            return pharmacistList.get(0);
        }
        return null;
    }
}
