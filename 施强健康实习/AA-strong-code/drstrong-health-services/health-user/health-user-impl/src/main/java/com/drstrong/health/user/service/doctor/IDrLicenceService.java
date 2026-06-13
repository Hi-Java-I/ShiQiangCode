package com.drstrong.health.user.service.doctor;

import com.drstrong.health.user.entity.DrLicenceEntity;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 * <p>
 * 医生证件记录 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-05-19
 */
public interface IDrLicenceService extends IService<DrLicenceEntity> {
    DrLicenceEntity selectByDoctorIdAndType(Long doctorId, Integer type);

    DrLicenceEntity selectByUcDoctorIdAndType(Long ucDoctorId, Integer type);
}
