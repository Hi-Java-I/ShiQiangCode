package com.drstrong.health.datasync.service.uc;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.UcPatientAccountTypeInfoDO;

/**
 * @author liuqiuyi
 * @date 2023/1/18 16:06
 */
public interface UcPatientAccountTypeInfoService extends IService<UcPatientAccountTypeInfoDO> {

    void saveOrUpdate(UcPatientAccountTypeInfoDO saveOrUpdateParam, String lockKey);
}
