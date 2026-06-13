package com.naiterui.ehp.bs.recommend.service.impl;

import cn.strong.storage.client.StorageClient;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomDetailBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomPaBO;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignDoctor;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignPharmacist;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomEsignPharmacistDao;
import com.naiterui.ehp.bs.recommend.dto.LatestPrescriptionDoctorDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mapper.ICmsRecordAgencyDao;
import com.naiterui.ehp.bs.recommend.service.IDrPtRecomService;
import com.naiterui.ehp.bs.recommend.service.IRecomService;
import com.naiterui.ehp.bs.recommend.util.RecomSignAcsignUtil;
import com.naiterui.ehp.bs.recommend.util.SealImageUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author guoyongxiang
 * @date 2019-06-28 15:04
 * @since 1.0.0
 */
@Service
public class DrPtRecomServiceImpl implements IDrPtRecomService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ESignAcSignServiceImpl.class);
    /**
     * 签名印章图片路径前缀
     */
    private static final String SEAL_PATH_PRE = ConfigUtil.getString("esign.seal.path");
    private static final String SEAL_PATH_PRE_PH = SEAL_PATH_PRE + "ph/";
    private static final String BATH_PATH = ConfigUtil.getString("sys.static.resources.base.path");

    // ODC处方图片路径前缀
    private static final String TITLE_SUFFIX = "专用章";

    /**
     * 签名文件前缀
     */
    private static final String SIGN_FILENAME_PRE = ConfigUtil.getString("esign.sign.filename.pre");

    /**
     * 处方文件编号用户类型-药师
     */
    private static final String USER_TYPE_PH = "1";
    @Autowired
    private IRecomService recomService;
    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;
    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Autowired
    private IRecomEsignPharmacistDao recomEsignPharmacistDao;
    @Autowired
    private ICmsRecordAgencyDao iCmsRecordAgencyDao;
    @Autowired
    private StorageClient storageClient;

    @Override
    public List<MedicationRecomDetailBO> getRecomDetails(Set<Long> recommendIds) {
        List<MedicationRecomDetail> details = medicationRecomDetailDao.getDetailsByRecomIds(recommendIds);
        List<MedicationRecomDetailBO> detailBOList = new ArrayList<>();
        BeanUtil.copyList(details, detailBOList, MedicationRecomDetailBO.class);
        return detailBOList;
    }

    @Override
    public List<MedicationRecomBO> getSpecifydayRecom(Integer recomStatus, Date start, Date end) {
        return this.recomService.getSpecifydayRecom(recomStatus, start, end);
    }

    @Override
    public PageVO<MedicationRecomPaBO> getRecomDrugList(Long patientId, Long doctorId, Long consultId, int page, int num) {
        return this.recomService.getRecomDrugList(patientId, doctorId, consultId, page, num);
    }

    @Override
    public boolean getIfExistRecomByPatientId(Long patientId, Long doctorId) {
        return this.recomService.patientIfExistRecom(patientId, doctorId);
    }

    @Override
    public LatestPrescriptionDoctorDTO getLatestPrescriptionDoctor(Long ucPatientId) {
        return this.recomService.getLatestPrescriptionDoctor(ucPatientId);
    }

    @Override
    public void modifyDrSeal(Long pharmacistId, Integer agencyId, String pharmacistName) throws BusinessException, IOException {
        RecomEsignPharmacist pharmacist = this.recomEsignPharmacistDao.findByPharmacistId(pharmacistId);
        if (pharmacist == null) {
            LOGGER.warn("药师ID未同步到爱签 pharmacistId:{}", pharmacistId);
            throw new BusinessException(ExceptionCodes.ESIGN_USER_SYNC_FAILED);
        }
        pharmacist.setName(pharmacistName);
        String filepath = SEAL_PATH_PRE_PH + pharmacistId + ".png";
        File file = SealImageUtil.graphicsGeneration2(getTitle(pharmacist.getAgencyId(), null), "药师：" + pharmacist.getName(), filepath);
        String sn = DateUtil.formatDate(new Date(), "yyMMddHHmmss");
        String sealCode = SIGN_FILENAME_PRE + USER_TYPE_PH + "_" + pharmacist.getId() + "_" + sn;
        // 将文件上传到七牛云,上传路径首字符不能是/
        String uploadPath = filepath.replace(BATH_PATH + "/", "");
        try {
            LOGGER.info("药师签名章：上传七牛云 uploadPath:{}, filepath={}", uploadPath, filepath);
            String result = storageClient.upload(uploadPath, file);
            LOGGER.info("药师签名章：上传七牛云 result:{}, filepath={}", result, filepath);
        } catch (Exception e) {
            LOGGER.error("药师签名章：上传七牛云异常 uploadPath:{}", uploadPath, e);
        }
        boolean result = SealImageUtil.graphicsGeneration(getTitle(agencyId,null), "药师：" + pharmacist.getName(), filepath);
        if (!result) {
            LOGGER.warn("药师签名章文件生成失败 pharmacistId:{}", pharmacistId);
            throw new BusinessException(ExceptionCodes.USER_DEFINED_ERROR, "签章文件生成失败");
        }
        RecomSignAcsignUtil.addUserSeal(sealCode, pharmacist.getIdCard(), filepath);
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
