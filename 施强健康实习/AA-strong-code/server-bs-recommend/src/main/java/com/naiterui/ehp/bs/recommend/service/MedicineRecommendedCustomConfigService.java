package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bs.recommend.bean.MedicineRecommendedSortConfig;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

/**
 * @author huangpeng
 * @description MedicineRecommendedSortConfigService
 * @since 2024/8/13
 */

public interface MedicineRecommendedCustomConfigService {

    Pair<List<Integer>, MedicineRecommendedSortConfig> getSortConfig(Long ucDoctorId, Integer configType);
}
