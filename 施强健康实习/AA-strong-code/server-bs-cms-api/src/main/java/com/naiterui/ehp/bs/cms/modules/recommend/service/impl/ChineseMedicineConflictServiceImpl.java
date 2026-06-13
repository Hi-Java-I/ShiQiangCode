package com.naiterui.ehp.bs.cms.modules.recommend.service.impl;

import com.naiterui.ehp.bp.bo.b2c.ChineseMedicineConflictBO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IB2cMedicineRecomFeignClient;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IChineseMedicineConflictService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChineseMedicineConflictServiceImpl implements IChineseMedicineConflictService {

    @Autowired
    private IB2cMedicineRecomFeignClient b2cMedicineRecomFeignClient;

    @Override
    public void chineseMedicineConflict(List<MedicineDetail> medicineDetails) throws BusinessException {
        List<ChineseMedicineConflictBO> chineseMedicineConflictBOS = b2cMedicineRecomFeignClient.doctorConflictList();
        Map<Long, Set<Long>> conflictMap = chineseMedicineConflictBOS.stream().collect(Collectors.toMap(ChineseMedicineConflictBO::getId, ChineseMedicineConflictBO::getConflictIdList));
        StringBuilder sb = new StringBuilder();
        for (MedicineDetail medicineDetail : medicineDetails) {
            if (conflictMap.containsKey(medicineDetail.getId())) {
                Set<Long> conflictIds = conflictMap.get(medicineDetail.getId());
                for (MedicineDetail medicineDetailConflict : medicineDetails) {
                    if (conflictIds.contains(medicineDetailConflict.getId())) {
                        sb.append(medicineDetail.getName() + "与" + medicineDetailConflict.getName() + "，");
                    }
                }
            }
        }
        if (sb.length() > 0) {
            String s = sb.substring(0, sb.length() - 1);
            throw new BusinessException(s + "相冲，请修改处方");
        }
    }
}
