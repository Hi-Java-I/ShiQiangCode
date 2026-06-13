package com.drstrong.health.cure.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.cure.entity.Patient;
import com.drstrong.health.cure.mapper.PatientMapper;
import com.drstrong.health.cure.service.IPatientService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 病人基础信息-培培 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-11
 */
@Service
public class PatientServiceImpl extends ServiceImpl<PatientMapper, Patient> implements IPatientService {

}
