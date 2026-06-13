package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.charge.DrServiceItems;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrServiceItemDao;

@Repository
public class DrServiceItemDaoImpl extends DefaultBaseDaoImpl<DrServiceItems,Long> implements IDrServiceItemDao {

    @Override
    public DrServiceItems getDoctorChargeItems(Long doctorId) {
        String hql = "from DrServiceItems where doctorId = ?";
        List<DrServiceItems> serviceItems = find(hql, new Object[] { doctorId });
        return serviceItems.size() > 0 ? serviceItems.get(0) : null;
    }

    @Override
    public Map<Long, DrServiceItems> getDoctorChargeItemsMap(List<Long> doctorIdList) {
        if (doctorIdList == null) {
            return null;
        }
        String idStr = doctorIdList.toString();
        if (idStr != null && idStr.length() >= 3) {
            String hql = "from DrServiceItems where doctorId in (" + idStr.substring(1, idStr.length() - 1) + ")";
            Map<Long, DrServiceItems> doctorChargeItemsMap = new HashMap<>();

            List<DrServiceItems> serviceItemsList = find(hql, new Object[] {});

            if (serviceItemsList != null && serviceItemsList.size() > 0) {
                for (DrServiceItems dsi : serviceItemsList) {
                    doctorChargeItemsMap.put(dsi.getDoctorId(), dsi);
                }
            }

            return doctorChargeItemsMap;
        } else {
            return null;
        }
    }

}
