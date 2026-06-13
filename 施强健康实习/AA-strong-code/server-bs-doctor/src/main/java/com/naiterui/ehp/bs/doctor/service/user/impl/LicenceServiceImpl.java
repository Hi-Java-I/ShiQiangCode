package com.naiterui.ehp.bs.doctor.service.user.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.storage.client.StorageClient;
import com.drstrong.health.common.constant.StagingSourceConstant;
import com.drstrong.health.common.enums.AuthDataStatusEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.doctor.constants.FileUrlRoleConstants;
import com.naiterui.ehp.bs.doctor.dao.IDoctorDao;
import com.naiterui.ehp.bs.doctor.dao.user.ILicenceDao;
import com.naiterui.ehp.bs.doctor.domain.UserInformationStaging;
import com.naiterui.ehp.bs.doctor.enums.StagingStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.UserTypeEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.UserInformationStagingMapper;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IDrLicenceService;
import com.naiterui.ehp.bs.doctor.service.user.ILicenceService;
import com.naiterui.ehp.bs.doctor.utils.AttchmentHandle;
import com.naiterui.ehp.bs.doctor.utils.CompareUtil;
import com.naiterui.ehp.bs.doctor.utils.FileNameUtils;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.doctor.vo.*;
import com.naiterui.ehp.bs.doctor.vo.licence.LicenceVOFactory;
import com.naiterui.ehp.bs.doctor.vo.record.AuditRecordStagingVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

import static com.naiterui.ehp.bp.domain.Licence.*;

