package com.naiterui.ehp.bs.patient.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.domain.charge.DrServiceItems;
import com.naiterui.ehp.bs.patient.dao.IDrServiceItemDao;
import com.naiterui.ehp.bs.patient.service.IDrServiceItemService;

@Service
public class DrServiceItemServiceImpl implements IDrServiceItemService {

    @Autowired
    private IDrServiceItemDao drServiceItemDao;

    @Override
    public DrServiceItems getDoctorChargeItems(Long doctorId) {
        return this.drServiceItemDao.getDoctorChargeItems(doctorId);
    }

    @Override
    public Map<Long, DrServiceItems> getDoctorChargeItemsMap(List<Long> doctorIdList) {
        return this.drServiceItemDao.getDoctorChargeItemsMap(doctorIdList);
    }

}
