package com.drstrong.health.datasync.dao.mybatis.hainanehp;

import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanRecommPrescription;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.datasync.config.DsName;
/**
 * <p>
 * 推荐药方原始信息 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
@DS(DsName.HAI_NAN_EHP)
public interface HaiNanRecommPrescriptionMapper extends BaseMapper<HaiNanRecommPrescription> {

}
