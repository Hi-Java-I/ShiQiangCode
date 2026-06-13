package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/3/17
 */
public interface IDoctorMybatisService extends IService<Doctor> {

    List<Doctor> selectList(Collection<Long> doctorIds);

    Map<Long, Doctor> selectMap(Set<Long> doctorIds);

    /**
     * 批量查询医院 账户状态正常 and 未注销 的医生
     *
     * @param hospitalIds
     * @return
     */
    List<Doctor> selectListByHospitalIds(Collection<Long> hospitalIds);

    /**
     * 分组
     *
     * @param hospitalIds
     * @return
     */
    Map<Long, List<Doctor>> groupDoctorListByHospitalIds(Collection<Long> hospitalIds);
}
