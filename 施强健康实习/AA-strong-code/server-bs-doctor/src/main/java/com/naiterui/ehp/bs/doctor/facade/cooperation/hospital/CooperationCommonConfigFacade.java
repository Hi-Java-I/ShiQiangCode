package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalCockpitsShowConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import java.util.List;
import java.util.Map;

/**
 * @author Administrator
 */
public interface CooperationCommonConfigFacade {

    /**
     * 获取驾驶舱配置列表
     * @param showConfigDOList
     * @return Map<Long, List<CooperationHospitalCockpitsShowConfigDO>>
     */
    Map<Long, List<CooperationHospitalCockpitsShowConfigDO>> getHospitalCockpitsShowConfig(List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList);

    /**
     * 根据医院id获取对应的医院配置列表
     * @param hospitalId 医院id
     * @param cooperationHospitalConfigDOList
     * @return Long 配置id
     */
     Long getConfigId(Long hospitalId ,List<CooperationHospitalConfigDO> cooperationHospitalConfigDOList);

    /**
     * 获取医生列表信息
     * @param doctorInfoDOList 医生id集合
     * @return List<DoctorInfoVO>
     */
     List<DoctorInfoVO> getDoctorInfoVOList(List<CooperationHospitalDoctorInfoDO> doctorInfoDOList);

    /**
      * 获取合作医院配置列表
      * @param hospitalIdList 医生id列表
      * @param searchHospitalName 查询的医生名称
      * @param configTypeEnum 合作模式
      * @return List<HospitalConfigureBO>
      */
    List<HospitalConfigureBO> getHospitalConfigureBOList(List<Long> hospitalIdList, String searchHospitalName,ConfigTypeEnum configTypeEnum);

}
