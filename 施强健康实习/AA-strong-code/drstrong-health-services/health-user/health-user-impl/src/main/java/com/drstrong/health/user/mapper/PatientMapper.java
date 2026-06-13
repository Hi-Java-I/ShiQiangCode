package com.drstrong.health.user.mapper;

import com.drstrong.health.user.entity.PatientEntity;
import com.drstrong.health.user.vo.patient.PatientVO;
import org.mapstruct.Mapper;

/**
 * @author Mars
 * @description 患者VO映射类
 * @createDate 2021/9/1 15:45
 */
@Mapper
public interface PatientMapper extends BeanMapper<PatientEntity, PatientVO> {

}
