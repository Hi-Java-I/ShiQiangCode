package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.strong.storage.client.StorageClient;
import com.drstrong.health.imapi.domain.dto.BatchGroupIdsDTO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.context.SpringContextHolder;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomEsignDoctorDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomEsignPharmacistDao;
import com.naiterui.ehp.bs.recommend.dao.IRecommPrescriptionDao;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mapper.ICmsRecordAgencyDao;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IDrPtRecomService;
import com.naiterui.ehp.bs.recommend.service.IESignAcSignService;
import com.naiterui.ehp.bs.recommend.service.IRecomCreaterService;
import com.naiterui.ehp.bs.recommend.util.DateTimeUtil;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.util.RecomSignAcsignUtil;
import com.naiterui.ehp.bs.recommend.util.SealImageUtil;
import com.naiterui.ehp.bs.recommend.vo.ModifyDoctorAgencyListSeal;
import com.naiterui.ehp.bs.recommend.vo.ModifyDoctorAgencySeal;
import com.naiterui.ehp.bs.recommend.vo.dto.DoctorRecordDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.checkerframework.checker.units.qual.A;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author guoyongxiang
 * @date 2019-07-23 19:43
 * @since 1.0.0
 */
@Service
public class ESignAcSignServiceImpl implements IESignAcSignService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ESignAcSignServiceImpl.class);

    private static final String HAINAN_ENTERPRISE_ACCOUNT = ConfigUtil.getString("esign.hainan.enterprise.account");

    private static final String STATIC_BASE_PATH = ConfigUtil.getString("sys.static.resources.base.path");
    /**
     * 签名文件前缀
     */
    private static final String SIGN_FILENAME_PRE = ConfigUtil.getString("esign.sign.filename.pre");
    private static final String SIGN_RESULT_NOTIFY_URL = ConfigUtil.getString("esign.sign.result.notify.url");
    private static final String RES_BASE_PATH = ConfigUtil.getString("sys.static.resources.base.path");
    private static final String PREC_BASE_PATH_PREFIX = ConfigUtil.getString("tuijian.generate.prescription.path") + "/esign";//
    // ODC处方图片路径前缀
    private static final String TITLE_SUFFIX = "专用章";
