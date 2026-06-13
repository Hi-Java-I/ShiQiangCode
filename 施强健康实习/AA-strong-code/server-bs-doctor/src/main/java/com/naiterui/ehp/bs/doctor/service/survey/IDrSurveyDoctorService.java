package com.naiterui.ehp.bs.doctor.service.survey;

import com.naiterui.ehp.bs.doctor.domain.DrSurveyDoctor;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.vo.doctor.DoctorSurveyVO;

import java.util.List;

/**
 * <p>
 * 问卷关联医生表 服务类
 * </p>
 *
 * @author liping
 * @since 2023-07-21
 */
public interface IDrSurveyDoctorService extends IService<DrSurveyDoctor> {

    Boolean checkDoctorSurveyByDoctorId(Long doctorId);

    List<DoctorSurveyVO> getDoctorSurveyListByDoctorId(Long doctorId,Integer defaultType,Integer defaultValue,Integer onlyFirstCure);

}
