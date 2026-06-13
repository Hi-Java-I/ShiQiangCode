package com.naiterui.ehp.bs.doctor.dto.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import lombok.Builder;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/1
 * Time: 14:33
 * @author Administrator
 */
@Data
@Builder
public class HospitalConfigBaseDTO implements Serializable {

    /**
     * 医生列表
     */
    private List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorInfoVOList;

    /**
     * 查询科室配置列表
     */
    private List<CooperationHospitalConfigureDO> departmentConfigureDoList;

    /**
     * 配置列表
     */
    private List<CooperationHospitalConfigDO> configDOList;

    /**
     * 科室配置列表
     */
    private List<DepartmentConfigureBO> departmentConfigureBOList;
}
