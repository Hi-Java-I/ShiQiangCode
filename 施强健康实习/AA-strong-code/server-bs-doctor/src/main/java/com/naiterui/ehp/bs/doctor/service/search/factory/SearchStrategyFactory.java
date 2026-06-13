package com.naiterui.ehp.bs.doctor.service.search.factory;

import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.naiterui.ehp.bs.doctor.service.search.SearchStrategy;
import com.naiterui.ehp.bs.doctor.service.search.impl.strategy.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class SearchStrategyFactory {

    @Resource
    private ApplicationContext context;

    public SearchStrategy getStrategy(Integer medicineType) {
        // 根据药品类型选择相应的策略
        if (AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue().equals(medicineType) ||
                AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue().equals(medicineType)) {
            return context.getBean(ChineseAndWesternMedicineSearch.class);
        } else if (AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue().equals(medicineType)) {
            return context.getBean(ProtocolPrescriptionSearch.class);
        } else if (AirPharmacyMedicineTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(medicineType)) {
            return context.getBean(RecommendedPrescriptionSearch.class);
        } else if (AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue().equals(medicineType)) {
            return context.getBean(CommonPrescriptionSearch.class);
        } else if (AirPharmacyMedicineTypeEnum.COMBINATION_PRESCRIPTION.getValue().equals(medicineType)) {
            return context.getBean(CombinationPrescriptionSearch.class);
        } else {
            throw new IllegalArgumentException("Invalid medicine type: " + medicineType);
        }
    }
}
