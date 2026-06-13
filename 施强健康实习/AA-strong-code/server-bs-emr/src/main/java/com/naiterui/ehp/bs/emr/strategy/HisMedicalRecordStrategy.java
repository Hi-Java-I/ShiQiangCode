package com.naiterui.ehp.bs.emr.strategy;

import com.naiterui.ehp.bs.emr.dto.request.HisMedicalRecordDetailRequest;
import com.naiterui.ehp.bs.emr.vo.offlinecase.MedicalRecordDetailVO;
import com.naiterui.ehp.bs.emr.vo.offlinecase.OfflineMedicalRecordVO;

public interface HisMedicalRecordStrategy {
    MedicalRecordDetailVO getDetail(HisMedicalRecordDetailRequest request);
}
