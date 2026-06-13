package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalCockpitConfigInfoVO;
import java.util.List;

/**
 * @author Administrator
 */
public interface HospitalCockpitConfigFacade {

    /**
     * 医院驾驶舱配置
     * @param ucUserId 当前登录用户id
     * @param searchHospitalName 查询的医院名称
     * @return List<HospitalCockpitConfigInfoVO> 返回驾驶舱配置对象
     */
    List<HospitalCockpitConfigInfoVO> getHospitalConfigVOList(Long ucUserId, String searchHospitalName);
}
