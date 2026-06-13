package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.entity.PatientPersonalDoctor;

/**
 * <p>
 * 私人医生记录。患者扫医生二维码后申请该医生为自己的私人医生时，记录该数据。患者端获取私人医生列表、医生端获取患者列表、后 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
public interface IPatientPersonalDoctorService extends IService<PatientPersonalDoctor> {

}
