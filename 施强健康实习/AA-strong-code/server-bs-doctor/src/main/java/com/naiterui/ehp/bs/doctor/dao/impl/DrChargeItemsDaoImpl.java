package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.charge.DrServiceItems;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IDrServiceItemsDao;

/**
 * 医生开启的收费项目持久层接口
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DrChargeItemsDaoImpl extends CompatibleBaseDaoImpl<DrServiceItems, Long> implements IDrServiceItemsDao {

    @Override
    public void saveOrUpdate(DrServiceItems drChargeItems) {
        super.saveOrUpdate(drChargeItems);
    }

    @Override
    public DrServiceItems getDoctorChargeItems(Long doctorId) {
        String hql = "from DrServiceItems where doctorId = ?";
        List<DrServiceItems> serviceItems = this.find(hql, doctorId);
        return serviceItems.size() > 0 ? serviceItems.get(0) : null;
    }


    @Override
    public Page<Long> getOpenVideoDoctors(int page, int num) {
        // 待优化TODO：
        String hql = "select doctorId from DrServiceItems where services >= 4";
        return super.pagedQueryForAny(hql, page, num);
    }
}
