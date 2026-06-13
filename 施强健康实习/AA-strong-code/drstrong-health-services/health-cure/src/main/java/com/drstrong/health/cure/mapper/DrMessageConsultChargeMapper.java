package com.drstrong.health.cure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.cure.entity.DrMessageConsultCharge;

import java.util.List;

/**
 * <p>
 * 医生图文咨询收费设置表 Mapper 接口
 * </p>
 *
 * @author lixing
 * @since 2021-09-08
 */
public interface DrMessageConsultChargeMapper extends BaseMapper<DrMessageConsultCharge> {

    /**
     * 批量插入或更新
     *
     * @param consultCharges
     * @return
     */
    int batchSaveOrUpdate(List<DrMessageConsultCharge> consultCharges);

}
