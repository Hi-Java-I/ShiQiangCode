package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.CureConsult;
import com.drstrong.health.datasync.model.ehp.entity.DrMessageConsultChargeEntity;

import java.util.Set;

/**
 * <p>
 * 问诊 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
public interface CureConsultService extends IService<CureConsult> {

    void insetConsultFeeConfig(DrMessageConsultChargeEntity drMessageConsultChargeEntity);

    void updateConsultFeeConfig(DrMessageConsultChargeEntity drMessageConsultChargeEntity);

    void deleteConsultFeeConfig(DrMessageConsultChargeEntity drMessageConsultChargeEntity);

    /**
     * 初始化医生默认的全局诊费,开关关闭
     *
     * @author liuqiuyi
     * @date 2025/11/6 11:00
     */
    void initGloabFeeConfig(Set<Long> doctorIds);
}
