package com.drstrong.health.user.service.register.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.erp.query.model.Staff;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.domain.erp.ErpStaff;
import com.drstrong.health.user.entity.DaDoctorAssistantEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantService;
import com.drstrong.health.user.service.erp.IErpService;
import com.drstrong.health.user.service.register.IRegisterInitDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

@Service
@Slf4j
public class DoctorAssistantRegisterInitDataServiceImpl implements IRegisterInitDataService {
    @Resource
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Resource
    private IErpService erpService;
    @Override
    public Result<Void> initData(UcUserEntity ucUser) {
        DaDoctorAssistantEntity daDoctorAssistant = daDoctorAssistantService.selectByErpId(ucUser.getErpId());
        if (null == daDoctorAssistant) {
            daDoctorAssistant = new DaDoctorAssistantEntity();
        }

        ErpStaff staffBaseInfo = erpService.getStaffBaseInfo(ucUser.getErpId());
        Optional<ErpStaff> optional = Optional.ofNullable(staffBaseInfo);
        daDoctorAssistant.setUcUserId(ucUser.getId());
        daDoctorAssistant.setRealName(optional.map(Staff::getTrueName).orElse(CharSequenceUtil.EMPTY));
        daDoctorAssistant.setErpId(ucUser.getErpId());
        daDoctorAssistant.setDepartmentId(optional.map(Staff::getDptId).orElse(0L));
        daDoctorAssistant.setDepartmentName(optional.map(Staff::getDptName).orElse(CharSequenceUtil.EMPTY));
        daDoctorAssistant.setCompanyId(optional.map(Staff::getCompanyId).orElse(0L));
        daDoctorAssistant.setCompanyName(optional.map(Staff::getCompanyName).orElse(CharSequenceUtil.EMPTY));
        daDoctorAssistant.setJobId(optional.map(Staff::getJobId).orElse(0L));
        daDoctorAssistant.setJobName(optional.map(Staff::getJobName).orElse(CharSequenceUtil.EMPTY));
        daDoctorAssistant.setAccountStatus(AccountStatusEnum.ENABLE.getValue());
        daDoctorAssistant.setShiftStatus(YesNoEnum.YES.getValue());
        daDoctorAssistant.setCreatedBy(GlobalConstant.ADMIN);
        daDoctorAssistant.setChangedBy(GlobalConstant.ADMIN);
        daDoctorAssistantService.saveOrUpdate(daDoctorAssistant);
        return Result.success();
    }
}
