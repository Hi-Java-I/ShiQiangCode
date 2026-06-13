package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.DoctorCareerTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.user.api.UcLaborRelationsFacade;
import com.naiterui.ehp.bp.bo.doctor.RecordParamAuditBO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Hospital;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dao.IDoctorDao;
import com.naiterui.ehp.bs.doctor.dao.IHospitalDao;
import com.naiterui.ehp.bs.doctor.dao.user.ILicenceDao;
import com.naiterui.ehp.bs.doctor.domain.RecordUserInfo;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.service.IAuditService;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.utils.RedisUtils;
import com.naiterui.ehp.bs.doctor.utils.SealImageUtil;
import com.naiterui.ehp.bs.doctor.vo.record.RecordInfoVO;
import com.naiterui.ehp.bs.doctor.vo.record.ReocrdUserBaseInfoVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author guoyongxiang
 * @date 2020/2/20 17:03
 * @since 1.0.0
 */
@Service
public class RecordInfoDoctorServiceImpl extends AbstractRecordInfoServiceImpl {

    private static final Logger LOGGER = LoggerFactory.getLogger(RecordInfoDoctorServiceImpl.class);

    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IHospitalDao hospitalDao;
    @Autowired
    private ILicenceDao licenceDao;
    @Value("/${file.base.prefix}")
    private String fileBasePrefix;
    @Autowired
    private IAuditService auditService;
    /**
     * 签名印章图片路径前缀
     */
    @Value("/${file.base.prefix}/recommend/images/seal/")
    public String sealPathPre ;

    @Autowired
    private UcLaborRelationsFacade ucLaborRelationsFacade;

    public void updateCallbackAfter(RecordUserInfo userInfo) throws BusinessException {
        Long doctorId = userInfo.getUserId();
        //备案平台审核状态 我司通过
        boolean isAgreeRecord = RedisUtils.existsKey(PropertyValueConstants.DOCTOR_AGREE_RECORD + doctorId);
        if(RecordUserInfo.STATUS_PASS.equals(userInfo.getStatus())){
            //删除同意备案标识
            RedisUtils.delete(PropertyValueConstants.DOCTOR_AGREE_RECORD + doctorId);
            LOGGER.info("监管平台，医生备案成功 doctorId:{}", userInfo.getUserId());
            Doctor doctor = doctorMapper.selectById(doctorId);
//            Doctor doctor = doctorDao.get(doctorId);
            if(doctor == null){
                LOGGER.warn("医生ID不存在 doctorId:{}", doctorId);
                throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
            }

            // 兼容已通过审核医生被挂起后，重新通过审核，不变更医生备案状态(除了我司同意备案)
            if(Doctor.RECORD_STATUS_SUCCESS == doctor.getRecordStatus() && !isAgreeRecord){
                return;
            }

            RecordParamAuditBO auditBO = new RecordParamAuditBO();
            auditBO.setStatus(Doctor.RECORD_STATUS_SUCCESS);
            auditBO.setDoctorId(doctorId);
            auditService.saveRecordInfo("海南监管备案平台", auditBO,isAgreeRecord);
        } else if(RecordUserInfo.STATUS_HANG.equals(userInfo.getStatus())){
            LOGGER.info("监管平台，医生备案挂起 doctorId:{}, recordStatus:{}", userInfo.getUserId(), userInfo.getStatus());
        } else {
            LOGGER.info("监管平台，医生备案失败 doctorId:{}, recordStatus:{}", userInfo.getUserId(), userInfo.getStatus());
        }
    }

