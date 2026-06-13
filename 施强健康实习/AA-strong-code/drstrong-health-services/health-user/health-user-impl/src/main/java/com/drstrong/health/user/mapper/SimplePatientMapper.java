package com.drstrong.health.user.mapper;

import com.drstrong.health.user.entity.PatientEntity;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * @author Mars
 * @description 简单患者用户VO映射类
 * @createDate 2021/9/1 15:45
 */
@Mapper
public interface SimplePatientMapper extends BeanMapper<PatientEntity, SimplePatientVO> {

    @Override
    @Mapping(target = "patientId", source = "id")
    @Mapping(target = "patientName", source = "name")
    @Mapping(target = "patientNickName", source = "nickName")
    SimplePatientVO map(PatientEntity entity);

    @Override
    @Mapping(target = "id", source = "patientId")
    @Mapping(target = "name", source = "patientName")
    @Mapping(target = "nickName", source = "patientNickName")
    PatientEntity revMap(SimplePatientVO vo);

}
