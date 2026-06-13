package com.naiterui.ehp.bs.recommend.mapper.prescription;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionDraftEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author huangpeng
 * @description PrescriptionDraftMapper
 * @since 2024/10/9
 */
@Mapper
public interface PrescriptionDraftMapper extends BaseMapper<PrescriptionDraftEntity> {

    List<PrescriptionVO> queryList(@Param("request") QueryPrescriptionRequest request);

    void associationById(@Param("prescriptionId") Long prescriptionId, @Param("associationId") String associationId);

}
