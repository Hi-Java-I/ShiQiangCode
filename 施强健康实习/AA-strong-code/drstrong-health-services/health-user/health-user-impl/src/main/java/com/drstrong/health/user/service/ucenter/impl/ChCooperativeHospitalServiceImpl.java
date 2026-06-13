package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.user.entity.ChCooperativeHospitalEntity;
import com.drstrong.health.user.dao.ChCooperativeHospitalDao;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.service.ucenter.IChCooperativeHospitalService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 合作医院账户信息表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-04-11
 */
@Service
@Slf4j
public class ChCooperativeHospitalServiceImpl extends ServiceImpl<ChCooperativeHospitalDao, ChCooperativeHospitalEntity> implements IChCooperativeHospitalService {

    @Override
    public UcUserEntity fillUcUserInfo(UcUserEntity ucUserEntity) {
        Ensure.that(ucUserEntity).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucUserEntity.getId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        ChCooperativeHospitalEntity chCooperativeHospitalEntity = selectByUcUserId(ucUserEntity.getId());
        if (CharSequenceUtil.isNotEmpty(chCooperativeHospitalEntity.getRealName())) {
            ucUserEntity.setRealName(chCooperativeHospitalEntity.getRealName());
        }
        ucUserEntity.setUsername(chCooperativeHospitalEntity.getUsername());
        return ucUserEntity;
    }

    @Override
    public ChCooperativeHospitalEntity selectByUcUserId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectByUcUserId(ucUserId);
    }

    @Override
    public ChCooperativeHospitalEntity selectByUserName(String username) {
        Ensure.that(username).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectByUserName(username);
    }
}