    /**
     * 更新基础信息
     * @param operator
     * @return
     * @throws BusinessException
     */
    @Override
    protected String updateBaseInfo(RecordInfoVO recordInfoVO, String operator) throws BusinessException {
        ReocrdUserBaseInfoVO baseInfoVO = recordInfoVO.getUserBaseInfo();
        Doctor doctor = doctorMapper.selectById(baseInfoVO.getUserId());
//        Doctor doctor = doctorDao.get(baseInfoVO.getUserId());
        if(doctor == null){
            LOGGER.warn("医生ID不存在 doctorId:{}", baseInfoVO.getUserId());
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        if(StringUtils.isNotBlank(baseInfoVO.getName())){
            doctor.setName(baseInfoVO.getName());
        }
        if(StringUtils.isNotBlank(baseInfoVO.getPhone())){
            doctor.setPhone(baseInfoVO.getPhone());
        }
        if (baseInfoVO.getTitleId() != null) {
            //临时职称
            if (recordInfoVO.getUserBaseInfo().getTitleId() / 10 != 0 && recordInfoVO.getUserBaseInfo().getCareerType().equals(DoctorCareerTypeEnum.DOCTOR.getValue())) {
                doctor.setTitleId(recordInfoVO.getUserBaseInfo().getTitleId() / 10);
                doctor.setTitleTemporary(YesNoEnum.YES.getValue());
            } else {
                doctor.setTitleId(baseInfoVO.getTitleId());
                doctor.setTitleTemporary(YesNoEnum.NO.getValue());
            }
        }
        if(StringUtils.isNotBlank(baseInfoVO.getHeadUrl())){
            // 更新用户头像
            doctor.setHeadUrl(baseInfoVO.getHeadUrl());
        }
        if (Objects.nonNull(baseInfoVO.getDoctorType())) {
            doctor.setDoctorType(baseInfoVO.getDoctorType());
            //C类医生更新为劳务
//            if (Objects.equals(baseInfoVO.getDoctorType(), Doctor.DOCTOR_TYPE_C)){
//                try {
//                    LOGGER.warn("调用用户中心更新为劳务，doctorId:{}", doctor.getId());
//                    ucLaborRelationsFacade.saveOrUpdateLaborRelations(LaborRelationsDTO.builder().ucUserId(doctor.getUcUserId()).laborStatus(LaborRelationEnum.LABOR.getValue()).build());
//                } catch (Exception e) {
//                    LOGGER.error("调用用户中心更新医生劳务状态error，doctorId:{}", doctor.getId(), e);
//                }
//            }
        }

        if (ObjectUtil.isNotNull(baseInfoVO.getPracType())) {
            doctor.setPracType(baseInfoVO.getPracType());
        }
        // 更新电子签名签章照
        String path = this.generationSealImg(doctor.getId(), doctor.getName());
        path = path.replaceAll(fileBasePrefix, "");
        doctor.setSealImage(path);

        if(baseInfoVO.getHopitalId() != null){
            // 查询医院
            Hospital hospital = hospitalDao.getHospitalById(baseInfoVO.getHopitalId());
            if(hospital == null){
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "医院ID不存在");
            }
            doctor.setHospitalId(hospital.getId());
            doctor.sethospitalName(hospital.getName());
        }
        doctorMapper.updateById(doctor);
        //暂存
        boolean isTemSave = recordInfoVO.getAction().equals(0);

//        if (Objects.equals(baseInfoVO.getSubType(), Licence.SUB_TYPE_HONG_KONG_MACAO_TAIWAN)){
//            try {
//                //港澳台医生更新为劳务
//                LOGGER.warn("调用用户中心更新为劳务，doctorId:{}", doctor.getId());
//                ucLaborRelationsFacade.saveOrUpdateLaborRelations(LaborRelationsDTO.builder().ucUserId(doctor.getUcUserId()).laborStatus(LaborRelationEnum.LABOR.getValue()).build());
//            } catch (Exception e) {
//                LOGGER.error("调用用户中心更新医生劳务状态error，doctorId:{}", doctor.getId(), e);
//            }
//        }

        // 身份证
        if(StringUtils.isNotBlank(baseInfoVO.getIdCardNum()) || (baseInfoVO.getIdCardNum() != null && baseInfoVO.getIdCardUrls().size() > 0)){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_IDCARD, baseInfoVO.getSubType(), baseInfoVO.getIdCardNum(),
                    baseInfoVO.getIdCardUrls(), operator,isTemSave, true);
        }else if(isTemSave){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_IDCARD, baseInfoVO.getSubType(), baseInfoVO.getIdCardNum(),
                    baseInfoVO.getIdCardUrls(), operator,isTemSave, true);
        }

        // 执业证
        if(StringUtils.isNotBlank(baseInfoVO.getPracNum()) || (baseInfoVO.getPracUrls() != null && baseInfoVO.getPracUrls().size() > 0)){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_MEDICAL, null, baseInfoVO.getPracNum(),
                    baseInfoVO.getPracUrls(), operator,isTemSave, false);
        }else if(isTemSave){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_MEDICAL, null, baseInfoVO.getPracNum(),
                    baseInfoVO.getPracUrls(), operator,isTemSave, false);
        }

        // 资格证
        if(StringUtils.isNotBlank(baseInfoVO.getCertNum()) || (baseInfoVO.getCertUrls() != null && baseInfoVO.getCertUrls().size() > 0)){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, null, baseInfoVO.getCertNum(),
                    baseInfoVO.getCertUrls(), operator,isTemSave, false);
        }else if(isTemSave){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, null, baseInfoVO.getCertNum(),
                    baseInfoVO.getCertUrls(), operator,isTemSave, false);
        }


        //工作证
        if(CollectionUtils.isNotEmpty(baseInfoVO.getEmCardUrls())){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_EMCARD, null,null,
                    baseInfoVO.getEmCardUrls(), operator,isTemSave, false);
        }else if(isTemSave){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_EMCARD, null,null,
                    baseInfoVO.getEmCardUrls(), operator,isTemSave, false);
        }

        //职称证
        if(CollectionUtils.isNotEmpty(baseInfoVO.getTitleCertificateUrls())){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_TITLECERTIFICATE, null,null,
                    baseInfoVO.getTitleCertificateUrls(), operator,isTemSave, false);
        }else if(isTemSave){
            this.updateDoctorLicence(baseInfoVO.getUserId(), Licence.DOCTOR_LICENCE_TYPE_TITLECERTIFICATE, null,null,
                    baseInfoVO.getTitleCertificateUrls(), operator,isTemSave, false);
        }

        return this.getUserCode(doctor.getId(), RecordUserInfo.USER_TYPE_DR);
    }

	private void updateDoctorLicence(Long doctorId, Integer type, Integer subType, String number, List<String> urls, String operator,
	        boolean isTemSave, boolean required) throws BusinessException {
		Licence licence = licenceDao.getLicenceByType(doctorId, type);
		//工作证、职称证、为空时插入
		if (licence == null &&  (type == Licence.DOCTOR_LICENCE_TYPE_EMCARD || type == Licence.DOCTOR_LICENCE_TYPE_TITLECERTIFICATE)){
            if (urls != null && urls.size() > 0) {
                licence = new Licence();
                licence.setUrl(String.join(",", urls));
                licence.setDoctorId(doctorId);
                licence.setType(type);
                licence.setCreatedAt(new Date());
                licence.setChangedAt(new Date());
                licence.setCreatedBy(operator);
                licence.setChangedBy(operator);
                licenceDao.save(licence);
                return;
            }
        }
		if (licence == null) {
			if (required) {
				throw new BusinessException(ExceptionCodes.PRESCRIPTION_DOCTOR_NOT_RECORD_APPLY_ERROR);
			} else {
				//NOTE: 医师执业证，资格证改为可选上传
				return;
			}
		}
		if (StringUtils.isNotBlank(number)) {
			licence.setNumber(number);
		} else if (isTemSave) {
			licence.setNumber(null);
		}
		if (urls != null && urls.size() > 0) {
			licence.setUrl(String.join(",", urls));
		} else if (isTemSave) {
			licence.setUrl(null);
		}
		licence.setChangedAt(new Date());
		licence.setChangedBy(operator);
		if (Objects.nonNull(subType)){
            licence.setSubType(subType);
        }
		licenceDao.update(licence);
	}

    private String generationSealImg(Long doctorId, String doctorName) throws BusinessException {
        String filepath = sealPathPre + "dr/" + doctorId + ".png";
        boolean result = false;
        try {
            result = SealImageUtil.graphicsGeneration(HOSPITAL_NAME + TITLE_SUFFIX, "医生：" + doctorName,
                    filepath);
        } catch (IOException e) {
            LOGGER.error("生成签章图片异常 doctorId:{}", doctorId, e);
            throw new BusinessException(ExceptionCodes.FAILED, "生成签章图片异常");
        }

        if (!result) {
            LOGGER.warn("签章文件生成失败 doctorId:{}", doctorId);
            throw new BusinessException(ExceptionCodes.FAILED, "签章文件生成失败");
        }
        return filepath;
    }
}
