package com.naiterui.ehp.bs.doctor.service.search.factory;

import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.naiterui.ehp.bs.doctor.service.search.SimpleSearchStrategy;
import com.naiterui.ehp.bs.doctor.service.search.impl.strategy.SimpleChineseAndWesternMedicineSearch;
import com.naiterui.ehp.bs.doctor.service.search.impl.strategy.SimpleProtocolPrescriptionSearch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class SimpleSearchStrategyFactory {

    @Resource
    private ApplicationContext context;

    public SimpleSearchStrategy getStrategy(Integer medicineType) {
        // 根据药品类型选择相应的策略
        if (AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue().equals(medicineType) ||
                AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue().equals(medicineType)) {
            return context.getBean(SimpleChineseAndWesternMedicineSearch.class);
        } else if (AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue().equals(medicineType)) {
            return context.getBean(SimpleProtocolPrescriptionSearch.class);
        } else {
            throw new IllegalArgumentException("Invalid medicine type: " + medicineType);
        }
    }
}
