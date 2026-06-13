package com.naiterui.ehp.bs.recommend.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Set;

import com.naiterui.ehp.bs.recommend.service.properties.AdvanceMedicalRecordProperties;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.naiterui.ehp.bp.bo.recommend.param.RecomAuditParamBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditConfig;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditLog;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignPharmacist;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomAuditConfigDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomAuditLogDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomEsignPharmacistDao;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.func.RecomSettingFunc;
import com.naiterui.ehp.bs.recommend.service.IESignAcSignService;
import com.naiterui.ehp.bs.recommend.service.IRecomAuditService;
import com.naiterui.ehp.bs.recommend.service.IRecomService;

import javax.annotation.Resource;

/**
 * @author guoyongxiang
 * @date 2019-06-20 15:00
 * @since 1.0.0
 */
@Service
public class RecomAuditServiceImpl implements IRecomAuditService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RecomAuditServiceImpl.class);

    @Autowired
    private IRecomAuditConfigDao recomAuditConfigDao;
    @Autowired
    private IRecomAuditLogDao recomAuditLogDao;
    @Autowired
    private IRecomService recomService;
    @Autowired
    private IRecomEsignPharmacistDao recomEsginPharmacistDao;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Autowired
    private IESignAcSignService eSignAcSignService;
    @Autowired
    private RecomSettingFunc recomSettingFunc;

    @Resource
    private RecomUtil recomUtil;

    @Resource
    private AdvanceMedicalRecordProperties advanceMedicalRecordProperties;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void audit(RecomAuditParamBO auditParamBO, String operator) throws BusinessException {

        RecomAuditLog auditLog = recomAuditLogDao.findByRecomId(auditParamBO.getRecomId());
        if (auditLog == null) {
            LOGGER.warn("处方不存在 recomId:{}", auditParamBO.getRecomId());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if (auditLog.getStatus() != RecomAuditLog.AUDIT_STATUS_PENDING) {
            LOGGER.warn("处方已审核 recomId:{}, status:{}", auditParamBO.getRecomId(), auditLog.getStatus());
            throw new BusinessException(ExceptionCodes.RECOM_CMS_AUDIT_ALREADY);
        }

        // 查询药师用户
        RecomEsignPharmacist user = recomEsginPharmacistDao.findByPharmacistIdAndStatus(auditParamBO.getPharmacistId(),
                RecomEsignPharmacist.STATUS_NORMAL);
        if (user == null) {
            LOGGER.warn("药师信息未同步 pharmacistId:{}, recomId:{}, status:{}, remark:{}", auditParamBO.getPharmacistId(), auditParamBO.getRecomId(),
                    auditParamBO.getStatus(),
                    auditParamBO.getRemark());
            throw new BusinessException(ExceptionCodes.PHARMACIST_INFO_NOT_SYNC);
        }

        Date auditTime = new Date();
        auditLog.setStatus(auditParamBO.getStatus());
        auditLog.setRemark(auditParamBO.getRemark());
        auditLog.setPharmacistId(user.getPharmacistId());
        auditLog.setPharmacistName(user.getName());
        auditLog.setChangedAt(auditTime);
        auditLog.setChangedBy(operator);
        auditLog.setAuditTime(auditTime);
        this.recomAuditLogDao.update(auditLog);

        // 审核结果通知
        if (RecomAuditLog.AUDIT_STATUS_PASS == auditParamBO.getStatus()) {
            // 药师签名
            if (auditParamBO.getForce() == null || auditParamBO.getForce() != RecomAuditParamBO.FORCE_TRUE) {
                this.pharmacistSign(auditParamBO.getRecomId(), user, auditParamBO.getSignPwd());
            } else {
                LOGGER.info("处方审核-接收到强制审核标识，该处方跳过药师电子签名 recomId:{}, status:{}, operator:{}", auditParamBO.getRecomId(), auditParamBO.getStatus(),
                        operator);
            }

            recomService.saveCrmRecomConfirm(auditParamBO.getRecomId(), user.getName(), auditTime.getTime(),
                    DrMedicationRecomInfo.CHECKING_STATUS_PASS,
                    auditParamBO.getRemark());
        } else {
            recomService.saveCrmRecomConfirm(auditParamBO.getRecomId(), user.getName(), auditTime.getTime(),
                    DrMedicationRecomInfo.CHECKING_STATUS_NOT_PASS,
                    auditParamBO.getRemark());
        }

    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void auditConfig(Integer auditType, String remark, String operator) {
        RecomAuditConfig config = new RecomAuditConfig();
        config.setAuditType(auditType);
        config.setRemark(remark);
        config.setCreatedAt(new Date());
        config.setCreatedBy(operator);
        recomAuditConfigDao.save(config);

        // 刷新缓存
        recomSettingFunc.refreshSetting();
    }

    /**
     * 药师签名
     *
     * @param recomId
     * @param user
     * @param signPwd
     *
     * @throws BusinessException
     */
    @Override
    public void pharmacistSign(Long recomId, RecomEsignPharmacist user, String signPwd) throws BusinessException {

        // 查询处方是否签名
        DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        MedicationRecom recom = medicationRecomDao.getMedicationRecomById(recomId);
        if (recomInfo == null || recom == null) {
            LOGGER.warn("药师签名-处方数据缺失 recomId:{}", recomId);
            throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
        }

        if (recomInfo.getDoctorSignStatus() != DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_DONE) {
            recomUtil.tryRecomSignRetry(recomId, advanceMedicalRecordProperties.getPharmacistAsignDelaySeconds());
            LOGGER.info("药师签名-处方医师未进行电子签名,药师跳过电子签名 recomId:{}", recomId);
            return;
        }

        String contractNo = this.eSignAcSignService.getPharmacistSignContractNo(user.getPharmacistId(), recomId);
        try {
            // 预签署
            String signUrl = this.eSignAcSignService.preSignForPharmacist(recomId, recomInfo.getDoctorId(), user.getPharmacistId(), user
                            .getIdCard(),
                    user.getName());

            if (StringUtils.isBlank(signUrl)) {
                LOGGER.warn("药师签名-药师处方预签署未成功发起，跳过药师处方签署 recomId:{}, pharmacistId:{}", recomId, user.getPharmacistId());
                return;
            }
        } catch (BusinessException e) {
            if (e.getCode() != ExceptionCodes.ESIGN_FILE_SN_REPEAT) {
                LOGGER.warn("处方审核-药师电子签名，预签署异常 recomId:{}, msg:{}", recomId, e.getMessage());
                throw new BusinessException(ExceptionCodes.RECOM_CMS_AUDIT_SIGN_FAILED, e.getMessage());
            }
            LOGGER.info("处方审核-药师预签署单文件编号重复，跳过预签署 recomId:{}, contractNo:{}", recomId, contractNo);
        }

        try {
            // 药师签署
            this.eSignAcSignService.signForPharmacist(recomId, user.getPharmacistId(), user.getIdCard(), user.getName(), signPwd);
        } catch (BusinessException e) {
            if (e.getCode() == ExceptionCodes.ESIGN_SIGN_PWD_ERR) {
                LOGGER.warn("处方审核-药师电子签名-签署密码错误 recomId:{}, msg:{}", recomId, e.getMessage());
                throw e;
            }
            LOGGER.warn("处方审核-药师电子签名异常 recomId:{}, msg:{}", recomId, e.getMessage());
            throw new BusinessException(ExceptionCodes.RECOM_CMS_AUDIT_SIGN_FAILED, e.getMessage());
        }
    }

    /**
     * 根据处方id查询审核信息
     *
     * @param recommendIds
     * @author liuqiuyi
     * @date 2024/9/11 10:35
     */
    @Override
    public List<RecomAuditLog> listRecomAuditLogByRecommendIds(Set<Long> recommendIds) {
        return recomAuditLogDao.findByRecomIds(recommendIds);
    }
}
