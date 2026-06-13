package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrVisitTemplet;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IDrVisitTempletDao;

@Repository
public class DrVisitTempletDaoImpl extends DefaultBaseDaoImpl<DrVisitTemplet, Long> implements IDrVisitTempletDao {

    @Override
    public DrVisitTemplet getTempletById(Long templetId) {
        return super.get(templetId);
    }

    @Override
    public Page<DrVisitTemplet> getPagedTempletList(Long doctorId, int pageNo, int pageSize) {
        /*String hql = " from DrVisitTemplet where doctorId = ? and status=? order by templetType asc, isDefault desc, createdAt desc ";
        Long count = super.getCount(hql, new Object[] { doctorId, DrVisitTemplet.TEMPLET_STATUS_NORMAL });
        if (count <= 0) {*/
        String hql = " from DrVisitTemplet where templetType=? and status=? ";
        return super.pagedQuery(hql, pageNo, pageSize, DrVisitTemplet.TEMPLET_TYPE_SYS, DrVisitTemplet.TEMPLET_STATUS_NORMAL);
        /*}
        return super.pagedQuery(hql, pageNo, pageSize, new Object[] { doctorId, DrVisitTemplet.TEMPLET_STATUS_NORMAL });*/
    }


    @Override
    public DrVisitTemplet getSysDefaultTemplet() {
        String hql = " from DrVisitTemplet where templetType=? and status=? ";
        List<DrVisitTemplet> list = super.find(hql, DrVisitTemplet.TEMPLET_TYPE_SYS, DrVisitTemplet.TEMPLET_STATUS_NORMAL);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

}
