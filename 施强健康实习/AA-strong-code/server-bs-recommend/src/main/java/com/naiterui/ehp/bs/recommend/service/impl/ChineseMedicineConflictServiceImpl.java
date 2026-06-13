package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.ChineseMedicineConflictTypeEnum;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.b2c.ChineseMedicineConflictBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.service.IChineseMedicineConflictService;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseMedicineSaveCheckResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChineseMedicineConflictServiceImpl implements IChineseMedicineConflictService {

    @Autowired
    private IB2cFeignClient b2cFeignClient;

    @Override
    public void chineseMedicineConflict(List<MedicineDetail> medicineDetails, String tip) throws BusinessException {
        StringBuilder sb = checkHasConflict(medicineDetails);
        if (sb.length() > 0) {
            String s = sb.substring(0, sb.length() - 1);
            throw new BusinessException(ExceptionCodes.CHINESE_MEDICINE_CONFLICT, s + tip);
        }
    }

    /**
     * 校验是否存在相反药材
     *
     * @param medicineDetails
     * @author liuqiuyi
     * @date 2022/12/9 14:27
     */
    @Override
    public Boolean chineseMedicineConflict(List<MedicineDetail> medicineDetails) {
        StringBuilder sb = checkHasConflict(medicineDetails);
        return sb.length() > 0;
    }

    @Override
    public Set<ChineseMedicineSaveCheckResultVO.ChineseMedicineConflict> chineseMedicineConflictDetail(List<ChineseMedicineSaveVO> chineseMedicineSaveVOList) {
        Set<ChineseMedicineSaveCheckResultVO.ChineseMedicineConflict> chineseMedicineConflicts = Sets.newHashSet();
        List<ChineseMedicineConflictBO> chineseMedicineConflictBOS = Optional.ofNullable(b2cFeignClient.doctorConflictList()).orElse(Collections.emptyList());
        Map<Long, ChineseMedicineConflictBO> conflictMap = chineseMedicineConflictBOS.stream().collect(Collectors.toMap(ChineseMedicineConflictBO::getId, Function.identity(), (k1, k2) -> k1));
        List<Long> medicineIds = chineseMedicineSaveVOList.stream().map(ChineseMedicineSaveVO::getMedicineId).collect(Collectors.toList());
        chineseMedicineSaveVOList.forEach(item -> {
            if (!conflictMap.containsKey(item.getMedicineId())) {
                return;
            }
            ChineseMedicineConflictBO chineseMedicineConflictBO = conflictMap.get(item.getMedicineId());
            Set<Long> conflictIdList = chineseMedicineConflictBO.getConflictIdList();
            Integer medicineConflictType = chineseMedicineConflictBO.getMedicineConflictType();
            List<Long> haveConflictMedicine = conflictIdList.stream().filter(medicineIds::contains).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(haveConflictMedicine)) {
                ChineseMedicineSaveCheckResultVO.ChineseMedicineConflict chineseMedicineConflict =
                        new ChineseMedicineSaveCheckResultVO.ChineseMedicineConflict(item.getMedicineId(), haveConflictMedicine, medicineConflictType);
                chineseMedicineConflicts.add(chineseMedicineConflict);
            }
        });
        return chineseMedicineConflicts;
    }


    private StringBuilder checkHasConflict(List<MedicineDetail> medicineDetails) {
        List<ChineseMedicineConflictBO> chineseMedicineConflictBOS = Optional.ofNullable(b2cFeignClient.doctorConflictList()).orElse(Collections.emptyList());
        Map<Long, ChineseMedicineConflictBO> conflictMap = chineseMedicineConflictBOS.stream().collect(Collectors.toMap(ChineseMedicineConflictBO::getId, Function.identity(), (k1, k2) -> k1));
        StringBuilder sb = new StringBuilder();
        if (CollUtil.isEmpty(medicineDetails)) {
            return sb;
        }
        for (MedicineDetail medicineDetail : medicineDetails) {
            if (conflictMap.containsKey(medicineDetail.getId())) {
                ChineseMedicineConflictBO chineseMedicineConflictBO = conflictMap.get(medicineDetail.getId());
                Set<Long> conflictIds = chineseMedicineConflictBO.getConflictIdList();
                for (MedicineDetail medicineDetailConflict : medicineDetails) {
                    if (conflictIds.contains(medicineDetailConflict.getId())) {
                        String type = ChineseMedicineConflictTypeEnum.INCOMPATIBILITY.getType().equals(chineseMedicineConflictBO.getMedicineConflictType()) ? ChineseMedicineConflictTypeEnum.INCOMPATIBILITY.getDescription() : ChineseMedicineConflictTypeEnum.OPPOSITE.getDescription();
                        sb.append(medicineDetail.getName() + "与" + medicineDetailConflict.getName() + type + "，");
                    }
                }
            }
        }
        return sb;
    }
}
