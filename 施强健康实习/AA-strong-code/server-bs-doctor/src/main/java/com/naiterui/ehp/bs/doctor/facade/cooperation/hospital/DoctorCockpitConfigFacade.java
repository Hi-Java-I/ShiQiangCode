package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorCockpitConfigInfoVO;
import java.util.List;

/**
 * @author Administrator
 */
public interface DoctorCockpitConfigFacade {

    /**
     * 根据医生名称获取医生列表
     * @param ucUserId 用户ID
     * @param doctorName 医生名称
     * @return List<DoctorConfigInfoVO>
     */
    List<DoctorCockpitConfigInfoVO> getDoctorInfoVOList(Long ucUserId, String doctorName);
}
