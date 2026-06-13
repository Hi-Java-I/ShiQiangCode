package com.drstrong.health.user.service.doctor;

import com.drstrong.health.user.entity.DrRecordRelationEntity;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 医生备案机构关系 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-10
 */
public interface IDrRecordRelationService extends IService<DrRecordRelationEntity> {
    Integer selectAgencyIdByDoctorId(Long doctorId);
}
