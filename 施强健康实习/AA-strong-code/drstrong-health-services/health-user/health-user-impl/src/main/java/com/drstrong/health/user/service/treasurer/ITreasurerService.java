package com.drstrong.health.user.service.treasurer;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.HelperBindDoctorDTO;
import com.drstrong.health.user.dto.HelperBindInfoDTO;
import com.drstrong.health.user.entity.DaDoctorAssistantEntity;
import com.drstrong.health.user.entity.DhDoctorHelperEntity;
import com.drstrong.health.user.entity.TreasurerEntity;
import com.drstrong.health.user.entity.UcUserBindRecordEntity;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.treaturer.TreasurerVO;

import java.util.List;

/**
 * <p>
 * 财务人员账号信息表 服务类
 * </p>
 *
 * @author zzw
 * @since 2023-07-26
 */
public interface ITreasurerService extends IService<TreasurerEntity> {


    Result<Void> add(String erpId, Integer accountStatus);

    Integer updateAccountStatus(Long ucUserId, Integer accountStatus);

    TreasurerEntity selectByErpId(String erpId);

    TreasurerVO selectTreasurerUserInfo(Long userId);
}
