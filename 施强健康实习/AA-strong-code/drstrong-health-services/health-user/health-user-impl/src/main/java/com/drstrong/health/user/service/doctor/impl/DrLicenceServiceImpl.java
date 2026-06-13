package com.drstrong.health.user.service.doctor.impl;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.user.entity.DrLicenceEntity;
import com.drstrong.health.user.dao.DrLicenceDao;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IDrLicenceService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <p>
 * 医生证件记录 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-05-19
 */
@Service
public class DrLicenceServiceImpl extends ServiceImpl<DrLicenceDao, DrLicenceEntity> implements IDrLicenceService {
    @Resource
    private IDoctorService doctorService;

    @Override
    public DrLicenceEntity selectByDoctorIdAndType(Long doctorId, Integer type) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(type).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectByDoctorIdAndType(doctorId, type);
    }

    @Override
    public DrLicenceEntity selectByUcDoctorIdAndType(Long ucDoctorId, Integer type) {
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(type).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Long doctorId = doctorService.getDoctorIdByUcDoctorId(ucDoctorId);
        return selectByDoctorIdAndType(doctorId, type);
    }
}
