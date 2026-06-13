package com.naiterui.ehp.bs.recommend.service.combination;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionDiagnosisEntity;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/12/31 11:05
 * @ClassName: ICombinationPrescriptionDiagnosisService
 * @Description : 组合方关联诊断表Service
 */
public interface ICombinationPrescriptionDiagnosisService extends IService<CombinationPrescriptionDiagnosisEntity> {

    Map<Long, List<CombinationPrescriptionDiagnosisEntity>> selectDetailToMapByCombinationIds(List<Long> combinationIds);

    Map<Long, List<CombinationPrescriptionDiagnosisEntity>> selectDiagnosisToMapByCombinationIdsV2(List<Long> combinationIds);

    Map<Long, List<CombinationPrescriptionDiagnosisEntity>> selectDetailToMap();

    Map<Long, List<CombinationPrescriptionDiagnosisEntity>> selectDetailToMapByCombinationSnList(List<String> combinationSnList);

    List<Long> selectCombinationIdByDiagnosisVO(List<DiagnosisVO> diagnosisVOList);

    List<Long> selectNewCombinationIdByDiagnosisVOAndAgencyId(Integer agencyId, List<DiagnosisVO> diagnosisVOList);

}
