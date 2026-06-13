package com.drstrong.health.user.service.doctor.impl;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.user.entity.DrRecordRelationEntity;
import com.drstrong.health.user.dao.DrRecordRelationDao;
import com.drstrong.health.user.service.doctor.IDrRecordRelationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 医生备案机构关系 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-10
 */
@Service
public class DrRecordRelationServiceImpl extends ServiceImpl<DrRecordRelationDao, DrRecordRelationEntity> implements IDrRecordRelationService {

    @Override
    public Integer selectAgencyIdByDoctorId(Long doctorId) {
        if (null == doctorId) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }

        return getBaseMapper().selectAgencyIdByDoctorId(doctorId);
    }
}
