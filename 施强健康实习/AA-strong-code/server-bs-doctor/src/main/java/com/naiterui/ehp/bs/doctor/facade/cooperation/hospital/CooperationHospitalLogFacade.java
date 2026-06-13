package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalLogDO;
import com.naiterui.ehp.bs.doctor.dto.cooperation.hospital.CooperationHospitalLogDTO;

/**
 * @author zws
 * 合作医院文件
 */
public interface CooperationHospitalLogFacade {

    CooperationHospitalLogDO recordLog(CooperationHospitalLogDTO cooperationHospitalLogDTO);
}
