package com.drstrong.health.cure.mapper.cure;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.cure.entity.cure.ConsultFeeConfigEntity;
import com.drstrong.health.cure.request.cure.SaveOrUpdatePatientConsultFeeRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/10/29 14:02
 */
@Mapper
public interface ConsultFeeConfigMapper extends BaseMapper<ConsultFeeConfigEntity> {

    void batchInsertConsultFeeConfig(@Param("list") List<ConsultFeeConfigEntity> consultFeeConfigEntity);

    void batchUpdateConsultFeeConfigByIds(@Param("request") SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest);
}
