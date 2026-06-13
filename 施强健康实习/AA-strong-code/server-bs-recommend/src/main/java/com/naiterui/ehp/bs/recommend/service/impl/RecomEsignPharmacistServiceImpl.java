package com.naiterui.ehp.bs.recommend.service.impl;

import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.encypt.AESUtil;
import com.naiterui.ehp.bp.utils.encypt.GengerCode;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignPharmacist;
import com.naiterui.ehp.bs.recommend.dao.IRecomEsignPharmacistDao;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IESignAcSignService;
import com.naiterui.ehp.bs.recommend.service.IRecomEsignPharmacistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Date;

/**
 * @author guoyongxiang
 * @date 2019-07-26 15:34
 * @since 1.0.0
 */
@Service
public class RecomEsignPharmacistServiceImpl implements IRecomEsignPharmacistService {

    public static final String PHARMACIST_SIGN_PASS_SECRET = "ntr803";

    @Autowired
    private IRecomEsignPharmacistDao recomPharmacistUserDao;
    @Autowired
    private IESignAcSignService eSignAcSignService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addUser(Long pharmacistId, String idCard, String name, String phone, Integer agencyId) throws IOException, BusinessException {
        RecomEsignPharmacist pharmacistUser = recomPharmacistUserDao.findByPharmacistId(pharmacistId);
        if(agencyId == null){
            agencyId = AgencyContant.TONGLU_AGENCY;
        }
        if (pharmacistUser == null) {
            pharmacistUser = new RecomEsignPharmacist();
            pharmacistUser.setPharmacistId(pharmacistId);
            pharmacistUser.setName(name);
            pharmacistUser.setIdCard(idCard);
            pharmacistUser.setPhone(phone);
            String salt = GengerCode.generateSaltCode();
            pharmacistUser.setSalt(salt);
            pharmacistUser.setType(RecomEsignPharmacist.TYPE_NORMAL_USER);
            pharmacistUser.setStatus(RecomEsignPharmacist.STATUS_NORMAL);
            pharmacistUser.setAgencyId(agencyId);
            pharmacistUser.setCreatedAt(new Date());
            pharmacistUser.setChangedBy("system");
            pharmacistUser.setChangedAt(new Date());
            pharmacistUser.setChangedBy("system");
            recomPharmacistUserDao.save(pharmacistUser);

        }
        // 创建电子签名用户
        eSignAcSignService.addSignUserForPharmacist(pharmacistUser);

    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void setPhPwd(Long pharmacistId, String signPwd) throws BusinessException {
        RecomEsignPharmacist pharmacistUser = recomPharmacistUserDao.findByPharmacistId(pharmacistId);
        if(pharmacistUser == null){
            throw new BusinessException(ExceptionCodes.ESIGN_PHARMACIST_USER_NOT_EXIST);
        }
        String encryptSignPwd = AESUtil.encrypt(RecomEsignPharmacistServiceImpl.PHARMACIST_SIGN_PASS_SECRET + pharmacistUser.getSalt(), signPwd);
        pharmacistUser.setEncodePassword(encryptSignPwd);
        pharmacistUser.setType(RecomEsignPharmacist.TYPE_AUTO_AUDIT_USER);
        pharmacistUser.setChangedAt(new Date());
        pharmacistUser.setChangedBy("signPwdSet");
        recomPharmacistUserDao.update(pharmacistUser);
    }

    public static void main(String[] args) {
        String encryptSignPwd = AESUtil.encrypt(RecomEsignPharmacistServiceImpl.PHARMACIST_SIGN_PASS_SECRET + "5oRefklVrg", "180078");
        System.out.println(encryptSignPwd);
    }
}
