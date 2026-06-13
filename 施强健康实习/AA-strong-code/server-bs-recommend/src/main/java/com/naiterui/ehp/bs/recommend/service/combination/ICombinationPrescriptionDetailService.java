package com.naiterui.ehp.bs.recommend.service.combination;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionDetailEntity;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/12/31 11:04
 * @ClassName: ICombinationPrescriptionDetailService
 * @Description : 组合方明细表Service
 */
public interface ICombinationPrescriptionDetailService extends IService<CombinationPrescriptionDetailEntity> {

    Map<Long, List<CombinationPrescriptionDetailEntity>> selectDetailToMapByCombinationIds(List<Long> combinationIds);

    Map<Long, List<CombinationPrescriptionDetailEntity>> selectDetailToMap();

    Map<Long, List<CombinationPrescriptionDetailEntity>> selectDetailToMapByCombinationSnList(List<String> combinationSnList);

    Map<Integer, List<CombinationPrescriptionDetailEntity>> selectDetailToMapByMedicationType(List<String> otherMedicationCodeList);

    Map<Long, List<CombinationPrescriptionDetailEntity>> selectDetailToMapByCombinationIdsV2(List<Long> combinationIds);
}