@Service
public class LicenceServiceImpl implements ILicenceService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LicenceServiceImpl.class);

    @Autowired
    private ILicenceDao licenceDao;

    @Autowired
    private IDoctorDao doctorDao;

    @Autowired
    private DoctorMapper doctorMapper;

    /**
     * 处理系统中的文件上传和下载的公共服务类
     */
    @Autowired
    private AttchmentHandle attchmentHandle;

    @Autowired
    private StorageClient storageClient;

    @Value("${strong.storage.upload.oldServer}")
    private boolean upload2OldServer;

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private CompareUtil compareUtil;

    @Autowired
    private UserInformationStagingMapper userInformationStagingMapper;

    @Autowired
    private IDrLicenceService drLicenceService;

    /**
     * 根据资质类型获取医生资质信息
     *
     * @param doctorId 医生ID
     * @param types    多个资质类型
     *
     * @return 组装好的资质信息
     */
    @Override
    public Map<Integer, LicenceVO> getLicencesByType(long doctorId, Integer... types) {
        Map<Integer, Licence> licenceMap = licenceDao.getLicenceByDoctorId(doctorId, types);
        Map<Integer, LicenceVO> licenceVOMap = new HashMap<>();
        for (Integer type : types) {
            Licence licence = licenceMap.get(type);
            LicenceVO licenceVO = LicenceVOFactory.createFromLicence(licence);
            licenceVOMap.put(type, licenceVO);
        }
        return licenceVOMap;
    }

    @Override
    public IdCardVO getIdCardByDoctor(long doctorId) {
        Integer type = Licence.DOCTOR_LICENCE_TYPE_IDCARD;
        Map<Integer, LicenceVO> vos = getLicencesByType(doctorId, type);
        IdCardVO idCardVO = null;
        if (vos.get(type) instanceof IdCardVO) {
            idCardVO = (IdCardVO) vos.get(type);
        }
        return idCardVO;
    }

    /**
     * 获取身份证，CA凭证生成专用
     * ！！！该方法返回的身份证图片非可访问地址！！！
     *
     * @param doctorId
     *
     * @return
     *
     * @Author Amber
     * @Date 2017年8月15日
     * @see ILicenceService#getIdCardLicence(long)
     * @since 1.0.0
     */
    @Override
    @Transactional
    public IdCardVO getIdCardLicence(long doctorId) {
        // 写库查询，避免备案通过时由于读写库同步导致读不到数据
        Licence licence = licenceDao.getLicenceByType(doctorId, Licence.DOCTOR_LICENCE_TYPE_IDCARD);
        IdCardVO idCardVO = new IdCardVO();
        if (licence != null) {
            BeanUtil.copyPropertiesIgnoreNull(licence, idCardVO, "urls");
            List<String> urls = Lists.newArrayList();
            String url = licence.getUrl();
            if (StringUtils.isNoneBlank(url)) {
                String[] urlArray = url.split(",");
                for (String u : urlArray) {
                    urls.add(ConfigUtil.getString("baseUpload") + u);
                }
            }
            idCardVO.setUrls(urls);
        }
        return idCardVO;
    }

    @Override
    public Map<Integer, Licence> selectLicencesByType(long doctorId, Integer... types) {
        return this.findLicencesByType(doctorId, types);
    }

    /**
     * 通过医生ID和类型返回资质信息
     *
     * @param doctorId 医生ID
     * @param types    资质类型
     *
     * @return 如果没有查询到，那么就返回空，如果查询到，那么删除文件，同时返回
     */
    private Map<Integer, Licence> findLicencesByType(long doctorId, Integer... types) {
        Map<Integer, Licence> integerLicenceMap = Maps.newHashMap();

        Map<Integer, Licence> licenceByDoctorId = licenceDao.getLicenceByDoctorId(doctorId, types);

        for (Integer type : types) {
            // 如果不存在KEY，那么就增加KEY
            if (!licenceByDoctorId.containsKey(type)) {
                licenceByDoctorId.put(type, new Licence(doctorId, type));
            }
            Licence licence = licenceByDoctorId.get(type);
            Integer typeState = licence.getType();
            // 图片地址
            String paths = licence.getUrl();
            if (StringUtils.isNotEmpty(paths)) {
                licence.setChangedAt(new Date());
                licence.setChangedBy("system");
            }
            integerLicenceMap.put(typeState, licence);
        }
        return integerLicenceMap;
    }

    /**
     * 通过医生ID和类型上传医生资质
     *
     * @param doctorId      医生ID
     * @param type          资质类型
     * @param multipartFile 资质文件
     * @param compress      是否压缩，默认不压缩
     *
     * @return 保存后的地址
     *
     * @throws BusinessException 文件上传失败
     */
    private String saveOneFile(long doctorId, int type, MultipartFile multipartFile, boolean compress) throws BusinessException {

        LOGGER.info("saveOneFile：doctorId={}，type={},multipartFile={},compress={}", doctorId, type, multipartFile, compress);
        if (multipartFile == null) {
            return "";
        }
        String databaseFilePath = "";
        String fileName = "";
        if (upload2OldServer) {
            databaseFilePath = attchmentHandle.upload(TYPE_TO_ATTCHMENT_TYPE.get(type), multipartFile, compress, doctorId + "");
            if (StringUtils.isEmpty(databaseFilePath)) {
                return "";
            }
            fileName = FileNameUtils.getFileNameFormUrlStr(databaseFilePath);
        }else {
            fileName = FileNameUtils.generateName(multipartFile);
        }
        /**
         * 七牛的上传路径和数据库中保存的路径不一致
         * 七牛：doctor/images/photo/{医生id}/{文件名}
         * 数据库：/photo/{医生id}/{文件名}
         */
        String uploadPath = "";
        switch (type){
            case Licence.DOCTOR_LICENCE_TYPE_AVATAR:
                uploadPath = String.format(FileUrlRoleConstants.DOCTOR_PHOTO, doctorId, fileName);
                break;
            case Licence.DOCTOR_LICENCE_TYPE_EMCARD:
                uploadPath = String.format(FileUrlRoleConstants.DOCTOR_EMCARD, doctorId, fileName);
                break;
            case Licence.DOCTOR_LICENCE_TYPE_MEDICAL:
                uploadPath = String.format(FileUrlRoleConstants.DOCTOR_VOCATECER, doctorId, fileName);
                break;
            case Licence.DOCTOR_LICENCE_TYPE_IDCARD:
                uploadPath = String.format(FileUrlRoleConstants.DOCTOR_IDCARD, doctorId, fileName);
                break;
            case Licence.DOCTOR_LICENCE_TYPE_TITLECERTIFICATE:
                uploadPath = String.format(FileUrlRoleConstants.DOCTOR_TITLECERTIFICATE, doctorId, fileName);
                break;
            case Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE:
                uploadPath = String.format(FileUrlRoleConstants.DOCTOR_CERTIFICATELICENCE, doctorId, fileName);
                break;
            default:
                break;
        }
        LOGGER.info("doctorData: start upload to qiniu, uri:{}", uploadPath);
        try {
            storageClient.upload(uploadPath, multipartFile.getInputStream());
        } catch (Exception e) {
            LOGGER.error("doctorData: upload to qiniu failed, uri:{}", uploadPath, e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        LOGGER.info("doctorData: upload to qiniu success, uri:{}", uploadPath);

        databaseFilePath = uploadPath.replace(FileUrlRoleConstants.DOCTOR_COMMON, "");
        return databaseFilePath;
    }

    /**
     * 更新认证信息
     * LicenceServiceImpl.saveOrUpdate()
     *
     * @param licence
     *
     * @Author YongYang
     * @Date 2018年3月30日
     * @since 1.0.0
     */
    @Override
    public void saveOrUpdate(Licence licence) {
        licenceDao.saveOrUpdate(licence);
    }

    @Override
    public Licence getLicenceByType(Long doctorId, Integer type) {
        return licenceDao.getLicenceByType(doctorId, type);
    }

    @Override
    public Boolean updateAuth(LicenseParam licenseParam, Doctor doctor) throws BusinessException {

        Long doctorId = licenseParam.getDoctorId();

        Map<Integer, Licence> doctorLicence = findLicencesByType(doctorId, DOCTOR_LICENCE_TYPE_AVATAR, DOCTOR_LICENCE_TYPE_EMCARD,
                DOCTOR_LICENCE_TYPE_MEDICAL);
        Map<Integer, Licence> doctorLicences = new HashMap<>(doctorLicence);
        // 保存头像
        MultipartFile avatar = licenseParam.getAvatar();
        Licence avatarLicence = new Licence();
        if (avatar != null) {
            BeanUtil.copyProperties(doctorLicences.get(DOCTOR_LICENCE_TYPE_AVATAR), avatarLicence);
            String avatarPath = saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_AVATAR, avatar, false);
            avatarLicence.setUrl(avatarPath);
        }

        // 保存工作证
        MultipartFile emCard = licenseParam.getEmCard();
        Licence emcardLicence = new Licence();
        BeanUtil.copyProperties(doctorLicences.get(DOCTOR_LICENCE_TYPE_EMCARD), emcardLicence);
        String emcardPath = saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_EMCARD, emCard, false);
        if (emCard == null) {
            emcardLicence.setUrl("");
        }else {
            emcardLicence.setUrl(emcardPath);
        }
        // 医师执业证
        MultipartFile medical = licenseParam.getMedical();
        MultipartFile supplyMedical = licenseParam.getSupplyMedical();
        String number = licenseParam.getNumber();
        Licence medicalLicence = new Licence();
        BeanUtil.copyProperties(doctorLicences.get(DOCTOR_LICENCE_TYPE_MEDICAL), medicalLicence);
        String medicalUrl = medicalLicence.getUrl();
        String url = "";
        if (medical != null || StringUtils.isNotBlank(number)) {

            // 执业证图片
            if (medical != null) {
                url = saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_MEDICAL, medical, false);
            }

            // 执业证补充图片
            if (supplyMedical != null) {
                String supplyMedicalPath = saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_MEDICAL, supplyMedical, false);
                url = StringUtils.isNotBlank(url) ? Joiner.on(",").join(url, supplyMedicalPath) : supplyMedicalPath;
            }

            // 证书编号
            if (number != null) {
                medicalLicence.setNumber(number);
            }
            medicalLicence.setUrl(url);
        }
        if (medical == null){
            medicalLicence.setUrl("");
        }

        if (Doctor.AUTH_STATUS_SUCCESS == doctor.getStatus() && Doctor.RECORD_STATUS_SUCCESS == doctor.getRecordStatus()) {
            DoctorAuthVO doctorAuthVO = doctorService.getDoctorAuthByDoctorId(doctorId, false);
            DoctorAuthVO authVO = new DoctorAuthVO();
            //图片url赋值
            authVO.setAvatar(ImageUrlUtil.genFilePath(avatarLicence.getUrl()));
            if (StrUtil.isNotEmpty(emcardLicence.getUrl())) {
                authVO.setEmcard(ImageUrlUtil.genFilePath(emcardLicence.getUrl()));
            } else {
                authVO.setEmcard(StrUtil.EMPTY);
            }
            doctorAuthVO.setMedicalLicenseUrl(splitUrl(medicalUrl));
            MedicalLicenseVO license = new MedicalLicenseVO();
            authVO.setMedicalLicenseUrl(splitUrl(medicalLicence.getUrl()));
            BeanUtil.copyProperties(doctorAuthVO.getMedicalLicense(), license);
            license.setLicenseNumber(licenseParam.getNumber());
            authVO.setMedicalLicense(license);

            CompareResult compareResult = compareUtil.compareObject(authVO, doctorAuthVO, DoctorAuthVO.class);
            DoctorAuthVO data = (DoctorAuthVO) compareResult.getData();
            //空图片处理
            if (StrUtil.isEmpty(authVO.getMedicalLicenseUrl())) {
                data.getMedicalLicense().setUrls(null);
            } else {
                data.getMedicalLicense().setUrls(ListUtil.toList(authVO.getMedicalLicenseUrl().split(StrUtil.COMMA)));
            }
            if (StrUtil.isEmpty(authVO.getEmcard())) {
                data.setEmcard(null);
            }
            UserInformationStaging staging = userInformationStagingMapper.selectByUserIdAndUserTypeAndStagingStatus(doctor.getUcUserId(), UserTypeEnum.DOCTOR.getCode(), StagingSourceConstant.SOURCE_DOCTOR_AUTH, StagingStatusEnum.STAGING.getValue());
            //获取暂存中信息
            AuditRecordStagingVO auditRecordStagingVO = JSONUtil.toBean(staging.getStagingContent(), AuditRecordStagingVO.class);
            List<String> dataList = auditRecordStagingVO.getDataList();
            if (CollectionUtil.isNotEmpty(compareResult.getDataList())) {
                dataList.addAll(compareResult.getDataList());
            }
            //去重
            auditRecordStagingVO.setDataList(dataList.stream().distinct().collect(Collectors.toList()));
            auditRecordStagingVO.setDoctorAuthVO(data);
            staging.setStagingContent(JSONUtil.toJsonStr(auditRecordStagingVO));
            staging.setChangedAt(LocalDateTimeUtil.now());
            userInformationStagingMapper.updateById(staging);

            //更新资料状态
            doctor.setAuthDataStatus(AuthDataStatusEnum.TO_BE_REVIEWED.getValue());
            doctorMapper.updateById(doctor);
            //资料审核中
            return true;
        } else {
            //头像
            doctor.setHeadUrl(avatarLicence.getUrl());
            doctorMapper.updateById(doctor);
            Licence avatarLicences = doctorLicences.get(DOCTOR_LICENCE_TYPE_AVATAR);
            //解决mybatis 保存无效问题，使用老的hibernate
            BeanUtil.copyProperties(avatarLicence, avatarLicences);
            licenceDao.saveOrUpdate(avatarLicences);
            //工作证
            Licence emcardLicences = doctorLicences.get(DOCTOR_LICENCE_TYPE_EMCARD);
            BeanUtil.copyProperties(emcardLicence, emcardLicences);
            licenceDao.saveOrUpdate(emcardLicences);
            //执业证
            Licence medicalLicences = doctorLicences.get(DOCTOR_LICENCE_TYPE_MEDICAL);
            BeanUtil.copyProperties(medicalLicence, medicalLicences);
            licenceDao.saveOrUpdate(medicalLicences);
            return false;
        }
    }

    @Override
    public void updateRecord(RecordParamVO recordParam) throws BusinessException {
        Long doctorId = recordParam.getDoctorId();

        Map<Integer, Licence> doctorLicences = findLicencesByType(doctorId, DOCTOR_LICENCE_TYPE_IDCARD, DOCTOR_LICENCE_TYPE_TITLECERTIFICATE,
                DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE);

        // 身份证信息
        MultipartFile idCardUp = recordParam.getIdCardUp();
        MultipartFile idCardDown = recordParam.getIdCardDown();
        String idNumber = recordParam.getIdNumber();
        if (idCardUp != null || idCardDown != null || StringUtils.isNotBlank(idNumber)) {
            Licence idCardLicence = doctorLicences.get(DOCTOR_LICENCE_TYPE_IDCARD);

            // 身份证地址拆分
            String[] path = { "", "" };
            String url = idCardLicence.getUrl();
            if (StringUtils.isNotBlank(url) && url.contains(",")) {
                path = url.split(",");
            }

            // 保存身份证正面
            if (idCardUp != null) {
                path[0] = saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_IDCARD, idCardUp, true);
            }

            // 保存身份证反面
            if (idCardDown != null) {
                path[1] = saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_IDCARD, idCardDown, true);
            }

            // 身份证号
            if (StringUtils.isNotBlank(idNumber)) {
                idCardLicence.setNumber(idNumber);
            }

            //证据类型默认值
            if (Objects.isNull(recordParam.getIdType())){
                if(checkIdCard(idNumber)){
                    //港澳台
                    recordParam.setIdType(Licence.SUB_TYPE_HONG_KONG_MACAO_TAIWAN);
                }else {
                    //大陆
                    recordParam.setIdType(Licence.SUB_TYPE_MAINLAND);
                }
            }

            idCardLicence.setUrl(Joiner.on(",").join(path[0], path[1]));
            idCardLicence.setSubType(recordParam.getIdType());
            //新增身份证有效时间
            idCardLicence.setValidStartTime(recordParam.getIdentityCardValidStartTime());
            idCardLicence.setValidEndTime(recordParam.getIdentityCardValidEndTime());
            licenceDao.saveOrUpdate(idCardLicence);
        }

        // 保存职称证书
        MultipartFile titleCertificate = recordParam.getTitleCertificate();
        Licence titleCertificateLicence = doctorLicences.get(DOCTOR_LICENCE_TYPE_TITLECERTIFICATE);
        if (titleCertificate != null) {
            titleCertificateLicence.setUrl(saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_TITLECERTIFICATE, titleCertificate, false));
         }else {
            titleCertificateLicence.setUrl("");
        }
        licenceDao.saveOrUpdate(titleCertificateLicence);
        // 医师资格证
        MultipartFile qualification = recordParam.getQualification();
        MultipartFile supplyQualification = recordParam.getSupplyQualification();
        String quaNumber = recordParam.getQuaNumber();
        if (qualification != null || supplyQualification != null || StringUtils.isNotBlank(quaNumber)) {
            Licence certificate = doctorLicences.get(DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE);
            String url = "";

            // 资格证
            if (qualification != null) {
                url = saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, qualification, false);
            }

            // 资格证补充图片
            if (supplyQualification != null) {
                String supplyPath = saveOneFile(doctorId, DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, supplyQualification, false);
                url = StringUtils.isNotBlank(url) ? Joiner.on(",").join(url, supplyPath) : supplyPath;
            }

            if (StringUtils.isNotBlank(url)) {
                certificate.setUrl(url);
            }

            if (StringUtils.isNotBlank(quaNumber)) {
                certificate.setNumber(quaNumber);
            }
            licenceDao.saveOrUpdate(certificate);
        }

    }

    @Override
    public AuditRecordStagingVO fileCheckRecord(DrRecordInfoVO record, RecordParamVO recordParam) {
        AuditRecordStagingVO auditRecordStagingVO = new AuditRecordStagingVO();
        List<String> dataList = new ArrayList<>();
        //身份证
        if(YesNoEnum.isYes(record.getIdentityCardVerify())) {
            IdCardVO idCardVO = new IdCardVO();
            BeanUtil.copyProperties(record.getIdCard(), idCardVO);
            List<String> urls = new ArrayList<>();
            MultipartFile idCardUp = recordParam.getIdCardUp();
            MultipartFile idCardDown = recordParam.getIdCardDown();
            String idNumber = recordParam.getIdNumber();

            if (idCardUp != null) {
                urls.add(ImageUrlUtil.genFilePath((saveOneFile(recordParam.getDoctorId(), DOCTOR_LICENCE_TYPE_IDCARD, idCardUp, false))));
            }

            if (idCardDown != null) {
                urls.add(ImageUrlUtil.genFilePath(saveOneFile(recordParam.getDoctorId(), DOCTOR_LICENCE_TYPE_IDCARD, idCardDown, false)));
            }

            //资格证编号
            idCardVO.setUrls(urls);
            idCardVO.setNumber(idNumber);

            CompareResult idCardCompareResult = compareUtil.compareObject(idCardVO, record.getIdCard(), IdCardVO.class);
            record.setIdCard((IdCardVO) idCardCompareResult.getData());
            dataList.addAll(idCardCompareResult.getDataList());
            Collections.replaceAll(dataList, "urls", "idCardUrl");
            Collections.replaceAll(dataList, "number", "idCardNumber");

        }
        //医师资格证
        QualificationCertificateVO qualificationCertificate = new QualificationCertificateVO();
        BeanUtil.copyProperties(record.getQualificationCertificate(), qualificationCertificate);
        List<String> urls = new ArrayList<>();
        MultipartFile qualification = recordParam.getQualification();
        MultipartFile supplyQualification = recordParam.getSupplyQualification();
        String quaNumber = recordParam.getQuaNumber();

        // 资格证
        if (qualification != null) {
            urls.add(ImageUrlUtil.genFilePath((saveOneFile(recordParam.getDoctorId(), DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, qualification, false))));
        }

        // 资格证补充图片
        if (supplyQualification != null) {
            urls.add(ImageUrlUtil.genFilePath(saveOneFile(recordParam.getDoctorId(), DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, supplyQualification, false)));
        }

        //资格证编号
        qualificationCertificate.setUrls(urls);
        qualificationCertificate.setQuaNumber(quaNumber);

        CompareResult qualificationCompareResult = compareUtil.compareObject(qualificationCertificate, record.getQualificationCertificate(), QualificationCertificateVO.class);
        record.setQualificationCertificate((QualificationCertificateVO) qualificationCompareResult.getData());
        dataList.addAll(qualificationCompareResult.getDataList());
        Collections.replaceAll(dataList, "urls", "qualificationCertificateUrl");
        Collections.replaceAll(dataList, "quaNumber", "qualificationCertificateNumber");

        //职称证书
        MultipartFile titleCertificate = recordParam.getTitleCertificate();
        if (titleCertificate != null) {
            String newTitleCertificateUrl = ImageUrlUtil.genFilePath(saveOneFile(recordParam.getDoctorId(), DOCTOR_LICENCE_TYPE_TITLECERTIFICATE, titleCertificate, false));
            String oldPath = CharSequenceUtil.EMPTY;
            try {
                oldPath = Base64.getEncoder().encodeToString(HttpUtil.downloadBytes(record.getTitleCertificateUrl()));
            } catch (Exception e) {
                LOGGER.error("下载老图片失败, oldDownUrl:{}", record.getTitleCertificateUrl(), e);
            }
            String newPath = Base64.getEncoder().encodeToString(HttpUtil.downloadBytes(newTitleCertificateUrl));
            if (!oldPath.equals(newPath)) {
                dataList.add("titleCertificateUrl");
            }
            record.setTitleCertificateUrl(newTitleCertificateUrl);
        } else {
            if (StrUtil.isNotEmpty(record.getTitleCertificateUrl())) {
                dataList.add("titleCertificateUrl");
            }
            record.setTitleCertificateUrl(null);
        }

        auditRecordStagingVO.setRecord(record);
        auditRecordStagingVO.setDataList(dataList);
        return auditRecordStagingVO;
    }

    @Value("#{'${tax.idCardPrefix:81,82,83}'.split(',')}")
    private List<String> idCardPrefix;


    /**
     * 校验非大陆银行卡  大陆-false  非大陆-true
     * @param idCard
     * @return
     */
    private Boolean checkIdCard(String idCard){
        Boolean isMainland = Boolean.FALSE;
        for (String prefix : idCardPrefix){
            if (idCard.startsWith(prefix)){
                isMainland = true;
                break;
            }
        }
        return isMainland;
    }

    private String splitUrl(String pathUrl) {
        if (StrUtil.isNotEmpty(pathUrl)) {
            String[] urlArray = pathUrl.trim().split(StrUtil.COMMA);
            String str = StrUtil.EMPTY;
            for (int i = urlArray.length - 1; i >= 0; i--) {
                str = ImageUrlUtil.genFilePath(urlArray[i]) + StrUtil.COMMA + str;
            }
            return str;
        }
        return StrUtil.EMPTY;
    }


}
