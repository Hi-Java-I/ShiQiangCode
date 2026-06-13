package com.drstrong.health.datasync.dao.mybatis.hainancopy;

import com.drstrong.health.datasync.model.hainancopy.entity.HaiNanCopyRecommPrescription;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.datasync.config.DsName;
/**
 * <p>
 * 推荐药方原始信息 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@DS(DsName.HAI_NAN_EHP_COPY)
public interface HaiNanCopyRecommPrescriptionMapper extends BaseMapper<HaiNanCopyRecommPrescription> {

}
