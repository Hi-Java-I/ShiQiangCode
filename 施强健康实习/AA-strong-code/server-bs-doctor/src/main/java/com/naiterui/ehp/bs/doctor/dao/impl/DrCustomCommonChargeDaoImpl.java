package com.naiterui.ehp.bs.doctor.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.domain.DrCustomCommonCharge;
import com.naiterui.ehp.bs.doctor.dao.IDrCustomCommonChargeDao;

/**
 * 医生自定义常用服务持久层
 */
@Repository
public class DrCustomCommonChargeDaoImpl extends DefaultBaseDaoImpl<DrCustomCommonCharge, Long> implements IDrCustomCommonChargeDao {

    @Override
    public void delete(Long id) {
        String sql = "delete from dr_custom_common_charge where id=?";
        super.executeSQL(sql, id);
    }

    @Override
    public Page<DrCustomCommonCharge> getCommonChargePage(Long doctorId, int page, int num, int offset) {
        String hql = "from DrCustomCommonCharge where doctorId= ? order by createdAt desc";
        return super.pagedQueryOffset(hql, page, num, offset, doctorId);
    }

}
