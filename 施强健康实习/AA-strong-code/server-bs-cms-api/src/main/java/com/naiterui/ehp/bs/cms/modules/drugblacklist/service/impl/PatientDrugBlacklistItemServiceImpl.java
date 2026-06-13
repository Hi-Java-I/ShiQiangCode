package com.naiterui.ehp.bs.cms.modules.drugblacklist.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklistItem;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.mapper.PatientDrugBlacklistItemMapper;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.service.IPatientDrugBlacklistItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zws
 */
@Slf4j
@Service
@DS(DsName.EHP)
public class PatientDrugBlacklistItemServiceImpl extends ServiceImpl<PatientDrugBlacklistItemMapper, PatientDrugBlacklistItem> implements IPatientDrugBlacklistItemService {

    @Override
    public List<PatientDrugBlacklistItem> getPatientDrugBlacklistItemByBlackId(Long id) {
        List<PatientDrugBlacklistItem> patientDrugBlacklistItemExistList = this.list(Wrappers.<PatientDrugBlacklistItem>lambdaQuery()
                .eq(PatientDrugBlacklistItem::getPatientDrugBlacklistId, id)
                .eq(PatientDrugBlacklistItem::getDeleteFlag, YesNoEnum.NO.getValue()));
        log.info("查询已存的黑名单药品:{}", patientDrugBlacklistItemExistList);
        return patientDrugBlacklistItemExistList;
    }
}
