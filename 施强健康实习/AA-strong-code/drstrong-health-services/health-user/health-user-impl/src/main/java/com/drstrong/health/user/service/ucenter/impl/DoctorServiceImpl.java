package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.RandomUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.user.client.StrongAccountClient;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.enums.LicenceTypeEnum;
import com.drstrong.health.user.feign.IDoctorFeignClient;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IDrLicenceService;
import com.drstrong.health.user.service.doctor.IDrLoginService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.ucenter.IUcCancelLogService;
import com.drstrong.health.user.service.ucenter.IUcCenterService;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/12/15 16:48
 */
@Slf4j
@Service
public class DoctorServiceImpl implements IUcCenterService {
    @Resource
    private IDoctorService doctorService;

    @Resource
    private IDrLoginService drLoginService;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private IUcUserService ucUserService;

    @Resource
    private IPatientService patientService;

    @Resource
    private LoginFacade loginFacade;

    @Resource
    private IDrLicenceService drLicenceService;

    @Resource
    private IUcCancelLogService ucCancelLogService;
    /**
     * 由于医生账号注销存在需要恢复的需求，因此考虑技术方案最快捷的为换绑一个不存在的手机号
     * @param ucUserId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long ucUserId) {
        changeInfo(ucUserId, YesNoEnum.YES.getValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recovery(Long ucUserId) {
        changeInfo(ucUserId, YesNoEnum.NO.getValue());
    }

    public String cancelMobile(Long ucUserId, String mobile) {
        UcCancelLogEntity ucCancelLogEntity = new UcCancelLogEntity();
        ucCancelLogEntity.setCreatedBy(0L);
        ucCancelLogEntity.setChangedBy(0L);

        ucCancelLogEntity.setBeforeInfo(mobile);
        String changeMobile = String.format("2%s%s", RandomUtil.randomInt(3, 9), RandomUtil.randomNumbers(9));
        ucCancelLogEntity.setAfterInfo(changeMobile);
        ucCancelLogEntity.setUcUserId(ucUserId);
        ucCancelLogService.save(ucCancelLogEntity);
        return changeMobile;
    }

    public String recoverMobile(Long ucUserId) {
        UcCancelLogEntity ucCancelLogEntity = ucCancelLogService.selectByUcUserId(ucUserId);
        return Optional.ofNullable(ucCancelLogEntity).map(UcCancelLogEntity::getBeforeInfo).orElse(CharSequenceUtil.EMPTY);
    }

    private String cancelIdCard(String idCard) {
        return CharSequenceUtil.addPrefixIfNot(idCard, StrPool.DASHED);
    }

    private String recoverIdCard(String idCard) {
        return CharSequenceUtil.removePrefix(idCard, StrPool.DASHED);
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeInfo(Long ucUserId, Integer isCancel) {
        log.info("注销/恢复账号,用户Id：{}， 是否注销：{}", ucUserId, YesNoEnum.getDescriptionByValue(isCancel));
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("用户中心ID不能为空！");

        DoctorEntity doctor = doctorService.getDoctorByUcUserId(ucUserId);
        Ensure.that(doctor).isNotNull().orThrowBusinessException("医生不存在");
        Ensure.that(doctor.getUserId()).isNotNull().orThrowBusinessException("医生不存在");

        UcUserEntity oldUser = ucUserService.getById(ucUserId);
        Ensure.that(oldUser).isNotNull().orThrowBusinessException("用户不存在");
        Ensure.that(oldUser.getUcRoleList()).isNotEmpty().orThrowBusinessException("用户未绑定任何角色");

        if (YesNoEnum.isYes(isCancel)) {
            Ensure.that(YesNoEnum.isYes(doctor.getIsCancel())).isFalse().orThrowBusinessException("用户已注销，请勿重复操作");
        } else {
            Ensure.that(YesNoEnum.isYes(doctor.getIsCancel())).isTrue().orThrowBusinessException("用户已恢复，请勿重复操作");
        }

        String changeMobile = YesNoEnum.isYes(isCancel) ? cancelMobile(ucUserId, doctor.getPhone()) : recoverMobile(ucUserId);

        UcUserEntity newUcUser = ucUserService.selectByMobile(changeMobile);

        if (null == newUcUser) {
            oldUser.setMobile(changeMobile);
            ucUserService.updateById(oldUser);

            // 判断是否存在患者角色
            if (oldUser.getUcRoleList().stream().anyMatch(x -> AccountTypeEnum.isPatient(x.getId().intValue()))) {
                List<PatientEntity> patientEntities = patientService.selectByUcUserId(oldUser.getId());
                patientEntities.forEach(patient -> {
                    patient.setPhone(changeMobile);
                    patientService.saveOrUpdate(patient);
                });

                // 患者端退出登录
                log.info("[患者退出登录]ucUserId:{}", ucUserId);
                loginFacade.logoutById(AccountTypeEnum.PATIENT.getValue(), ucUserId);
            }

            if (oldUser.getUcRoleList().stream().anyMatch(x -> AccountTypeEnum.isDoctor(x.getId().intValue()))) {
                doctor.setPhone(changeMobile);
                doctor.setIsCancel(isCancel);
                doctorService.saveOrUpdate(doctor);

                DrLoginEntity drLogin = drLoginService.getById(doctor.getUserId());
                drLogin.setPhoneNum(changeMobile);
                drLogin.setToken(CharSequenceUtil.EMPTY);
                drLogin.setChangedAt(new Date());
                drLoginService.updateById(drLogin);

                // 清除身份证
                DrLicenceEntity drLicenceEntity = drLicenceService.selectByDoctorIdAndType(doctor.getId(), LicenceTypeEnum.ID_CARD.getCode());
                if (null != drLicenceEntity && CharSequenceUtil.isNotEmpty(drLicenceEntity.getNumber())) {
                    String changeIdCard = YesNoEnum.isYes(isCancel) ? cancelIdCard(drLicenceEntity.getNumber()) : recoverIdCard(drLicenceEntity.getNumber());
                    drLicenceEntity.setNumber(changeIdCard);
                    drLicenceService.updateById(drLicenceEntity);
                }

                // 医生端退出登录
                log.info("[医生退出登录]doctorId:{}", doctor.getId());
                doctorFeignClient.logout(doctor.getId());
                loginFacade.logoutById(AccountTypeEnum.DOCTOR.getValue(), doctor.getUcUserId());
            }
            StrongAccountClient.modifyMobile(changeMobile, oldUser.getId());
        } else {
            throw new BusinessException("该手机号已存在启用状态账号，每个手机号只允许一个账号启用，如需启用此账号，请先注销启用状态账号。");
        }
    }
}
