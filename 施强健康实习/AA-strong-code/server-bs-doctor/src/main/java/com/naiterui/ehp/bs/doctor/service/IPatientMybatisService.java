package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.sort.ABCUtil.ABCVO;
import com.naiterui.ehp.bs.doctor.prodocl.MPatientDocument;
import com.naiterui.ehp.bs.doctor.vo.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/3/17
 */
public interface IPatientMybatisService extends IService<Patient> {


    List<Patient> selectList(Collection<Long> patientIds);

    Map<Long, Patient> selectMap(Collection<Long> patientIds);
}
