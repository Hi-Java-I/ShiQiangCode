package com.naiterui.ehp.bs.cms.modules.recommend.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;

import java.util.List;

public interface IChineseMedicineConflictService {

    void chineseMedicineConflict(List<MedicineDetail> medicineDetails) throws BusinessException;

}
