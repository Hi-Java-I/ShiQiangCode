package com.drstrong.health.user.service.register.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.erp.query.model.Staff;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.domain.erp.ErpStaff;
import com.drstrong.health.user.entity.DaDoctorAssistantEntity;
import com.drstrong.health.user.entity.DhDoctorHelperEntity;
import com.drstrong.health.user.entity.TreasurerEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.service.doctorhelper.IDhDoctorHelperService;
import com.drstrong.health.user.service.erp.IErpService;
import com.drstrong.health.user.service.register.IRegisterInitDataService;
import com.drstrong.health.user.service.treasurer.ITreasurerService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

@Service
public class TreasurerRegisterInitDataServiceImpl implements IRegisterInitDataService {

    @Resource
    private ITreasurerService treasurerService;
    /**
     * @param ucUser
     * @return
     */
    @Resource
    private IErpService erpService;

    @Override
    public Result<Void> initData(UcUserEntity ucUser) {
        TreasurerEntity treasurerEntity = treasurerService.selectByErpId(ucUser.getErpId());
        if (null == treasurerEntity) {
            treasurerEntity = new TreasurerEntity();
        }

        ErpStaff staffBaseInfo = erpService.getStaffBaseInfo(ucUser.getErpId());
        Optional<ErpStaff> optional = Optional.ofNullable(staffBaseInfo);
        treasurerEntity.setUcUserId(ucUser.getId());
        treasurerEntity.setRealName(optional.map(Staff::getTrueName).orElse(CharSequenceUtil.EMPTY));
        treasurerEntity.setErpId(ucUser.getErpId());
        treasurerEntity.setDepartmentId(optional.map(Staff::getDptId).orElse(0L));
        treasurerEntity.setDepartmentName(optional.map(Staff::getDptName).orElse(CharSequenceUtil.EMPTY));
        treasurerEntity.setCompanyId(optional.map(Staff::getCompanyId).orElse(0L));
        treasurerEntity.setCompanyName(optional.map(Staff::getCompanyName).orElse(CharSequenceUtil.EMPTY));
        treasurerEntity.setJobId(optional.map(Staff::getJobId).orElse(0L));
        treasurerEntity.setJobName(optional.map(Staff::getJobName).orElse(CharSequenceUtil.EMPTY));
        treasurerEntity.setAccountStatus(AccountStatusEnum.ENABLE.getValue());
        treasurerEntity.setCreatedBy(GlobalConstant.ADMIN);
        treasurerEntity.setChangedBy(GlobalConstant.ADMIN);
        treasurerService.saveOrUpdate(treasurerEntity);
        return Result.success();
    }
}
