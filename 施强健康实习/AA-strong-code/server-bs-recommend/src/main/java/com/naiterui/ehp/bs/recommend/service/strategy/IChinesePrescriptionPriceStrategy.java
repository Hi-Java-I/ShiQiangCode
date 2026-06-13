package com.naiterui.ehp.bs.recommend.service.strategy;

import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.dto.ChinesePrescriptionDetailDTO;

/**
 * 获取中药处方价格
 */
public interface IChinesePrescriptionPriceStrategy {

    /**
     * 获取中药处方价格
     * @param medicationRecom
     * @return
     */
    ChinesePrescriptionDetailDTO buildChinesePrescriptionPrice(MedicationRecom medicationRecom);

}
