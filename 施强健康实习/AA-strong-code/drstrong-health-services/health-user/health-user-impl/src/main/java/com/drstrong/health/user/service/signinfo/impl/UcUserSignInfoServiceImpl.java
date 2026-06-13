package com.drstrong.health.user.service.signinfo.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.user.cache.UcUserSignCacheManager;
import com.drstrong.health.user.dao.UcUserSignInInfoDao;
import com.drstrong.health.user.dto.request.UcUserSignInfoRequest;
import com.drstrong.health.user.dto.response.UcUserSignInfoResponse;
import com.drstrong.health.user.entity.DoctorEntity;
import com.drstrong.health.user.entity.UcUserSignInInfoEntity;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.signinfo.IUcUserSignInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/10/21 19:21
 */
@Service
@Slf4j
public class UcUserSignInfoServiceImpl  extends ServiceImpl<UcUserSignInInfoDao, UcUserSignInInfoEntity> implements IUcUserSignInfoService {

    @Resource
    private IDoctorService doctorService;
    @Resource
    private UcUserSignCacheManager userSignCacheManager;

    @Override
    public UcUserSignInfoResponse saveSignInfo(UcUserSignInfoRequest entity) {

        Boolean absent = userSignCacheManager.setIfAbsent(entity.getSignPhone());
        if (absent == null || !absent) {
            log.info("{}该手机号短时间内已签过到", entity.getSignPhone());
            return null;
        }
        if (null == entity) {
            return null;
        }

        if (null == entity.getUcRoleType()) {
            entity.setUcRoleType(AccountTypeEnum.DOCTOR.getValue());
        }

        if (CharSequenceUtil.isNotEmpty(entity.getSignPhone()) && AccountTypeEnum.isDoctor(entity.getUcRoleType())) {
            DoctorEntity doctorByPhone = doctorService.getDoctorByPhone(entity.getSignPhone());
            if (null == doctorByPhone) {
                return null;
            }

            entity.setSignPhone(doctorByPhone.getPhone());
            entity.setUcUserId(doctorByPhone.getUcUserId());
        }


        entity.setSignTime(DateUtil.date());
        entity.setChangedAt(DateUtil.date());
        entity.setCreatedAt(DateUtil.date());
        entity.setCreatedBy(GlobalConstant.ADMIN_STR);
        entity.setChangedBy(GlobalConstant.ADMIN_STR);
        super.save(BeanUtil.toBean(entity, UcUserSignInInfoEntity.class));

        return BeanUtil.toBean(entity, UcUserSignInfoResponse.class);
    }
}
