package com.naiterui.ehp.bs.doctor.service.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.reponse.CmsHospitalResponse;
import com.naiterui.ehp.bs.doctor.reponse.TencentMapAddressInfo;
import com.naiterui.ehp.bs.doctor.request.ModifyUnitRequest;
import com.naiterui.ehp.bs.doctor.request.TencentMapRequest;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/7 15:36
 */
public interface PhysicalHospitalService {
    /**
     * 获取腾讯地图
     *
     * @param request
     * @return
     */
    List<TencentMapAddressInfo> getTencentMap(TencentMapRequest request);

    void saveOrUpdateHospital(ModifyUnitRequest request);

    CmsHospitalResponse getHospitalById(Integer unitId);
}