//    public static final String TONGLU_HOSPITAL_NAME = "杭州桐庐施强互联网医院";
//    public static final String HAINAN_HOSPITAL_NAME = "海南施强互联网医院";
    /**
     * 签名印章图片路径前缀
     */
    private static final String SEAL_PATH_PRE = ConfigUtil.getString("esign.seal.path");
    private static final String SEAL_PATH_PRE_DR = SEAL_PATH_PRE + "dr/";
    private static final String SEAL_PATH_PRE_PH = SEAL_PATH_PRE + "ph/";

    private static final String BATH_PATH = ConfigUtil.getString("sys.static.resources.base.path");
    /**cd ..
     * 待签署文件有效期(过期无法签署)
     */
    private static final Integer SIGN_FILE_VALITY_DAYS = 3;

    /**
     * 处方文件编号用户类型-机构
     */
    private static final String USER_TYPE_ORG = "10";

    /**
     * 处方文件编号用户类型-医生
     */
    private static final String USER_TYPE_DR = "0";
    /**
     * 处方文件编号用户类型-药师
     */
    private static final String USER_TYPE_PH = "1";

    @Autowired
    private IDoctorFeignClient doctorFeignClient;
    @Autowired
    private IRecomCreaterService recomCreaterService;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private IRecommPrescriptionDao recommPrescriptionDao;
    @Autowired
    private IRecomEsignDoctorDao recomEsignDoctorDao;
    @Autowired
    private IRecomEsignPharmacistDao recomEsignPharmacistDao;
    @Autowired
    private ICmsRecordAgencyDao iCmsRecordAgencyDao;
    @Autowired
    private IDrPtRecomService drPtRecomService;
    @Autowired
    private StorageClient storageClient;
    @Autowired
    private DoctorFacadePlus doctorFacadePlus;
    @Value("${bs.recommend.update.modify.size:300}")
    private Long updateSize;

    @Override
    public void addSignUser(Long doctorId,Integer agencyId) throws BusinessException, IOException {
        DoctorRecordDTO recordDTO = doctorFeignClient.getDoctorRecordInfo(doctorId);
        // 生成签名印章
        String filepath = SEAL_PATH_PRE_DR + recordDTO.getDoctorId() + ".png";
        File file = SealImageUtil.graphicsGeneration2(getTitle(agencyId, doctorId), "医生：" + recordDTO.getDoctorName(), filepath);

        // 将文件上传到七牛云,上传路径首字符不能是/
        String uploadPath = filepath.replace(BATH_PATH + "/", "");
        try {
            LOGGER.info("医生签名章：上传七牛云 uploadPath:{}", uploadPath);
            String result = storageClient.upload(uploadPath, file);
            LOGGER.info("医生签名章：上传七牛云 result:{}", result);
        } catch (Exception e) {
            LOGGER.error("医生签名章：上传七牛云异常 uploadPath:{}", uploadPath, e);
        }

        String phone = RecomSignAcsignUtil.addUser(recordDTO.getDoctorName(), recordDTO.getCertNo(), recordDTO.getPhone(), filepath, getIdType(recordDTO.getCertNo()));
        boolean create = false;
        RecomEsignDoctor doctor = this.recomEsignDoctorDao.findByDoctorId(doctorId);
        if(doctor == null){
            doctor = new RecomEsignDoctor();
            doctor.setCreatedAt(new Date());
            create = true;
        }
        // 签名注册用户入库
        doctor.setDoctorId(doctorId);
        doctor.setName(recordDTO.getDoctorName());
        doctor.setIdCard(recordDTO.getCertNo());
        doctor.setPhone(phone);
        doctor.setSealImage(filepath);
        doctor.setChangedAt(new Date());
        if(create){
            recomEsignDoctorDao.save(doctor);
        }else{
            recomEsignDoctorDao.update(doctor);
        }
    }


    /**
     * 81 -香港
     * 82 -澳门
     * 83 -台湾
     * @param idCard
     * @return
     */
    private Integer getIdType(String idCard){
        if (idCard.startsWith(RecomSignAcsignUtil.HONG_KONG_PREFIX) || idCard.startsWith(RecomSignAcsignUtil.MACAO_PREFIX)){
            return RecomSignAcsignUtil.USER_IDENTIFY_TYPE_HONG_KONG;
        }else if (idCard.startsWith(RecomSignAcsignUtil.TAIWAN_PREFIX)){
            return RecomSignAcsignUtil.USER_IDENTIFY_TYPE_TAIWAN;
        }
        return null;
    }


    @Override
    public void addSignUserForPharmacist(RecomEsignPharmacist user) throws IOException, BusinessException {
        String filepath = SEAL_PATH_PRE_PH + user.getPharmacistId() + ".png";
        File file = SealImageUtil.graphicsGeneration2(getTitle(user.getAgencyId(), null), "药师：" + user.getName(), filepath);

        // 将文件上传到七牛云,上传路径首字符不能是/
        String uploadPath = filepath.replace(BATH_PATH + "/", "");
        try {
            LOGGER.info("药师签名章：上传七牛云 uploadPath:{}, filepath={}", uploadPath, filepath);
            String result = storageClient.upload(uploadPath, file);
            LOGGER.info("药师签名章：上传七牛云 result:{}, filepath={}", result, filepath);
        } catch (Exception e) {
            LOGGER.error("药师签名章：上传七牛云异常 uploadPath:{}", uploadPath, e);
        }

        RecomSignAcsignUtil.addUser(user.getName(), user.getIdCard(), user.getPhone(), filepath, null);
    }

    @Override
    public String preSign(Long doctorId, Long recomId, String filePath, Integer authorizeSign, Integer doctorAgencyId) throws BusinessException {
        RecomEsignDoctor doctor = recomEsignDoctorDao.findByDoctorId(doctorId);
        // 查询补录电子签名用户信息
        if (doctor == null) {
            ThreadPoolUtil.execute(() -> {
                try {
                    LOGGER.warn("电子签名-医生信息未同步,本处方调过电子签名,尝试签名用户注册补录 doctorId:{}, recomId:{}", doctorId, recomId);
                    IESignAcSignService signAcSignService = SpringContextHolder.getBean(IESignAcSignService.class);
                    //查询医生备案医院
                    DrRecordRelation drRecordRelation = iCmsRecordAgencyDao.selectRecordAgencyByDoctorId(doctorId);
                    Integer agencyId = AgencyContant.TONGLU_AGENCY;
                    if (drRecordRelation != null) {
                        agencyId = drRecordRelation.getAgencyId();
                    }
                    signAcSignService.addSignUser(doctorId, agencyId);
                    LOGGER.info("电子签名-补录医生签名用户信息成功 doctorId:{}", doctorId);
                } catch (BusinessException e) {
                    LOGGER.warn("电子签名-处方预签署补录用户信息失败 doctorId:{}, msg:{}", doctorId, e.getMessage());
                } catch (IOException e) {
                    LOGGER.error("电子签名-处方预签署补录用户信息异常 doctorId:{},e:{}", doctorId, e);
                } catch (Exception e) {
                    LOGGER.error("电子签名-处方预签署补录用户信息Exception doctorId:{},e:{}", doctorId, e);
                }
            });
            return "";
        }

        if (AgencyContant.HAINAN_AGENCY.equals(doctorAgencyId)) {
            // 上传待签署文件  传首次签署时的签署单号
            String contractNo = this.getDrSignContractNo(doctorId, recomId);
            String firstContractNo = this.getOrgSignContractNo(doctorId, recomId);
            RecomSignAcsignUtil.createContract(contractNo, SIGN_FILE_VALITY_DAYS, null, firstContractNo, SIGN_RESULT_NOTIFY_URL);
            int signType = 3;
            if(Objects.equals(PropertyValueConstants.YES_AUTHORIZATION_SIGN, authorizeSign)){
                // 如果授权了 则无感知签名
                signType = 2;
            }
            return RecomSignAcsignUtil.addSignerNew(doctor.getIdCard(), RecomSignAcsignUtil.SIGN_MODE_MOBILE, contractNo,signType, RecomSignAcsignUtil.USER_TYPE_DR);
        } else {
            String contractNo = this.getDrSignContractNo(doctorId, recomId);
            // 获取签署链接
            RecomSignAcsignUtil.createContract(contractNo, SIGN_FILE_VALITY_DAYS, filePath, null, SIGN_RESULT_NOTIFY_URL);
            return RecomSignAcsignUtil.addSigner(doctor.getName(), doctor.getIdCard(), RecomSignAcsignUtil.SIGN_MODE_MOBILE, contractNo, authorizeSign);
        }
    }

    @Override
    public String preSignForPharmacist(Long recomId, Long doctorId, Long phId, String phIdNo, String phName) throws BusinessException {
        // 查询医师签名处方文件(无结果主动查询)
        RecommPrescription recommPrescription = recommPrescriptionDao.findByRecomIdAndType(recomId, RecommPrescription.TYPE_DOCTOR_SIGN);
        String filePath = "";
        String doctorSignFileNo = this.getDrSignContractNo(doctorId, recomId);
        if (recommPrescription == null) {
            LOGGER.warn("药师签名-医师签名文件不存在,主动查询签署结果 recomId:{}", recomId);

            Integer signResult = RecomSignAcsignUtil.getContractStatus(doctorSignFileNo);
            if (RecomSignAcsignUtil.SIGN_RESULT_SUCCESS == signResult) {
                // 下载医师签署文件
                LOGGER.info("药师签名-查询到医师电子签名成功,正在下载签署处方 recomId:{}", recomId);
                filePath = this.downloadSignFile(doctorSignFileNo);

                // 持久化签名文件
                recomCreaterService.savePrescriptionFile(doctorSignFileNo, filePath, recomId, RecommPrescription.TYPE_DOCTOR_SIGN);
                LOGGER.info("药师签名-医师签名下载持久化完成 recomId:{}, path:{}", recomId, filePath);
            } else {
                LOGGER.warn("药师签名-医师签署未完成，调过处方预签署 recomId:{}, doctorSignFileNo:{}, signResult:{}, filePath:{}", recomId, doctorSignFileNo, signResult,
                        filePath);
                return "";
            }
        }

        // 药师预签署
        return this.preSignForPharmacist(phId, phIdNo, phName, recomId, doctorSignFileNo);
    }

    @Override
    public String preSignForPharmacist(Long pharmacistId, String idNo, String name, Long recomId, String doctorSignFileNo) throws BusinessException {
        String contractNo = this.getPharmacistSignContractNo(pharmacistId, recomId);

        // 获取签署链接
        RecomSignAcsignUtil.createContract(contractNo, SIGN_FILE_VALITY_DAYS, null, doctorSignFileNo, SIGN_RESULT_NOTIFY_URL);
        return RecomSignAcsignUtil.addSigner(name, idNo, RecomSignAcsignUtil.SIGN_MODE_WEB, contractNo, PropertyValueConstants.NO_AUTHORIZATION_SIGN);
    }

    @Override
    public void signForPharmacist(Long recomId, Long pharmacistId, String idCard, String name, String signPwd) throws BusinessException {
        String contractNo = this.getPharmacistSignContractNo(pharmacistId, recomId);
        RecomSignAcsignUtil.signContract(contractNo, idCard, name, signPwd);
    }

    @Override
    public String getModifyPasswordLink(Long doctorId) throws BusinessException {
        RecomEsignDoctor doctor = recomEsignDoctorDao.findByDoctorId(doctorId);
        if (doctor == null) {
            LOGGER.warn("医生用户到爱签进行用户注册，需重新备案 doctorId:{}", doctorId);
            throw new BusinessException(ExceptionCodes.ESIGN_USER_SYNC_FAILED);
        }
        return RecomSignAcsignUtil.getPasswordModifyLink(doctor.getIdCard());
    }


    @Override
    public String downloadSignFile(String contractNo) throws BusinessException {
        String[] arr = contractNo.split("_");
        String downloadPath = PREC_BASE_PATH_PREFIX + "/" + arr[0] + "/" + arr[1] + "/";
        String fileName = contractNo + ".pdf";
        byte[] fileBytes = RecomSignAcsignUtil.downloadContractV2(contractNo, RES_BASE_PATH + downloadPath + fileName);

        // 将文件上传到七牛云
        String uploadPath = downloadPath + fileName;
        // 去掉首字符/, 七牛云上传路径首字符不能是/
        String finalUploadPath = uploadPath.substring(1);
        try {
            LOGGER.info("医生或药师签名处方：上传七牛云 finalUploadPath:{}", finalUploadPath);
            String result = storageClient.upload(finalUploadPath, fileBytes);
            LOGGER.info("医生或药师签名处方：上传七牛云 result:{}", result);
        } catch (Exception e) {
            LOGGER.error("医生或药师签名处方：上传七牛云异常 finalUploadPath:{}", finalUploadPath, e);
        }

        // 不能返回finalUploadPath，该路径需要保存到库中，如果首字符不是/，会导致拼接域名后全路径错误
        return uploadPath;
    }

    @Override
    public void downloadSignFileOrg(String contractNo, String filePathNew) {
        String[] arr = contractNo.split("_");
        String downloadPath = PREC_BASE_PATH_PREFIX + "/" + arr[0] + "/" + arr[1] + "/";
        String fileName = contractNo + ".pdf";
        byte[] fileBytes = RecomSignAcsignUtil.downloadContractV2(contractNo, RES_BASE_PATH + downloadPath + fileName);

        // 将文件上传到七牛云
        String uploadPath = filePathNew;
        // 去掉首字符/, 七牛云上传路径首字符不能是/
        String finalUploadPath = uploadPath.substring(1);
        try {
            LOGGER.info("调用爱签盖公司章 公司盖章：上传七牛云 finalUploadPath:{}", finalUploadPath);
            String result = storageClient.upload(finalUploadPath, fileBytes);
            LOGGER.info("调用爱签盖公司章 公司盖章：上传七牛云 result:{}", result);
        } catch (Exception e) {
            LOGGER.error("调用爱签盖公司章：上传七牛云异常 finalUploadPath:{}", finalUploadPath, e);
        }
    }

    @Override
    public void modifyPhoneForDr(Long doctorId, String phone) throws BusinessException {
        DoctorRecordDTO recordDTO = doctorFeignClient.getDoctorRecordInfo(doctorId);
        RecomSignAcsignUtil.updateNotifyMobile(recordDTO.getCertNo(), recordDTO.getDoctorName(), phone);
    }

    @Override
    public String getOrgSignContractNo(Long doctorId, Long recomId) {
        return SIGN_FILENAME_PRE + "-" + USER_TYPE_ORG + "_" + doctorId + "_" + recomId;
    }


    @Override
    public String getDrSignContractNo(Long doctorId, Long recomId) {
        return SIGN_FILENAME_PRE + "-" + USER_TYPE_DR + "_" + doctorId + "_" + recomId;
    }


    @Override
    public String getPharmacistSignContractNo(Long pharmacistId, Long recomId) {
        return SIGN_FILENAME_PRE + "-" + USER_TYPE_PH + "_" + pharmacistId + "_" + recomId;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void signResult(String contractNo, Integer status, String timestamp) throws BusinessException {
        String[] arr = contractNo.split("_");
        String pre = arr[0];
        Long userId = Long.valueOf(arr[1]);
        Long recomId = Long.valueOf(arr[2]);
        // 查询处方ID
        DrMedicationRecomInfo recom = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        if (recom == null) {
            LOGGER.warn("处方记录缺失 recomId:{}, contractNo:{}", recomId, contractNo);
            throw new BusinessException(ExceptionCodes.RECOM_NOT_FOUND);
        }
        String userType = pre.split("-")[1];

        // 放重复校验
        if (USER_TYPE_DR.equals(userType)) {
            // 已签名
            if (recom.getDoctorSignStatus().equals(DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_DONE) || recom.getDoctorSignStatus()
                                                                                                          .equals(DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_FAIL)) {
                LOGGER.info("电子签名-重复回调-医生结果 contractNo:{}, status:{}, timestamp:{}", contractNo, status, timestamp);
                return;
            }

        } else {
            if (recom.getPharmacistSignStatus().equals(DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_DONE) || recom.getPharmacistSignStatus()
                                                                                                                  .equals(DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_FAIL)) {
                LOGGER.info("电子签名-重复回调-药师结果 contractNo:{}, status:{}, timestamp:{}", contractNo, status, timestamp);
                return;
            }
        }


        String signFileNo = "";
        Integer fileType;
        if (status == RecomSignAcsignUtil.SIGN_RESULT_SUCCESS) {

            Date signTime = DateUtil.parseStrToDateTime(timestamp);
            if (USER_TYPE_DR.equals(userType)) {
                // 医师签名文件
                signFileNo = this.getDrSignContractNo(userId, recomId);
                fileType = RecommPrescription.TYPE_DOCTOR_SIGN;
                this.medicationRecomInfoDao.updateDoctorSignStatus(recomId, DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_DONE, signTime);
            } else if (USER_TYPE_PH.equals(userType)) {
                // 药师签名文件
                signFileNo = this.getPharmacistSignContractNo(userId, recomId);
                fileType = RecommPrescription.TYPE_PHARMACIST_SIGN;
                this.medicationRecomInfoDao.updatePharmacistSignStatus(recomId, DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_DONE, signTime);
            } else {
                LOGGER.info("调用爱签盖公司章 回调开始, contractNo={}", contractNo);
                signFileNo = this.getOrgSignContractNo(userId, recomId);
                fileType = RecommPrescription.TYPE_UNSIGN;
            }

            final String fileNo = signFileNo;
            try {
                String filePath = this.downloadSignFile(contractNo);

                // 生成演示用静态图章PDF
                //try {
                //    filePath = this.addStaticSeal(recomId, userId, userType);
                //    filePath = filePath.replaceAll(RES_BASE_PATH, "");
                //} catch (IOException | DocumentException e) {
                //    LOGGER.error("生成静态PDF文件异常 recomId:{}, userId:{}, userType:{}", recomId, userId, userType, e);
                //}
                // ===================

                if (USER_TYPE_ORG.equals(userType)) {
                     // 更新表 recomm_prescription 的文件路径和版本号
                    RecommPrescription recommPrescription = recommPrescriptionDao.findByRecomIdAndType(recomId, RecommPrescription.TYPE_UNSIGN);
                    String filePathNew = recommPrescription.getPrescriptionPhotoUrl();
                    this.downloadSignFileOrg(contractNo, filePathNew);
                    recommPrescription.setVersion(recommPrescription.getVersion() + 1);
                    recommPrescriptionDao.update(recommPrescription);
                } else {
                    recomCreaterService.savePrescriptionFile(fileNo, filePath, recomId, fileType);
                }
                LOGGER.info("电子签名-签名文件下载持久化完成 recomId:{}, path:{}", recomId, filePath);
            } catch (BusinessException e) {
                LOGGER.warn("电子签名-签名文件下载失败 recomId:{}, msg:{}", recomId, e.getMessage());
                throw e;
            } catch (Exception e) {
                LOGGER.error("电子签名-签名文件下载异常 recomId:{}", recomId, e);
                throw e;
            }

        } else {
            LOGGER.warn("电子签名-签名失败 recomId:{}, contractNo:{}, acsignStatus:{}", recomId, contractNo, status);
            if (USER_TYPE_DR.equals(userType)) {
                this.medicationRecomInfoDao.updateDoctorSignStatus(recomId, DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_FAIL, null);
            } else if (USER_TYPE_PH.equals(userType)) {
                this.medicationRecomInfoDao.updatePharmacistSignStatus(recomId, DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_FAIL, null);
            } else {
                // 处理公司盖章失败： 暂时不处理
            }
        }
    }


    @Override
    public Integer getDrSignResult(Long doctorId, Long recomId) throws BusinessException {
        String contractNo = this.getDrSignContractNo(doctorId, recomId);
        return RecomSignAcsignUtil.getContractStatus(contractNo);
    }


    @Override
    public Integer getPhSignResult(Long pharmacistId, Long recomId) throws BusinessException {
        String contractNo = this.getPharmacistSignContractNo(pharmacistId, recomId);
        return RecomSignAcsignUtil.getContractStatus(contractNo);
    }

    @Override
    public void addDrSeal(Long doctorId,Integer agencyId) throws BusinessException, IOException {
        RecomEsignDoctor doctor = this.recomEsignDoctorDao.findByDoctorId(doctorId);
        if (doctor == null) {
            LOGGER.warn("医生ID未同步到爱签 doctorId:{}", doctorId);
            throw new BusinessException(ExceptionCodes.ESIGN_USER_SYNC_FAILED);
        }
        String sn = DateUtil.formatDate(new Date(), "yyMMddHHmmss");
        String sealCode = SIGN_FILENAME_PRE + USER_TYPE_DR + "_" + doctor.getId() + "_" + sn;
        String filepath = SEAL_PATH_PRE_DR + doctor.getDoctorId() + ".png";
        boolean result = SealImageUtil.graphicsGeneration(getTitle(agencyId,doctorId), "医生：" + doctor.getName(), filepath);
        if (!result) {
            LOGGER.warn("签章文件生成失败 doctorId:{}", doctorId);
            throw new BusinessException(ExceptionCodes.USER_DEFINED_ERROR, "签章文件生成失败");
        }
        RecomSignAcsignUtil.addUserSeal(sealCode, doctor.getIdCard(), filepath);

        doctor.setSealImage(filepath);
        doctor.setChangedAt(new Date());
        this.recomEsignDoctorDao.update(doctor);
        LOGGER.warn("医生签章文件更新成功 doctorId:{}", doctorId);
    }

    @Override
    @Transactional(readOnly = false)
    public void modifyDrSeal(Long doctorId, Integer agencyId, String doctorName) throws BusinessException, IOException {
        RecomEsignDoctor doctor = this.recomEsignDoctorDao.findByDoctorId(doctorId);
        if (doctor == null) {
            LOGGER.warn("医生ID未同步到爱签 doctorId:{}", doctorId);
            throw new BusinessException(ExceptionCodes.ESIGN_USER_SYNC_FAILED);
        }
        doctor.setName(doctorName);
        // 生成签名印章
        String filepath = SEAL_PATH_PRE_DR + doctorId + ".png";
        File file = SealImageUtil.graphicsGeneration2(getTitle(agencyId, doctorId), "医生：" + doctorName, filepath);

        // 将文件上传到七牛云,上传路径首字符不能是/
        String uploadPath = filepath.replace(BATH_PATH + "/", "");
        String sealCode = SIGN_FILENAME_PRE + USER_TYPE_DR + "_" + doctor.getId() + "_" + System.currentTimeMillis();
        try {
            LOGGER.info("医生签名章：上传七牛云 uploadPath:{}", uploadPath);
            String result = storageClient.upload(uploadPath, file);
            LOGGER.info("医生签名章：上传七牛云 result:{}", result);
        } catch (Exception e) {
            LOGGER.error("医生签名章：上传七牛云异常 uploadPath:{}", uploadPath, e);
        }

        boolean result = SealImageUtil.graphicsGeneration(getTitle(agencyId,doctorId), "医生：" + doctorName, filepath);
        if (!result) {
            LOGGER.warn("签章文件生成失败 doctorId:{}", doctorId);
            throw new BusinessException(ExceptionCodes.USER_DEFINED_ERROR, "签章文件生成失败");
        }
        RecomSignAcsignUtil.addUserSeal(sealCode, doctor.getIdCard(), filepath);

        doctor.setSealImage(filepath);
        doctor.setChangedAt(new Date());
        this.recomEsignDoctorDao.update(doctor);
        LOGGER.warn("医生签章文件更新成功 doctorId:{}", doctorId);
    }

    @Override
    public void updateDoctorAndRecomDrug(ModifyDoctorAgencyListSeal modifyDoctorAgencyListSeal) {
        List<RecomEsignDoctor> doctorList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(modifyDoctorAgencyListSeal.getDoctorIdList())){
            doctorList = this.recomEsignDoctorDao.findDoctorUpdateVersionDoctorIdsList(modifyDoctorAgencyListSeal.getDoctorIdList());
        }else {
            doctorList= this.recomEsignDoctorDao.findDoctorUpdateVersionList();
        }

        List<RecomEsignPharmacist> pharmacistList =new ArrayList<>();
        if (CollectionUtils.isNotEmpty(modifyDoctorAgencyListSeal.getPharmacistIdList())){
            pharmacistList = recomEsignPharmacistDao.findAllListUpdateVersionPharmacist(modifyDoctorAgencyListSeal.getPharmacistIdList());
        }else {
            pharmacistList = recomEsignPharmacistDao.findAllUpdateVersionPharmacist();
        }

        if (!CollectionUtils.isEmpty(doctorList)) {
            //医生列表全部更新
            updateModifyDoctor(doctorList);
        }

        if (!CollectionUtils.isEmpty(pharmacistList)) {
            //药师列表更新
            updateModifyPharmacist(pharmacistList);
        }
    }

    private void updateModifyDoctor(List<RecomEsignDoctor> doctorList) {
        //分页操作
        int pageSize = updateSize.intValue();
        int pageCount = doctorList.size() / pageSize + 1;
        LOGGER.info("更新医生签章列表pageSize:{} pageCount:{}", pageSize, pageCount);
        for (int t = 0; t < pageCount; t++) {
            try {
                int start = t * pageSize;
                int end = Math.min(doctorList.size(), (t + 1) * pageSize);
                List<RecomEsignDoctor> list = doctorList.subList(start, end);
                if (CollectionUtils.isEmpty(list)) {
                    LOGGER.info("更新医生签章列表为空");
                    return;
                }
                List<DoctorVO> doctorVOS = doctorFacadePlus.selectByDoctorIdList(list.stream().map(RecomEsignDoctor::getDoctorId).collect(Collectors.toList()));
                Map<Long, String> ucDoctorIdsMap = doctorVOS.stream().collect(Collectors.toMap(DoctorVO::getId, DoctorVO::getName));
                List<RecomEsignDoctor> updateModify = new ArrayList<>();
                list.forEach(i -> {
                    //查询所有agencyId为2的医生及姓名
                    DrRecordRelation drRecordRelation = iCmsRecordAgencyDao.selectRecordAgencyByDoctorId(i.getDoctorId());
                    if (Objects.nonNull(drRecordRelation) && Objects.equals(drRecordRelation.getAgencyId(), AgencyNewContant.TONGLU_AGENCY)) {
                        if (Objects.nonNull(ucDoctorIdsMap.get(i.getDoctorId()))) {
                            i.setName(ucDoctorIdsMap.get(i.getDoctorId()));
                            updateModify.add(i);
                        }
                    }
                });

                LOGGER.info("更新医生签章列表updateModify：{}", updateModify);
                if (CollectionUtils.isNotEmpty(updateModify)) {
                    updateModify.forEach(i -> {
                        try {
                            modifyDrSeal(i.getDoctorId(), AgencyNewContant.TONGLU_AGENCY, i.getName());
                        } catch (IOException e) {
                            LOGGER.error("更新医生签章列表失败i：{} e:{}", i, e);
                            e.printStackTrace();
                        }
                        i.setUpdateVersion(1);
                        this.recomEsignDoctorDao.update(i);
                    });
                }

            } catch (Exception e) {
                LOGGER.error("更新医生签章列表失败：{}", e);
            }
        }
        LOGGER.info("更新医生签章列表完成");

    }

    private void updateModifyPharmacist(List<RecomEsignPharmacist> pharmacistList) {
        //分页操作
        int pageSize = updateSize.intValue();
        int pageCount = pharmacistList.size() / pageSize + 1;
        LOGGER.info("更新药师签章列表pageSize:{} pageCount:{}", pageSize, pageCount);
        for (int t = 0; t < pageCount; t++) {
            try {
                int start = t * pageSize;
                int end = Math.min(pharmacistList.size(), (t + 1) * pageSize);
                List<RecomEsignPharmacist> list = pharmacistList.subList(start, end);
                if (CollectionUtils.isEmpty(list)) {
                    LOGGER.info("更新药师签章列表为空");
                    return;
                }

                List<RecomEsignPharmacist> updateModify = new ArrayList<>();
                list.forEach(i -> {
                    //查询所有agencyId为2的医师及姓名
                    if (Objects.equals(i.getAgencyId(), AgencyNewContant.TONGLU_AGENCY)) {
                        updateModify.add(i);
                    }
                });

                LOGGER.info("更新药师签章列表updateModify：{}", updateModify);
                if (CollectionUtils.isNotEmpty(updateModify)) {
                    updateModify.forEach(i -> {
                        try {
                            drPtRecomService.modifyDrSeal(i.getPharmacistId(), i.getAgencyId(), i.getName());
                        } catch (IOException e) {
                            LOGGER.error("更新药师签章列表失败i：{} e:{}", i, e);
                            e.printStackTrace();
                        }
                        i.setUpdateVersion(1);
                        recomEsignPharmacistDao.update(i);
                    });
                }
            } catch (Exception e) {
                LOGGER.error("更新药师签章列表失败：{}", e);
            }
        }
        LOGGER.info("更新药师签章列表完成");
    }

    @Override
    public void addPhSeal(Long pharmacistId,Integer agencyId) throws BusinessException, IOException {
        RecomEsignPharmacist pharmacist = this.recomEsignPharmacistDao.findByPharmacistId(pharmacistId);
        if (pharmacist == null) {
            LOGGER.warn("药师ID未同步到爱签 pharmacistId:{}", pharmacistId);
            throw new BusinessException(ExceptionCodes.ESIGN_USER_SYNC_FAILED);
        }
        String sn = DateUtil.formatDate(new Date(), "yyMMddHHmmss");
        String sealCode = SIGN_FILENAME_PRE + USER_TYPE_PH + "_" + pharmacist.getId() + "_" + sn;
        String filepath = SEAL_PATH_PRE_PH + pharmacist.getPharmacistId() + ".png";
        boolean result = SealImageUtil.graphicsGeneration(getTitle(agencyId,null), "药师：" + pharmacist.getName(), filepath);
        if (!result) {
            LOGGER.warn("签章文件生成失败 pharmacistId:{}", pharmacistId);
            throw new BusinessException(ExceptionCodes.USER_DEFINED_ERROR, "签章文件生成失败");
        }
        RecomSignAcsignUtil.addUserSeal(sealCode, pharmacist.getIdCard(), filepath);

        LOGGER.warn("药师签章文件更新成功 pharmacistId:{}", pharmacistId);
    }

    @Override
    public void modifyDoctorAgencySeal(ModifyDoctorAgencySeal modifyDoctorAgencySeal) {
        List<Long> doctorIdList = modifyDoctorAgencySeal.getDoctorIdList();
        Integer agencyId = modifyDoctorAgencySeal.getAgencyId();
        doctorIdList.forEach(d->{
            try {
                addDrSeal(d,agencyId);
            } catch (BusinessException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public List<Long> getNewDoctorIdListByLocalDate(LocalDate localDate) {
        Date startDate = DateTimeUtil.getLocalDateDayStartConvertToDate(localDate);
        Date endDate = DateTimeUtil.getLocalDateDayEndConvertToDate(localDate);
        List<Long> list = new ArrayList<>();
        List<RecomEsignDoctor> recomEsignDoctorList = recomEsignDoctorDao.findByStartAndEndDate(startDate, endDate);
        if (CollUtil.isNotEmpty(recomEsignDoctorList)) {
            list = recomEsignDoctorList.stream().map(RecomEsignDoctor::getDoctorId).collect(Collectors.toList());
        }
        return list;
    }

    @Override
    public void handleOrgSign(MedicationRecom recom, String filePath) {
        if (AgencyContant.HAINAN_AGENCY.equals(recom.getAgencyId())) {
            // 生成合同号, 预签署, 无感知签署
            String contractNo = this.getOrgSignContractNo(recom.getDoctorId(), recom.getId());
            LOGGER.info("调用爱签盖公司章 先上传合同文件再无感知签署 contractNo:{}, filePath={}",contractNo, filePath);
             RecomSignAcsignUtil.createContract(contractNo, 3, STATIC_BASE_PATH + filePath, null, SIGN_RESULT_NOTIFY_URL);
//            RecomSignAcsignUtil.createContract(contractNo, 3, STATIC_BASE_PATH + filePath, null, null);

            RecomSignAcsignUtil.addSignerNew(HAINAN_ENTERPRISE_ACCOUNT, RecomSignAcsignUtil.SIGN_MODE_MOBILE, contractNo, 2, RecomSignAcsignUtil.USER_TYPE_ORG);
        }
    }

    /**
     * 生成静态图章PDF(无电子签名功能，仅供演示使用)
     *
     * @param recomId
     * @param userId
     * @param userType
     *
     * @throws IOException
     * @throws DocumentException
     */
    private String addStaticSeal(Long recomId, Long userId, String userType) throws IOException, DocumentException {

        // 查询处方原始PDF存储路径
        Integer type = USER_TYPE_DR.equals(userType) ? RecommPrescription.TYPE_UNSIGN : RecommPrescription.TYPE_DOCTOR_SIGN;
        RecommPrescription recommPrescription = recomCreaterService.getByRecomIdAndType(recomId, type);
        if (recommPrescription == null) {
            LOGGER.warn("生成处方静态签章文件失败，处方ID不存在 recomId:{}", recomId);
            return null;
        }
        String filePath = RES_BASE_PATH + recommPrescription.getPrescriptionPhotoUrl();
        // 如果是药师PDF则使用重命名后的PDF

        PdfReader pdfReader = new PdfReader(filePath);
        String outpath = filePath.substring(0, filePath.lastIndexOf(".")) + "_T.pdf";
        PdfStamper stamper = new PdfStamper(pdfReader, new FileOutputStream(outpath));
        PdfContentByte over = stamper.getOverContent(1);

        Image seal;
        if (USER_TYPE_DR.equals(userType)) {
            seal = Image.getInstance(SEAL_PATH_PRE_DR + userId + ".png");
            seal.setAbsolutePosition(425, 105);
        } else {
            seal = Image.getInstance(SEAL_PATH_PRE_PH + userId + ".png");
            seal.setAbsolutePosition(135, 40);
        }
        seal.scaleToFit(120, 120);
        over.addImage(seal);

        stamper.close();
        pdfReader.close();

        LOGGER.info("演示用PDF处方生成完成 outpath:{}", outpath);
        return outpath;
    }

    /**
     * 药师/医生签章医院
     * @param agencyId
     * @return
     */
    private String getTitle(Integer agencyId,Long doctorId){
        // 2024-03-14 医生时 不用传进来的参数  直接取医生互联网医院信息
        // if(doctorId != null && agencyId == null){
        if(doctorId != null){
            //查询医生备案医院
            DrRecordRelation drRecordRelation = iCmsRecordAgencyDao.selectRecordAgencyByDoctorId(doctorId);
            if(drRecordRelation != null){
                agencyId = drRecordRelation.getAgencyId();
            }
        }
        if(agencyId==null){
            agencyId = AgencyNewContant.TONGLU_AGENCY;
        }
        String title = AgencyNewContant.getTongLuAgencyName(null);
        if(AgencyNewContant.HAINAN_AGENCY.equals(agencyId)){
            title = AgencyNewContant.getHainanAgencyName(null);
        }
        return title + TITLE_SUFFIX;
    }
}
