package com.naiterui.ehp.bs.cms.modules.dataCenter.service;

import com.naiterui.ehp.bs.cms.modules.dataCenter.po.RepreDoctorPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.CityTileVO;

import java.util.List;
import java.util.Map;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
public interface CommonService {
    /**
     * 根据大区获取对应代表和代表绑定的医生
     * @param deptId
     */
    @Deprecated
    List<RepreDoctorPO> getBussinessDoctorReleation(Long deptId);

    /**
     * 根据大区获取对应代表和代表绑定的医生
     * @param deptId
     */
    List<RepreDoctorPO> getBussinessDoctorReleationNew(Long deptId);
    
    /**
     * 根据省或者市获取所有区（返回结果包括查询的省或者区）
     * @param cityList
     * @return
     */
    List<Long> handleQueryCity(List<Long> cityList);

    /**
     * 根据区获取省和市
     * @param cityList
     * @return
     */
    Map<Long, CityTileVO> handleCityProvince(List<Long> cityList);
}