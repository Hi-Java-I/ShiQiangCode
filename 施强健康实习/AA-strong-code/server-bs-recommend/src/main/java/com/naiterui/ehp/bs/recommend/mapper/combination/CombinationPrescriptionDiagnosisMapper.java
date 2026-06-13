package com.naiterui.ehp.bs.recommend.mapper.combination;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionDiagnosisEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/31 11:03
 * @ClassName: CombinationPrescriptionDiagnosisMapper
 * @Description : 组合方关联诊断表Mapper
 */
@Mapper
public interface CombinationPrescriptionDiagnosisMapper extends BaseMapper<CombinationPrescriptionDiagnosisEntity> {

    List<Long> selectNewCombinationIdByDiagnosisVOAndAgencyId(@Param("agencyId") Integer agencyId, @Param("diagnosisVOList") List<DiagnosisVO> diagnosisVOList);
}
