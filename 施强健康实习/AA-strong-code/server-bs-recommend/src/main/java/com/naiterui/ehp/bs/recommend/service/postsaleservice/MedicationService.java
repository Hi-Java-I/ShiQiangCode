package com.naiterui.ehp.bs.recommend.service.postsaleservice;

import com.naiterui.ehp.bs.recommend.vo.postsale.MedicationDetailVO;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;

import java.util.List;

public interface MedicationService {
    List<MedicineDetail> getMedicineDetails(Long recommendId);

    void initMedication(String startDate, String endDate);

    Boolean checkEffectiveMedicationScheduleStatusByOfflineCaseId(String offlineCaseId);

}
