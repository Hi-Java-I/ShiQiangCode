package com.naiterui.ehp.bs.doctor.service.cooperation.hospital;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.vo.doctor.CooperationDoctorlVO;
import com.drstrong.health.common.vo.doctor.CooperationHospitalVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2022/12/15 14:58
 */
public interface CooperationHospitalDoctorInfoService extends IService<CooperationHospitalDoctorInfoDO> {

    void saveOrUpdateDoctorInfo(CooperationHospitalDoctorInfoDO cooperationHospitalDoctorInfoDO);

    /**
     * 根据区域id和医院id，获取配置的科室id和医生id
     *
     * @author liuqiuyi
     * @date 2022/12/15 16:03
     */
    ImmutablePair<List<Long>, List<Long>> getDepartmentIdsAndDoctorIds(Long areaId, Long hospitalId,Integer configType);

    /**
     * 获取医生id，根据部门id进行筛选
     *
     * @author liuqiuyi
     * @date 2022/12/16 15:17
     */
    List<Long> getDoctorIdListFilterByDepartmentId(Long areaId, Long hospitalId, Long departmentId);

    List<Long> getSearchDoctorIdList(List<CooperationHospitalDoctorInfoDO> doctorInfoList);

    /**
     * 根据医院id集合，批量获取配置信息
     * @param hospitalIds
     * @return
     */
    List<CooperationHospitalDoctorInfoDO> findByHospitalIds(Set<Long> hospitalIds);

    /**
     *
     * @param hospitalId 医院id
     * @param areaId 区域id
     * @return List<CooperationHospitalDoctorInfoDO>
     */
    List<CooperationHospitalDoctorInfoDO> getCooperateHospitalDoctorInfoList(Long hospitalId, Long areaId);


    /**
     * 根据医院和医生查医生所在科室
     * @param hospitalId
     * @param doctorId
     * @return
     */
    CooperationHospitalVO queryCooperationHospitalDepartment(Long hospitalId, Long doctorId);

    /**
     * 根据医院查科室信息
     * @param hospitalId
     * @return
     */
    List<CooperationHospitalVO> queryCooperationDepartmentList(Long hospitalId);

    /**
     * 根据医院和科室查医生列表
     * @param hospitalId
     * @param departmentId
     * @return
     */
    List<CooperationDoctorlVO> queryCooperationDoctorList(Long hospitalId, Long departmentId);
}
