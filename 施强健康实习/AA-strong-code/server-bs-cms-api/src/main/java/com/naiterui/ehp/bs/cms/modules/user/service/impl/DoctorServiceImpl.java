package com.naiterui.ehp.bs.cms.modules.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.ListUtils;
import cn.strong.erp.query.model.StaffVo;
import cn.strong.storage.client.StorageClient;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.StagingSourceConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AuditStatusEnum;
import com.drstrong.health.common.enums.AuditTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.mybatis.utils.DataDesensitizationUtils;
import com.drstrong.health.user.api.DoctorFacade;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.domain.DrBusinessSwitch;
import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.ehp.bs.cms.common.constants.FileUrlRoleConstants;
import com.naiterui.ehp.bs.cms.common.enums.AgencyEnum;
import com.naiterui.ehp.bs.cms.common.enums.DoctorTitleEnum;
import com.naiterui.ehp.bs.cms.common.enums.DoctorTypeEnum;
import com.naiterui.ehp.bs.cms.common.enums.EducationEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.FileNameUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.common.entity.City;
import com.naiterui.ehp.bs.cms.modules.common.entity.Department;
import com.naiterui.ehp.bs.cms.modules.common.mapper.CityMapper;
import com.naiterui.ehp.bs.cms.modules.common.mapper.DepartmentMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorInfoDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.DoctorLabelRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.DoctorLabelService;
import com.naiterui.ehp.bs.cms.modules.file.utils.MultipartFileUtil;
import com.naiterui.ehp.bs.cms.modules.oms.feign.ConsultOrderFeignClient;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.DrBusinessSwitchMapper;
import com.naiterui.ehp.bs.cms.modules.oms.vo.EvaluationScoreVO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DoctorVO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.*;
import com.naiterui.ehp.bs.cms.modules.user.dto.SearchDoctorDTO;
import com.naiterui.ehp.bs.cms.modules.user.dto.SearchDoctorQueryDTO;
import com.naiterui.ehp.bs.cms.modules.user.entity.BankCard;
import com.naiterui.ehp.bs.cms.modules.user.entity.Doctor;
import com.naiterui.ehp.bs.cms.modules.user.entity.Licence;
import com.naiterui.ehp.bs.cms.modules.user.feign.DoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.user.mapper.*;
import com.naiterui.ehp.bs.cms.modules.user.request.*;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import com.naiterui.ehp.bs.cms.modules.user.vo.*;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.*;
import com.naiterui.ehp.bs.cms.modules.user.vo.staging.AuditRecordStagingVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.staging.DoctorAuthVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.staging.DrRecordInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.staging.MedicalLicenseVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.uploadRecord.UploadRecordInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.uploadRecord.UploadReocrdUserBaseInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class DoctorServiceImpl extends ServiceImpl<DoctorMapper, Doctor> implements IDoctorService {

    private final LicenceMapper licenceMapper;
    private final DoctorMapper doctorMapper;
    private final AuditLogsMapper auditLogsMapper;
    private final RecordLogMapper recordLogMapper;
    private final ConsultSessionMapper consultSessionMapper;
    private final RecordUserInfoMapper recordUserInfoMapper;
    private final RecordWorkContractMapper recordWorkContractMapper;
    private final RecordWorkInfoMapper recordWorkInfoMapper;
    private final StandardDictMapper standardDictMapper;
    private final DoctorFeignClient doctorFeignClient;
    private final FailureReasonMapper failureReasonMapper;
    private final BankCardMapper bankCardMapper;
    private final IDictService iDictService;
    private final DrMessageConsultOrderMapper drMessageConsultOrderMapper;
    private final IStaffFeignClient staffFeignClient;
    private final DrBusinessSwitchMapper drBusinessSwitchMapper;
    private final ConsultOrderFeignClient consultOrderFeignClient;
    private final CityMapper cityMapper;
    private final DepartmentMapper departmentMapper;
    private final DoctorLabelService doctorLabelService;

    @Value("${file.base.prefix}")
    private String fileBasePrefix;

    @Resource
    private StorageClient storageClient;

    @Value("${strong.storage.upload.oldServer}")
    private boolean upload2OldServer;

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Value("${mybatis-plugin.encrypt.encryptKey}")
    private String encryptKey;

    @Value("#{'${doctor.hospital.city}'.split(',')}")
    private List<String> doctorHospitalCity;

    @Value("${file.url.read-prefix.doctor}")
    private String prefixUrl;
    @Value("${doctor.head.img-url}")
    private String doctorHeadUrl;
    @Value("${doctor.label:}")
    private String doctorLabel;
    @Autowired
    private DoctorFacade doctorFacade;


    @Override
    public PageVO<DoctorPageVO> queryPage(PageParamsVO pageParamsVO, DoctorPageVO doctorVO) {
        if (CharSequenceUtil.isNotEmpty(doctorVO.getErpId())) {
            List<Long> doctorIds = this.baseMapper.selectDoctorIdByErpId(doctorVO.getErpId());
            doctorIds = CollUtil.isNotEmpty(doctorIds) ? doctorIds : Collections.singletonList(-1L);
            doctorVO.setDoctorIdList(doctorIds);
        }
        QueryWrapper<DoctorPageVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, doctorVO);
        Page<DoctorPageVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        List<DoctorPageVO> recordList = page.getRecords();
        //将学历code转为value
        if(!CollectionUtils.isEmpty(recordList)){
            //缓存中获取
            List<DictVO> educationList = iDictService.queryVueList("education");
            Map<String, List<DictVO>> educationCodeMap = educationList.stream().collect(Collectors.groupingBy(DictVO::getCode));
            recordList.forEach(r->{
                String education = r.getEducation();
                if(StringUtils.isNotEmpty(education)){
                    List<DictVO> edList = educationCodeMap.get(education);
                    if(!CollectionUtils.isEmpty(edList)){
                        r.setEducation(edList.get(0).getValue());
                    }
                }
            });
            //获取医生id
            List<Long> doctorIds = recordList.stream().map(DoctorPageVO::getId).collect(Collectors.toList());
            List<Long> udDoctorIds = recordList.stream().map(DoctorPageVO::getUcUserId).collect(Collectors.toList());
            //批量获取医生满意度
            Map<Long, String> percentStringMap = new HashMap<>();
            CommonResponse<List<EvaluationScoreVO>> listCommonResponse = consultOrderFeignClient.batchScore(udDoctorIds);
            if(listCommonResponse.isSuccess()){
                List<EvaluationScoreVO> data = listCommonResponse.getData();
                if(!CollectionUtils.isEmpty(data)){
                    percentStringMap = data.stream().collect(Collectors.toMap(EvaluationScoreVO::getUcDoctorId, EvaluationScoreVO::getPercentString));
                }
            }
            //获取bd erpId
            List<DoctorInfoDTO> dtos = doctorMapper.getDdIds(doctorIds);
            if(!CollectionUtils.isEmpty(dtos)){
                Map<Long, String> collect = dtos.stream().collect(Collectors.toMap(DoctorInfoDTO::getDoctorId, DoctorInfoDTO::getErpId));
                //erpID集合
                List<String> erpIDs = collect.values().stream().collect(Collectors.toList());
                //批量获取 bd 部门名字
                Map<String, String> map=new HashMap<>(16);
                if(!CollectionUtils.isEmpty(erpIDs)){
                    Result<List<StaffVo>> listResult = staffFeignClient.baseInfoList(erpIDs);
                    List<StaffVo> data = listResult.getData();
                    map = data.stream().collect(Collectors.toMap(StaffVo::getStaffSn, StaffVo::getDptName));
                }
                //设置 医生 对应bd ,erpId相关信息
                for (DoctorPageVO doctorPageVO : recordList) {
                    //获取医生erpId
                    String erpId = collect.get(doctorPageVO.getId());
                    if(StringUtils.isNotBlank(erpId)){
                        doctorPageVO.setErpId(erpId);
                    }
                    //获取部门名字
                    String dptName = map.get(erpId);
                    if(StringUtils.isNotBlank(dptName)){
                        doctorPageVO.setDptName(dptName);
                    }
                    //获取满意度
                    String percentString = percentStringMap.get(doctorPageVO.getUcUserId());
                    if(StringUtils.isNotBlank(percentString)){
                        doctorPageVO.setPercentString(percentString);
                    }
                }
            }
        }
        return PageVO.toPageVo(page);
    }

    @Override
    public DoctorDetailsVO getDoctorDetailsVO(Long doctorId) {


        //医生资质
        List<Licence> licenceList = this.licenceMapper.getByDoctorId(doctorId);
        Map<Integer, Licence> licenceMap = licenceList.stream().collect(Collectors.toMap(Licence::getType, e -> e));

        DoctorDetailsVO doctorDetailsVO = new DoctorDetailsVO();

        //基本信息
        DoctorBaseInfoVO doctorBaseInfoVO = this.baseMapper.getById(doctorId);

        //职称
        if (doctorBaseInfoVO.getTitleId() != null) {
            if (YesNoEnum.isYes(doctorBaseInfoVO.getTitleTemporary())) {
                doctorBaseInfoVO.setTitleId(doctorBaseInfoVO.getTitleId() * 10 + doctorBaseInfoVO.getTitleTemporary());
            }
            doctorBaseInfoVO.setTitleName(DoctorTitleEnum.getMsgByCode(doctorBaseInfoVO.getTitleId()));
        }

        doctorBaseInfoVO.setEmCard(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_EMCARD)));
        doctorBaseInfoVO.setMedical(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_MEDICAL)));

        RecordAgencyVO drRecordRelation = doctorMapper.selectRecordRelation(doctorId);
        if(drRecordRelation != null && drRecordRelation.getAgencyId() != null){
            doctorBaseInfoVO.setAgencyId(drRecordRelation.getAgencyId());
            doctorBaseInfoVO.setAgencyName(drRecordRelation.getAgencyName());
        }
        doctorBaseInfoVO.setUserType(ReocrdUserBaseInfoVO.USER_TYPE_DR);
        doctorDetailsVO.setBaseInfo(doctorBaseInfoVO);

        //资质信息
        DoctorLicenceVO doctorLicenceVO = new DoctorLicenceVO();
        BeanUtils.copyProperties(doctorBaseInfoVO, doctorLicenceVO);
        doctorLicenceVO.setIdCard(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_IDCARD)));
        doctorLicenceVO.setTitleCertificate(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_TITLECERTIFICATE)));
        doctorLicenceVO.setQualificationCertificate(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE)));
        doctorDetailsVO.setLicences(doctorLicenceVO);

        //咨询记录
        List<ConsultSessionVO> consultSessionVOList = getByDoctorId(doctorId);
        doctorDetailsVO.setConsultSessionList(consultSessionVOList);

        //银行卡记录
        List<BankCard> bankCards = this.bankCardMapper.getByDoctorId(doctorId);
        doctorDetailsVO.setBankcards(Optional.ofNullable(bankCards
                ).map(bankcards -> bankcards.stream().map(bankcard -> BankCardVO
                        .builder()
                        .bankCardId(bankcard.getId())
                        .doctorId(doctorId)
                        //.bankCode(Optional.ofNullable(bankVOMap.get(bankcard.getBankId())).map(BankVO::getBankCode).orElse(""))
                        .name(doctorBaseInfoVO.getName())
                        .bankName(bankcard.getBankName())
                        .branch(bankcard.getBranch())
                        .color("")
                        //.icon(Optional.ofNullable(bankVOMap.get(bankcard.getBankId())).map(BankVO::getBankIcon).orElse(""))
                        .isDefault(0)
                        .longNum(bankcard.getBankCardNum())
                        //.shortNum(getShortNum(bankcard.getBankCardNum()))
                        .build()).collect(Collectors.toList())).orElse(Collections.emptyList())
        );

        return doctorDetailsVO;
    }

    @Override
    public DoctorAuthDetailsVO getDoctorAuditDetailsVO(Long doctorId, boolean stagingFlag) throws BusinessException {
        DoctorBaseInfoVO doctorBaseInfoVO = this.baseMapper.getById(doctorId);
        //医生资质
        List<Licence> licenceList = this.licenceMapper.getByDoctorId(doctorId);
        Map<Integer, Licence> licenceMap = licenceList.stream().collect(Collectors.toMap(Licence::getType, e -> e));
        doctorBaseInfoVO.setEmCard(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_EMCARD)));
        doctorBaseInfoVO.setMedical(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_MEDICAL)));
        //职称
        if (doctorBaseInfoVO.getTitleId() != null) {
            if (YesNoEnum.isYes(doctorBaseInfoVO.getTitleTemporary())) {
                doctorBaseInfoVO.setTitleId(doctorBaseInfoVO.getTitleId() * 10 + doctorBaseInfoVO.getTitleTemporary());
            }
            doctorBaseInfoVO.setTitleName(DoctorTitleEnum.getMsgByCode(doctorBaseInfoVO.getTitleId()));
        }
        DoctorAuthDetailsVO doctorAuthDetailsVO = BeanUtil.toBean(doctorBaseInfoVO, DoctorAuthDetailsVO.class);
        if (doctorAuthDetailsVO == null) {
            throw new BusinessException("用户信息不存在");
        }
        doctorAuthDetailsVO.setUserType(ReocrdUserBaseInfoVO.USER_TYPE_DR);
        //获取审核日志
        doctorAuthDetailsVO.setAuthAuditLogs(doctorFeignClient.getAuditRecordLogs(doctorId, AuditTypeEnum.AUTH.getCode(), AuditStatusEnum.getCMSLogAuditStatus()));
        if (stagingFlag) {
            //获取资料修改内容
            String stagingInformation = doctorFeignClient.getStagingInformation(doctorId, StagingSourceConstant.SOURCE_DOCTOR_AUTH);
            if (stagingInformation == null || stagingInformation.isEmpty()) {
                log.info("暂无暂存信息，用户【{}】", doctorId);
            } else {
                AuditRecordStagingVO auditRecordStagingVO = JSONUtil.toBean(stagingInformation, AuditRecordStagingVO.class);
                //修改信息集合
                doctorAuthDetailsVO.setUpdateInformation(auditRecordStagingVO.getDataList());
                //替换暂存信息
                return stagingReplaceAuthInfo(auditRecordStagingVO, doctorAuthDetailsVO);
            }
        }
        return doctorAuthDetailsVO;
    }

    @Override
    public RecordInfoVO recordInfo(Long doctorId, boolean stagingFlag) {
        RecordInfoVO recordInfoVO = new RecordInfoVO();
        //todo 提测前可删除
        RecordHospitalVO hospitalVO = doctorFeignClient.hospitalInfo();
        recordInfoVO.setHospitalInfo(hospitalVO);

        ReocrdUserBaseInfoVO userBaseInfo = this.baseMapper.getReocrdUserBaseInfo(doctorId);
        //职称
        if (YesNoEnum.isYes(userBaseInfo.getTitleTemporary()) && DoctorTitleEnum.getTemporaryTitle().contains(userBaseInfo.getTitleId())) {
            userBaseInfo.setTitleId(userBaseInfo.getTitleId() * 10 + userBaseInfo.getTitleTemporary());
        }
        if (userBaseInfo.getTitleId() != null) {

            userBaseInfo.setTitleName(DoctorTitleEnum.getMsgByCode(userBaseInfo.getTitleId()));
        }
        //互联网医院
        if (userBaseInfo.getDoctorRecordStatus() != 2) {
            if (StrUtil.isNotEmpty(userBaseInfo.getCityParentName()) && doctorHospitalCity.stream().anyMatch(a -> userBaseInfo.getCityParentName().contains(a))) {
                userBaseInfo.setAgencyId(AgencyEnum.HAI_NAN.getCode());
            } else {
                userBaseInfo.setAgencyId(AgencyEnum.TONG_LU.getCode());
            }
        }

        userBaseInfo.setAgencyName(AgencyEnum.getContentByCode(Optional.ofNullable(userBaseInfo.getAgencyId()).orElse(AgencyEnum.TONG_LU.getCode())));

        if (!ReocrdUserBaseInfoVO.CHINESE.equals(userBaseInfo.getPracType())){
            userBaseInfo.setPracType(ReocrdUserBaseInfoVO.WESTERN);
        }
        userBaseInfo.setUserType(ReocrdUserBaseInfoVO.USER_TYPE_DR);
        userBaseInfo.setDoctorTypeStr(DoctorTypeEnum.getMsgByCode(userBaseInfo.getDoctorType()));

        //医生资质
        List<Licence> licenceList = this.licenceMapper.getByDoctorId(doctorId);
        Map<Integer, Licence> licenceMap = licenceList.stream().collect(Collectors.toMap(Licence::getType, e -> e));

        //头像
        LicenceVO avatarLicenceVO = this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_AVATAR));
        if (avatarLicenceVO != null) {
            List<String> urls = avatarLicenceVO.getUrls();
            if(!urlsIsEmpt(urls)){
                userBaseInfo.setHeadUrl(urls.get(0));
            }
        }

        //医师执业证
        LicenceVO medicalLicenceVO = this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_MEDICAL));
        if (medicalLicenceVO != null) {
            userBaseInfo.setPracNum(medicalLicenceVO.getNumber());
            List<String> urls = medicalLicenceVO.getUrls();
            if(!urlsIsEmpt(urls)){
                userBaseInfo.setPracUrls(urls);
            }
        }

        //医师资格证
        LicenceVO qcLicenceVO = this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE));
        if (qcLicenceVO != null) {
            userBaseInfo.setCertNum(qcLicenceVO.getNumber());
            List<String> urls = qcLicenceVO.getUrls();
            if(!urlsIsEmpt(urls)){
                userBaseInfo.setCertUrls(urls);
            }
        }

        //身份证
        LicenceVO idCardLicenceVO = this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_IDCARD));
        if (idCardLicenceVO != null) {
            userBaseInfo.setIdCardNum(idCardLicenceVO.getNumber());
            List<String> urls = idCardLicenceVO.getUrls();
            if(!urlsIsEmpt(urls)){
                userBaseInfo.setIdCardUrls(urls);
            }
            //新增身份证有效时间
            userBaseInfo.setIdentityCardValidStartTime(idCardLicenceVO.getValidStartTime());
            userBaseInfo.setIdentityCardValidEndTime(idCardLicenceVO.getValidEndTime());
            userBaseInfo.setSubType(idCardLicenceVO.getSubType());
        }

        //工作证
        LicenceVO emCardLicenceVO = this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_EMCARD));
        if (emCardLicenceVO != null) {
            List<String> urls = emCardLicenceVO.getUrls();
            if(!urlsIsEmpt(urls)){
                userBaseInfo.setEmCardUrls(urls);
            }
        }

        //职称证
        LicenceVO titleCertificate = this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_TITLECERTIFICATE));
        if (titleCertificate != null) {
            List<String> urls = titleCertificate.getUrls();
            if(!urlsIsEmpt(urls)){
                userBaseInfo.setTitleCertificateUrls(urls);
            }
        }

        userBaseInfo.setElectronic("/recommend/static/EHP_NTR.PNG");
        RecordAgencyVO drRecordRelation = doctorMapper.selectRecordRelation(doctorId);
        if(drRecordRelation != null){
            if(AgencyContant.TONGLU_AGENCY.equals(drRecordRelation.getAgencyId())){
                userBaseInfo.setElectronic("/recommend/static/EHP_HNSQ_TONGLU.PNG");
            }
        }
        recordInfoVO.setUserBaseInfo(userBaseInfo);

        RecordUserInfoVO recordUserInfoVO = recordUserInfoMapper.getByUserId(doctorId, ReocrdUserBaseInfoVO.USER_TYPE_DR);

        if (recordUserInfoVO == null) {
            recordUserInfoVO = new RecordUserInfoVO();
        }
        recordUserInfoVO.setPracTypeId(recordUserInfoVO.getPracTypeCode());
        recordUserInfoVO.setHospitalName(userBaseInfo.getHospitalName());
        if (recordUserInfoVO.getEducation() != null){
            recordUserInfoVO.setEducationStr(EducationEnum.getMsgByCode(recordUserInfoVO.getEducation()));
        }
        //家庭地址
        if (recordUserInfoVO.getCityId() != null) {
            City city = cityMapper.selectCmsCityById(recordUserInfoVO.getCityId());
            recordUserInfoVO.setCityName(city.getParentName() + StrUtil.COMMA + city.getName());
        }

        recordInfoVO.setUserInfo(recordUserInfoVO);

        List<RecordWorkInfoVO> workInfos = recordWorkInfoMapper.getByUserId(doctorId);
        recordInfoVO.setWorkInfos(workInfos);

        List<RecordWorkContractVO> workContracts = recordWorkContractMapper.getByUserId(doctorId);
        recordInfoVO.setWorkContracts(workContracts);

        //审核日志
        userBaseInfo.setRecordAuditLogs(doctorFeignClient.getAuditRecordLogs(doctorId, AuditTypeEnum.RECORD.getCode(), AuditStatusEnum.getCMSLogAuditStatus()));

        if (stagingFlag) {
            //获取资料修改内容
            String stagingInformation = doctorFeignClient.getStagingInformation(doctorId, StagingSourceConstant.SOURCE_DOCTOR_RECORD);
            if (stagingInformation == null || stagingInformation.isEmpty()) {
                log.info("暂无暂存信息，用户【{}】", doctorId);
            } else {
                AuditRecordStagingVO auditRecordStagingVO = JSONUtil.toBean(stagingInformation, AuditRecordStagingVO.class);
                //修改信息集合
                recordInfoVO.setUpdateInformation(auditRecordStagingVO.getDataList());
                //替换暂存信息
                return stagingReplaceRecordInfo(auditRecordStagingVO, recordInfoVO);
            }
        }
        return recordInfoVO;
    }

    private RecordInfoVO stagingReplaceRecordInfo(AuditRecordStagingVO auditRecordStagingVO, RecordInfoVO recordInfoVO) {
        if (auditRecordStagingVO.getRecord() == null) {
            log.info("备案暂存信息获取异常");
        }
        DrRecordInfoVO record = auditRecordStagingVO.getRecord();
        //身份证图片和号码
        recordInfoVO.getUserBaseInfo().setIdCardNum(record.getIdCard().getNumber());
        recordInfoVO.getUserBaseInfo().setIdCardUrls(splitUrl(record.getIdCard().getUrls()));
        //医师资格证
        recordInfoVO.getUserBaseInfo().setCertNum(record.getQualificationCertificate().getQuaNumber());
        recordInfoVO.getUserBaseInfo().setCertUrls(splitUrl(record.getQualificationCertificate().getUrls()));
        //职称证书
        if (StrUtil.isNotEmpty(record.getTitleCertificateUrl())){
            recordInfoVO.getUserBaseInfo().setTitleCertificateUrls(Lists.newArrayList(record.getTitleCertificateUrl().substring(prefixUrl.length())));
        } else {
            recordInfoVO.getUserBaseInfo().setTitleCertificateUrls(null);
        }
        return recordInfoVO;
    }

    private DoctorAuthDetailsVO stagingReplaceAuthInfo(AuditRecordStagingVO auditRecordStagingVO, DoctorAuthDetailsVO doctorAuthDetailsVO) {
        if (auditRecordStagingVO.getDoctorVO() == null && auditRecordStagingVO.getDoctorAuthVO() == null) {
            log.info("认证暂存信息获取异常");
        }
        //基本信息
        com.naiterui.ehp.bs.cms.modules.user.vo.staging.DoctorVO doctorVO = auditRecordStagingVO.getDoctorVO();
        if (doctorVO != null) {
            //科室
            doctorAuthDetailsVO.setDepartmentId(doctorVO.getDepartmentId());
            doctorAuthDetailsVO.setDepartmentName(doctorVO.getDepartment());
            //职称
            doctorAuthDetailsVO.setTitleId(doctorVO.getTitleId());
            //医院
            City city = cityMapper.selectCmsCityById(Long.valueOf(doctorVO.getCityId()));
            doctorAuthDetailsVO.setHospitalId(doctorVO.getHospitalId());
            doctorAuthDetailsVO.setHospitalName(doctorVO.getHospital());
            doctorAuthDetailsVO.setHospitalCityName(city.getName());
            doctorAuthDetailsVO.setCityId(doctorVO.getCityId());
            doctorAuthDetailsVO.setCityName(city.getParentName() + StrUtil.COMMA + city.getName());
            //擅长
            doctorAuthDetailsVO.setExpertise(doctorVO.getExpertise());
            //简介
            doctorAuthDetailsVO.setIntroduction(doctorVO.getIntroduction());
        }

        //资质备案信息
        DoctorAuthVO doctorAuthVO = auditRecordStagingVO.getDoctorAuthVO();
        if (doctorAuthVO != null) {
            //头像
            doctorAuthDetailsVO.setHeadUrl(doctorAuthVO.getAvatar());
            //工作证
            LicenceVO emCard = Optional.ofNullable(doctorAuthDetailsVO.getEmCard()).orElse(new LicenceVO());
            if (StrUtil.isNotEmpty(doctorAuthVO.getEmcard())) {
                emCard.setUrls(ListUtils.newArrayList(doctorAuthVO.getEmcard().substring(prefixUrl.length())));
            } else {
                emCard.setUrls(null);
            }
            doctorAuthDetailsVO.setEmCard(emCard);
            //医师执业证书
            MedicalLicenseVO medicalLicense = Optional.ofNullable(doctorAuthVO.getMedicalLicense()).orElse(new MedicalLicenseVO());
            LicenceVO medical = Optional.ofNullable(doctorAuthDetailsVO.getMedical()).orElse(new LicenceVO());
            medical.setNumber(medicalLicense.getLicenseNumber());
            if (CollUtil.isNotEmpty(medicalLicense.getUrls())){
                List<String> urls = medicalLicense.getUrls().stream().map(o -> o.substring(prefixUrl.length())).collect(Collectors.toList());
                medical.setUrls(urls);
            } else {
                medical.setUrls(null);
            }
            doctorAuthDetailsVO.setMedical(medical);
        }
        return doctorAuthDetailsVO;
    }


    /**
     * 判断url数据不为空
     * @param urls
     * @return
     */
    private boolean urlsIsEmpt(List<String> urls){
        if(CollectionUtils.isEmpty(urls)){
            return true;
        }
        for(String url : urls){
            if(StringUtils.isNotEmpty(url)){
                return false;
            }
        }
        return true;
    }

    @Override
    public List<StandardDictVO> getStandardDict() {
        return standardDictMapper.getAll();
    }

    @Override
    public void updateRecordInfo(RecordInfoVO recordInfoVO) throws BusinessException {
        //todo 判断审核状态,审核日志, 身份证识别补全信息
        RecordUserInfoVO ruserInfo = recordInfoVO.getUserInfo();
        //医生要提交备案，需要校验是否是B类医生
        if(recordInfoVO.getAction().equals(RecordInfoVO.ACTION_APPLY_RECORD) && recordInfoVO.getUserBaseInfo().getUserType().equals(RecordInfoVO.USER_TYPE_D)){
            //B类医生
            if(ruserInfo.getHealth().equals(RecordInfoVO.HEALTH_UNKNOWN) && ruserInfo.getEducation().equals(RecordInfoVO.EDUCATION_UNKNOWN)){
                throw new BusinessException("以下医生未符合标准，请重新选择：" + recordInfoVO.getUserBaseInfo().getName());
            }
        }
        //医生备案相关操作，需要看是否是桐庐的
        if((recordInfoVO.getAction().equals(RecordInfoVO.ACTION_APPLY_RECORD) || recordInfoVO.getAction().equals(RecordInfoVO.STATUS_SUBMITT)) && recordInfoVO.getUserBaseInfo().getUserType().equals(RecordInfoVO.USER_TYPE_D)){
            RecordAgencyVO drRecordRelation = doctorMapper.selectRecordRelation(recordInfoVO.getUserBaseInfo().getUserId());
            if(drRecordRelation != null && AgencyContant.TONGLU_AGENCY.equals(drRecordRelation.getAgencyId())){
                throw new BusinessException("以下医生为桐庐医生，不能提交：" + recordInfoVO.getUserBaseInfo().getName());
            }
        }
        //取PracTypeId
        if(ruserInfo != null && ruserInfo.getPracTypeId()!=null){
            recordInfoVO.getUserInfo().setPracType(String.valueOf(ruserInfo.getPracTypeId()));
        }
        Integer auditStatus = Optional.of(recordInfoVO).map(RecordInfoVO::getAuditRecord).map(AuditRecordRequest::getAuditStatus).orElse(null);
        //桐庐提交，必选执业类别
        if(!Objects.equals(auditStatus, AuditStatusEnum.AUDIT_FAIL.getCode()) && recordInfoVO.getAction() == 3 && (ruserInfo == null || StringUtils.isEmpty(ruserInfo.getPracType()))){
            throw new BusinessException("请选择医师执业类别");
        }
        RecordRequest recordInfo = new RecordRequest();
        RecordInfoVO oldRecordInfoVO = this.recordInfo(recordInfoVO.getUserBaseInfo().getUserId(), false);

        //民族
        if(StrUtil.isNotEmpty(recordInfoVO.getUserInfo().getNationCode())){
            recordInfoVO.getUserInfo().setNationName(standardDictMapper.getNameByCode(recordInfoVO.getUserInfo().getNationCode()));
        }
        //家庭地址
        if (recordInfoVO.getUserInfo().getCityId() != null) {
            City city = cityMapper.selectCmsCityById(recordInfoVO.getUserInfo().getCityId());
            recordInfoVO.getUserInfo().setCityName(city.getParentName() + StrUtil.COMMA + city.getName());
        }
        //职称
        if (recordInfoVO.getUserBaseInfo().getTitleId() != null) {
            recordInfoVO.getUserBaseInfo().setTitleName(DoctorTitleEnum.getMsgByCode(recordInfoVO.getUserBaseInfo().getTitleId()));
        }
        //学历
        if(recordInfoVO.getUserInfo().getEducation() != null){
            recordInfoVO.getUserInfo().setEducationStr(EducationEnum.getMsgByCode(recordInfoVO.getUserInfo().getEducation()));
        }
        //医生类别
        if(recordInfoVO.getUserBaseInfo().getDoctorType() != null){
            recordInfoVO.getUserBaseInfo().setDoctorTypeStr(DoctorTypeEnum.getMsgByCode(recordInfoVO.getUserBaseInfo().getDoctorType()));
        }
        //互联网医院
        if (recordInfoVO.getUserBaseInfo().getAgencyId() != null){
            recordInfoVO.getUserBaseInfo().setAgencyName(AgencyEnum.getContentByCode(recordInfoVO.getUserBaseInfo().getAgencyId()));
        }
        recordInfo.setAuditRecord(recordInfoVO.getAuditRecord());
        recordInfo.setRecordInfoVO(build(recordInfoVO));
        recordInfo.setOldRecordInfoVO(build(oldRecordInfoVO));
        doctorFeignClient.updateRecordInfoDrNew(recordInfo);

        // 默认医生模式
        if (YesNoEnum.isYes(recordInfoVO.getAuditRecord().getAuditStatus()) && StringUtils.isNotBlank(doctorLabel)) {
            DoctorLabelRequest request = new DoctorLabelRequest();
            request.setLabelId(doctorLabel);
            request.setDoctorIdList(Collections.singletonList(recordInfoVO.getUserBaseInfo().getUserId()));
            doctorLabelService.batchAddDoctor(request);
        }
//        doctorFeignClient.updateRecordInfoDr(recordInfo);
    }

    private RecordInfoBO build(RecordInfoVO recordInfoVO){
        RecordInfoBO recordInfo = new RecordInfoBO();
        BeanUtils.copyProperties(recordInfoVO, recordInfo);

        ReocrdUserBaseInfoBO userBaseInfo = new ReocrdUserBaseInfoBO();
        BeanUtils.copyProperties(recordInfoVO.getUserBaseInfo(), userBaseInfo);
        recordInfo.setUserBaseInfo(userBaseInfo);
        Ensure.that(userBaseInfo.getDoctorType()).isNotNull().orThrowBusinessException("请选择医生类型");
        Ensure.that(userBaseInfo.getSubType()).isNotNull().orThrowBusinessException("请选择证件类型");

        RecordUserInfoBO userInfo = new RecordUserInfoBO();
        BeanUtils.copyProperties(recordInfoVO.getUserInfo(), userInfo);
        recordInfo.setUserInfo(userInfo);
        List<RecordWorkContractBO> workContracts = recordInfoVO.getWorkContracts()
                .stream()
                .map(recordWorkContractVO -> {
                    RecordWorkContractBO recordWorkContractBO = new RecordWorkContractBO();
                    BeanUtils.copyProperties(recordWorkContractVO, recordWorkContractBO);
                    return recordWorkContractBO;
                }).collect(Collectors.toList());

        recordInfo.setWorkContracts(workContracts);

        return recordInfo;
    }

    @Override
    public String uploadFileBanner(Long doctorId, Integer type, MultipartFile file) throws IOException {
        String url = "";
        String saveLog = "";
        String fileName  = FileNameUtils.generateName(file);
        if (upload2OldServer){
            // 获取 文件 绝对 路径
            String filePath = this.getLicencePath(doctorId, type);
            FileUtils.copyInputStreamToFile(file.getInputStream(), new File(filePath + fileName));
            // 访问url
            url = this.getLicenceUrl(doctorId, type, fileName);
            saveLog = String.format("doctor_banner old url: %s ; old filePath:%s ",url,filePath);
        }
        url = String.format(FileUrlRoleConstants.DOCTOR_BANNER, doctorId, fileName);
        log.info("doctor banner: start upload to qiniu, uri:{}", url);
        storageClient.upload(url, file.getInputStream());
        log.info("doctor banner : upload to qiniu success, uri:{}", url);
        saveLog = saveLog + String.format("; doctor_banner qiniu url: %s" , qiniuDomain+"/"+url);
        log.info(saveLog);
        //拼接七牛云host
        return qiniuDomain + "/" + url;
    }

    @Override
    public String uploadFile(Long doctorId, Integer type, MultipartFile file) throws IOException {
        String path = this.getLicencePath(doctorId, type);
        String fileName = UUID.randomUUID() + "." + file.getOriginalFilename().split("\\.")[1];

        if (StringUtils.isEmpty(path)) {
            throw new RuntimeException("获取不到对应文件路径");
        }
        // 获取文件的绝对路径
        String fileAbsolutePath = path + fileName;
        if (upload2OldServer){
            FileUtils.copyInputStreamToFile(file.getInputStream(), new File(fileAbsolutePath));
        }

        // 获取压缩图片文件流
        InputStream inputStream = MultipartFileUtil.compressImage(file);

        // 截取掉文件全路径中的根目录【/ehp/ 】路径，获取上传七牛云的文件路径，
        // 七牛云的上传路径不能以【/】开头
        String uploadPath  = fileAbsolutePath.replace("/" + fileBasePrefix + "/", "");
        log.info("doctorInfo: start upload to qiniu, uri:{}", uploadPath);
        String upload = storageClient.upload(uploadPath, inputStream);
        log.info("doctorInfo: upload to qiniu success, result:{}", upload);
        return qiniuDomain + "/" + uploadPath;
    }

    @Override
    public List<ExistFailureReasonsBO> getFailureReasons(Integer type) {
        Long userId = UserUtils.getUser().getId();
        return failureReasonMapper.selectFailureReason(userId, null, type);
    }

    @Override
    public void modifyFailureReasons(Long id, String value, Integer type) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        if (value != null && value.length() > 50) {
            throw new BusinessException("审核未通过原因不能超过50字");
        }
        //对原有修改
        if (id != null) {
            //删除
            if (StringUtils.isEmpty(value)) {
                failureReasonMapper.deleteFailureReason(id, userId, type);
            } else {
                //更新
                failureReasonMapper.updateFailureReason(id, value, userId, type);
            }
        } else {
            //新增前校验是否存在一样的
            if (!CollectionUtils.isEmpty(failureReasonMapper.selectFailureReason(userId, value, type))) {
                throw new BusinessException("未通过原因-" + value + "已经存在");
            }
            //新增
            failureReasonMapper.insertFailureReason(value, userId, type);
        }
    }

    @Override
    public ResponseEntity uploadToRecord(List<Long> doctorIdList) throws BusinessException {
        if(CollectionUtils.isEmpty(doctorIdList)){
            throw new BusinessException("请选择上传医生");
        }
        //查询医生状态和数据
        List<Long> docList = baseMapper.checkUploadDoctor(doctorIdList, RecordInfoVO.HEALTH_UNKNOWN, RecordInfoVO.EDUCATION_UNKNOWN, RecordInfoVO.STATUS_SUBMITT);
        List<Long> disList = doctorIdList.stream().filter(d -> !docList.contains(d)).collect(Collectors.toList());
        if(!CollectionUtils.isEmpty(disList)){
            //查询不符合要求的医生姓名
            List<String> docNameList = baseMapper.selectUserName(disList);
            String join = String.join(",", docNameList);
            String errorMessage = "以下医生未符合标准，请重新选择：" + join;
            throw new BusinessException(errorMessage);
        }

        //医生监管所需数据
        List<RecordInfoVO> docDatalist = uploadToRecordDate(doctorIdList);
        List<UploadRecordInfoVO> uploadRecordInfoList = new ArrayList<>();
        docDatalist.forEach(d->{
            UploadRecordInfoVO uploadRecordInfo = new UploadRecordInfoVO();
            uploadRecordInfo.setAction(d.getAction());
            UploadReocrdUserBaseInfoVO up = new UploadReocrdUserBaseInfoVO();
            BeanUtils.copyProperties(d.getUserBaseInfo(),up);
            uploadRecordInfo.setUserBaseInfo(up);
            uploadRecordInfo.setUserInfo(d.getUserInfo());
            uploadRecordInfoList.add(uploadRecordInfo);
        });
        //上传监管
        doctorFeignClient.uploadToRecord(uploadRecordInfoList);
        return ResponseEntity.ok();
    }

    @Override
    public ResponseEntity uploadToAgreeRecord(List<Long> doctorIdList) throws BusinessException {
        //同意备案
        doctorFeignClient.uploadToAgreeRecord(doctorIdList);
        return ResponseEntity.ok();
    }

    /**
     * 获取医生需要上传监管的数据
     * @param doctorIdList
     * @return
     */
    private List<RecordInfoVO> uploadToRecordDate(List<Long> doctorIdList){
        List<RecordInfoVO> list = new ArrayList<>();
        doctorIdList.forEach(doctorId->{
            RecordInfoVO recordInfoVO = new RecordInfoVO();

            ReocrdUserBaseInfoVO userBaseInfo = this.baseMapper.getReocrdUserBaseInfo(doctorId);
            userBaseInfo.setUserType(ReocrdUserBaseInfoVO.USER_TYPE_DR);

            //医生资质
            List<Licence> licenceList = this.licenceMapper.getByDoctorId(doctorId);
            Map<Integer, Licence> licenceMap = licenceList.stream().collect(Collectors.toMap(Licence::getType, e -> e));

            //医师执业证
            LicenceVO medicalLicenceVO = this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_MEDICAL));
            if (medicalLicenceVO != null) {
                userBaseInfo.setPracNum(medicalLicenceVO.getNumber());
                userBaseInfo.setPracUrls(medicalLicenceVO.getUrls());
            }

            //医师资格证
            LicenceVO qcLicenceVO = this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE));
            if (qcLicenceVO != null) {
                userBaseInfo.setCertNum(qcLicenceVO.getNumber());
                userBaseInfo.setCertUrls(qcLicenceVO.getUrls());
            }

            //身份证
            LicenceVO idCardLicenceVO = this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_IDCARD));
            if (idCardLicenceVO != null) {
                userBaseInfo.setIdCardNum(idCardLicenceVO.getNumber());
                userBaseInfo.setIdCardUrls(idCardLicenceVO.getUrls());
            }

            RecordAgencyVO drRecordRelation = doctorMapper.selectRecordRelation(doctorId);
            if(drRecordRelation != null){
                if(AgencyContant.TONGLU_AGENCY.equals(drRecordRelation.getAgencyId())){
                    userBaseInfo.setElectronic("/recommend/static/EHP_HNSQ_TONGLU.PNG");
                }
            }

            recordInfoVO.setUserBaseInfo(userBaseInfo);

            RecordUserInfoVO recordUserInfoVO = recordUserInfoMapper.getByUserId(doctorId, ReocrdUserBaseInfoVO.USER_TYPE_DR);

            if(recordUserInfoVO == null){
                recordUserInfoVO = new RecordUserInfoVO();
            }
            recordUserInfoVO.setHospitalName(userBaseInfo.getHospitalName());
            recordInfoVO.setUserInfo(recordUserInfoVO);
            list.add(recordInfoVO);
        });
        return list;
    }

    @Override
    public List<DoctorVO> findList(String name, List<Long> ids) {
        QueryWrapper<Doctor> entityWrapper = new QueryWrapper<>();
        if (StringUtils.isNotEmpty(name)){
            entityWrapper.like("d.`name`", name);
        }
        if (!ids.isEmpty()) {
            entityWrapper.in("d.id", ids);
        }
        entityWrapper.eq("d.account_status", 0);
        entityWrapper.eq("d.record_status", 2);
        entityWrapper.eq("d.status", 1);
        return this.baseMapper.findList(entityWrapper);
    }

    @Override
    public ResponseEntity modifyEvaluationFlag(Long doctorId, Integer status) throws BusinessException {
        if(status!=1&&status!=0){
            throw new BusinessException("异常参数");
        }
        DrBusinessSwitch drBusinessSwitch = new DrBusinessSwitch();
        drBusinessSwitchMapper.modifyEvaluationFlag(doctorId,status);
        return ResponseEntity.ok();
    }

    @Override
    public List<DoctorPageVO> innerList(List<Long> doctorIds) {
        //获取医院信息
        List<DoctorInfoDTO> doctorNameByIdList = doctorMapper.getDoctorInfoByIdList(doctorIds);
        //获取bd 信息
        List<DoctorInfoDTO> dtos = doctorMapper.getDdIds(doctorIds);

        List<DoctorPageVO> doctorPageVOS = new ArrayList<>();
        if(!CollectionUtils.isEmpty(doctorNameByIdList)){
            //设置 医生 对应bd ,erpId相关信息
            for (DoctorInfoDTO doctorInfoDTO : doctorNameByIdList) {
                DoctorPageVO doctorPageVO = new DoctorPageVO();
                if(!CollectionUtils.isEmpty(dtos)){
                    Map<Long, String> collect = dtos.stream().collect(Collectors.toMap(DoctorInfoDTO::getDoctorId, DoctorInfoDTO::getErpId));
                    //erpID集合
                    List<String> erpIDs = collect.values().stream().collect(Collectors.toList());
                    //批量获取 bd 部门名字
                    Map<String, String> map=new HashMap<>(16);
                    if(!CollectionUtils.isEmpty(erpIDs)){
                        Result<List<StaffVo>> listResult = staffFeignClient.baseInfoList(erpIDs);
                        List<StaffVo> data = listResult.getData();
                        map = data.stream().collect(Collectors.toMap(StaffVo::getStaffSn, StaffVo::getDptName));
                    }
                    //获取医生erpId
                    String erpId = collect.get(doctorInfoDTO.getDoctorId());
                    if(StringUtils.isNotBlank(erpId)){
                        doctorPageVO.setErpId(erpId);
                    }
                    //获取部门名字
                    String dptName = map.get(erpId);
                    if(StringUtils.isNotBlank(dptName)){
                        doctorPageVO.setDptName(dptName);
                    }
                }
                doctorPageVO.setId(doctorInfoDTO.getDoctorId());
                doctorPageVO.setName(doctorInfoDTO.getDoctorName());
                doctorPageVO.setHospitalName(doctorInfoDTO.getHospitalName());
                doctorPageVOS.add(doctorPageVO);
            }
        }
        return doctorPageVOS;
    }

    @Override
    public List<DoctorPageVO> userList(List<Long> list) {

        return null;
    }

    @Override
    public ResponseEntity getDoctorListByCityInfo(SearchDoctorRequest request) {
        SearchDoctorQueryDTO query = new SearchDoctorQueryDTO();
        dealQueryParam(request, query);
        Integer pageNo = request.getCurrPage();
        Integer pageSize = request.getPageSize();
        Page<SearchDoctorDTO> page = new Page<>(pageNo, pageSize);
        IPage<SearchDoctorDTO> iPage = doctorMapper.searchDoctorByCityInfo(page, query);
        List<SearchDoctorDTO> list = iPage.getRecords();
        List<DoctorInfoVO> voList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(l -> {
                DoctorInfoVO vo = new DoctorInfoVO();
                if (l.getAddress() == null) {
                    l.setAddress(dealAddress(l));
                }
                l.setHeadUrl(doctorHeadUrl + l.getHeadUrl());
                BeanUtils.copyProperties(l, vo);
                voList.add(vo);
            });
        }
        return ResponseEntity.ok(new PageResult<>(voList, (int) iPage.getTotal(), pageSize, pageNo));
    }

    private void dealQueryParam(SearchDoctorRequest request, SearchDoctorQueryDTO query) {
        if (request.getName() != null) {
            query.setName(request.getName());
        }
        if (request.getDepartmentId() != null) {
            Set<Long> departmentIdSet = dealDepartmentId(request.getDepartmentId());
            query.setDepartmentIdSet(departmentIdSet);
        }
        if (request.getCityId() != null) {
            Set<Long> queryCityIdSet = dealCityId(request.getCityId());
            query.setCityIdSet(queryCityIdSet);
        }
        if (request.getHospitalName() != null){
            query.setHospitalName(request.getHospitalName());
        }
    }

    private Set<Long> dealDepartmentId(Long departmentId) {
        Set<Long> resultSet = new HashSet<>();
        resultSet.add(departmentId);
        Set<Long> departmentIdSet = departmentMapper.findIdsByParentId(departmentId);
        if (CollUtil.isNotEmpty(departmentIdSet)) {
            resultSet.addAll(departmentIdSet);
        }
        return resultSet;
    }

    private Set<Long> dealCityId(Long cityId) {
        Set<Long> resultSet = new HashSet<>();
        resultSet.add(cityId);
        Set<Long> cityIdSet = cityMapper.findCmsCityIdsByParentIds(resultSet);
        if (CollUtil.isNotEmpty(cityIdSet)) {
            resultSet.addAll(cityIdSet);
            Set<Long> areaIdSet = cityMapper.findCmsCityIdsByParentIds(cityIdSet);
            if (CollUtil.isNotEmpty(areaIdSet)) {
                resultSet.addAll(areaIdSet);
            }
        }
        return resultSet;
    }

    private String dealAddress(SearchDoctorDTO dto) {
        String result = dto.getDoctorCityParentName() + dto.getDoctorCityName();
        result = result.replace("中国", "").replace(",","");
        return result;
    }

    @Override
    public Set<Long> handleDepartmentId(Long departmentId) {
        return dealDepartmentId(departmentId);
    }

    @Override
    public Set<Long> handleCityId(Long cityId) {
        return dealCityId(cityId);
    }

    @Override
    public List<DoctorInfoVO> queryDoctorInfoByUcIds(List<Long> ucDoctorIds) {
        if(CollUtil.isEmpty(ucDoctorIds)){
            return Collections.emptyList();
        }
        List<DoctorInfoVO> doctorInfoVOS = doctorMapper.queryDoctorInfoByUcIds(ucDoctorIds);
        if(CollUtil.isNotEmpty(doctorInfoVOS)){
            doctorInfoVOS.forEach(d -> {
                d.setTitle(DoctorTitleEnum.getMsgByCode(d.getTitleId()));
            });
        }
        return doctorInfoVOS;
    }

    @Override
    public void recordExport(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<RecordExportVO> exportResponses = doctorFeignClient.getAllAuditRecordLogs();
        //枚举替换
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("审核工作量", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), RecordExportVO.class).sheet("审核工作量").doWrite(exportResponses);
    }

    @Override
    public List<LicenceVO> getIdCardExpireMapByDoctorIdentityCardExpireDayList(List<Integer> doctorIdentityCardExpireDayList) {
        return doctorMapper.getIdCardExpireMapByDoctorIdentityCardExpireDayList(doctorIdentityCardExpireDayList);
    }

    @Override
    public void authAuditNew(DoctorInfoRequest doctorInfoRequest) throws BusinessException{
        DoctorAuthDetailsVO doctorAuditDetailsVO = this.getDoctorAuditDetailsVO(doctorInfoRequest.getDoctorAuthDetailsVO().getId(), false);
        DoctorAuthRecordRequest doctorAuthRecordRequest = new DoctorAuthRecordRequest();
        DoctorBaseInfoRequest doctorBaseInfoVO = BeanUtil.toBean(doctorInfoRequest.getDoctorAuthDetailsVO(), DoctorBaseInfoRequest.class);
        LicenceVO emCard = Optional.ofNullable(doctorBaseInfoVO.getEmCard()).orElse(new LicenceVO());
        emCard.setUrls(splitUrl(emCard.getUrls()));
        LicenceVO medical = Optional.ofNullable(doctorBaseInfoVO.getMedical()).orElse(new LicenceVO());
        medical.setUrls(splitUrl(medical.getUrls()));
        DoctorBaseInfoRequest oldDoctorBaseInfoVO = BeanUtil.toBean(doctorAuditDetailsVO, DoctorBaseInfoRequest.class);
        //职称
        if (doctorBaseInfoVO.getTitleId() != null) {
            doctorBaseInfoVO.setTitleName(DoctorTitleEnum.getMsgByCode(doctorBaseInfoVO.getTitleId()));
        }
        //科室
        if (doctorBaseInfoVO.getDepartmentId() != null) {
            Department department = departmentMapper.selectById(doctorBaseInfoVO.getDepartmentId());
            if (department != null) {
                doctorBaseInfoVO.setDepartmentName(department.getName());
            }
        }
        //执业证书编码
        if (StrUtil.isNotEmpty(doctorBaseInfoVO.getMedical().getNumber())) {
            doctorBaseInfoVO.setMedicalLicenseNumber(doctorBaseInfoVO.getMedical().getNumber());
        }
        if (StrUtil.isNotEmpty(oldDoctorBaseInfoVO.getMedical().getNumber())) {
            oldDoctorBaseInfoVO.setMedicalLicenseNumber(oldDoctorBaseInfoVO.getMedical().getNumber());
        }
        doctorAuthRecordRequest.setDoctorBaseInfoVO(doctorBaseInfoVO);
        doctorAuthRecordRequest.setOldDoctorBaseInfoVO(oldDoctorBaseInfoVO);
        doctorAuthRecordRequest.setAuditRecord(doctorInfoRequest.getAuditRecord());
        this.doctorFeignClient.authAuditNew(doctorAuthRecordRequest);
    }

    private String getLicencePath(Long doctorId, Integer type) {
        Map<Integer, String> licencePathMap = Collections.unmodifiableMap(new HashMap<Integer, String>() {
            {
                this.put(Licence.DOCTOR_LICENCE_TYPE_AVATAR, "/" + fileBasePrefix + "/doctor/images/photo/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_MEDICAL, "/" + fileBasePrefix + "/doctor/images/vocatecer/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_IDCARD, "/" + fileBasePrefix + "/doctor/images/idCard/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, "/" + fileBasePrefix + "/doctor/images/certificateLicence/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_SIGNATURE, "/" + fileBasePrefix + "/recommend/images/seal/dr/%d/");
                this.put(Licence.DOCTOR_LICENCE_CONTRACT, "/" + fileBasePrefix + "/doctor/images/contract/%d/");
                this.put(Licence.DOCTOR_RESOURCE_BITS, "/" + fileBasePrefix + "/doctor/images/resource/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_EMCARD, "/" + fileBasePrefix + "/doctor/images/emcard/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_TITLECERTIFICATE, "/" + fileBasePrefix + "/doctor/images/titleCertificate/%d/");
            }
        });
        return String.format(licencePathMap.get(type), doctorId);
    }

    private String getLicenceUrl(Long doctorId, Integer type, String fileName) {
        String imgHost = DictUtil.getNameByTypeAndCode("img_host_type", "1");
        Map<Integer, String> licenceUrlMap = Collections.unmodifiableMap(new HashMap<Integer, String>() {
            {
                this.put(Licence.DOCTOR_LICENCE_TYPE_AVATAR, imgHost + "/doctor/images/photo/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_MEDICAL, imgHost + "/doctor/images/vocatecer/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_IDCARD, imgHost + "/doctor/images/idCard/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, imgHost + "/doctor/images/certificateLicence/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_SIGNATURE, imgHost + "/recommend/images/seal/dr/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_CONTRACT, imgHost + "/doctor/images/contract/%d/%s");
                this.put(Licence.DOCTOR_RESOURCE_BITS,  imgHost + "/doctor/images/resource/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_EMCARD,  imgHost + "/doctor/images/emcard/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_TITLECERTIFICATE,  imgHost + "/doctor/images/titleCertificate/%d/%s");
            }
        });
        return String.format(licenceUrlMap.get(type), doctorId, fileName);
    }

    private LicenceVO buildLicenceVo(Licence licence) {
        if (licence == null) {
            return null;
        }
        List<String> urls = Splitter.on(',').splitToList(Optional.ofNullable(licence.getUrl()).orElse(""));
        return new LicenceVO().setNumber(licence.getNumber())
                .setSubType(licence.getSubType())
                .setUrls(urls)
                .setValidStartTime(licence.getValidStartTime())
                .setValidEndTime(licence.getValidEndTime());
    }

    private QueryWrapper<DoctorPageVO> buildEntityWrapper(PageParamsVO pageParamsVO, DoctorPageVO doctorPageVO) {
        QueryWrapper<DoctorPageVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        Long id = doctorPageVO.getId();
        entityWrapper.eq(id != null, "t.id", id);
        String doctorId = doctorPageVO.getDoctorId();
        entityWrapper.like(StrUtil.isNotEmpty(doctorId), "t.id", doctorId);
        Integer status = doctorPageVO.getStatus();
        entityWrapper.eq(status != null, "t.status", status);
        Integer recordStatus = doctorPageVO.getRecordStatus();
        entityWrapper.eq(recordStatus != null, "t.record_status", recordStatus);
        entityWrapper.eq(doctorPageVO.getAccountStatus() != null, "t.account_status", doctorPageVO.getAccountStatus());
        Integer recordPlatformStatus = doctorPageVO.getRecordPlatformStatus();
        entityWrapper.eq(recordPlatformStatus != null, "ru.status", recordPlatformStatus);
        String name = doctorPageVO.getName();
        entityWrapper.like(StringUtils.isNotBlank(name), "t.name", name);
        String phone = doctorPageVO.getPhone();
        entityWrapper.eq(StringUtils.isNotBlank(phone), "t.encrypt_mobile", DataDesensitizationUtils.encrypt(phone,encryptKey));
        String health = doctorPageVO.getHealth();
        entityWrapper.eq(StringUtils.isNotBlank(health), "ru.health", health);
        String education = doctorPageVO.getEducation();
        entityWrapper.eq(StringUtils.isNotBlank(education), "ru.education", education);
        entityWrapper.eq(ObjectUtil.isNotNull(doctorPageVO.getUcUserId()), "t.uc_user_id", doctorPageVO.getUcUserId());

        // 认证资料状态
        entityWrapper.eq(null != doctorPageVO.getAuthDataStatus(), "t.auth_data_status", doctorPageVO.getAuthDataStatus());

        // 备案资料状态
        entityWrapper.eq(null != doctorPageVO.getRecordDataStatus(), "t.record_data_status", doctorPageVO.getRecordDataStatus());

        //
        entityWrapper.in(CharSequenceUtil.isNotEmpty(doctorPageVO.getErpId()), "t.id", doctorPageVO.getDoctorIdList());

        entityWrapper.in(CollUtil.isNotEmpty(doctorPageVO.getDoctorUcIdList()), "t.uc_user_id", doctorPageVO.getDoctorUcIdList());

        // 执业医院
        entityWrapper.eq(null != doctorPageVO.getHospitalId(), "t.hospital_id", doctorPageVO.getHospitalId());

        // 临时注销
        entityWrapper.eq(null != doctorPageVO.getIsCancel(), "t.is_cancel", doctorPageVO.getIsCancel());

        //身份证到期时间
        entityWrapper.le(Objects.nonNull(doctorPageVO.getIdentityCardEndTime()), "TIMESTAMPDIFF(DAY,CURRENT_TIMESTAMP,dl.valid_end_time)", doctorPageVO.getIdentityCardEndTime());

        Integer agencyId = doctorPageVO.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("dr.agency_id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("dr.agency_id",agencyId);
            }
        }
        String idCard = doctorPageVO.getIdCard();
        entityWrapper.eq(StringUtils.isNotBlank(idCard), "  dl.number", idCard);
        return entityWrapper;
    }

    /**
     * 根据doctorId获取会话信息，两个表比较大，避免join
     * @param doctorId 医生ID
     * @return
     */
    private List<ConsultSessionVO> getByDoctorId(Long doctorId) {
        if (null == doctorId) {
            return Collections.emptyList();
        }

        List<DrMessageConsultOrder> sessionIdAndPriceList = drMessageConsultOrderMapper.getSessionIdAndPriceByDoctorId(doctorId);
        Map<Long, Integer> sessionIdAndPriceMap = sessionIdAndPriceList.stream()
                .collect(Collectors.toMap(DrMessageConsultOrder::getConsultSessionId
                        , price -> Optional.of(price).map(DrMessageConsultOrder::getPrice).orElse(0)
                        , (v1, v2) -> v2));

        List<ConsultSessionVO> consultSessionVOList = consultSessionMapper.getByDoctorId(doctorId);

        if (!CollectionUtils.isEmpty(consultSessionVOList)) {
            consultSessionVOList.forEach(consultSession -> consultSession.setCost(Optional.ofNullable(sessionIdAndPriceMap.get(consultSession.getId())).orElse(0)));
        }
        return consultSessionVOList;
    }

    private List<String> splitUrl(List<String> pathUrl) {
        List<String> result = new ArrayList<>();
        if (CollUtil.isNotEmpty(pathUrl)) {
            for (String url : pathUrl) {
                result.add(url.substring(prefixUrl.length()));
            }
        }
        return result;
    }

    @Override
    public List<com.drstrong.health.user.vo.doctor.DoctorVO> selectByDoctorIdList(List<String> doctorIds) {
        // 过滤出只包含数字的doctorId
        List<Long> validDoctorIds = doctorIds.stream()
                .filter(doctorId -> doctorId.matches("\\d+"))
                .map(Long::parseLong)
                .collect(Collectors.toList());

        if (validDoctorIds.isEmpty()) {
            return Collections.emptyList();
        }
        com.drstrong.health.common.model.Result<List<com.drstrong.health.user.vo.doctor.DoctorVO>> result = doctorFacade.selectByDoctorIdList(validDoctorIds);
        return result.isSuccess() && CollectionUtil.isNotEmpty(result.getData()) ? result.getData() : Collections.emptyList();
    }

    @Override
    public List<DoctorDetailsVO> details(List<Long> doctorIds) {
        if (CollUtil.isEmpty(doctorIds)) {
            return Lists.newArrayList();
        }
        //获取医生基本信息
        List<DoctorBaseInfoVO> doctorBaseInfoVOS = this.baseMapper.getDoctorBaseInfos(doctorIds);
        doctorBaseInfoVOS.forEach(d -> {
            //职称
            if (d.getTitleId() != null) {
                if (YesNoEnum.isYes(d.getTitleTemporary())) {
                    d.setTitleId(d.getTitleId() * 10 + d.getTitleTemporary());
                }
                d.setTitleName(DoctorTitleEnum.getMsgByCode(d.getTitleId()));
            }
        });
        Map<Long, DoctorBaseInfoVO> doctorBaseInfoMap = doctorBaseInfoVOS.stream().collect(Collectors.toMap(DoctorBaseInfoVO::getId, e -> e));
        //获取医生证件信息
        List<Licence> licenceVOs = this.licenceMapper.getLicenceByIds(doctorIds);
        Map<Long, List<Licence>> doctorLicencesMap = licenceVOs.stream().collect(Collectors.groupingBy(Licence::getDoctorId));
        //处理医生证件
        List<DoctorLicenceVO> vos = new ArrayList<>();
        doctorLicencesMap.forEach((doctorId, lic) -> {
            Map<Integer, Licence> licenceMap = lic.stream().collect(Collectors.toMap(Licence::getType, e -> e));
            DoctorLicenceVO doctorLicenceVO = new DoctorLicenceVO();
            doctorLicenceVO.setDoctorId(doctorId);
            doctorLicenceVO.setIdCard(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_IDCARD)));
            doctorLicenceVO.setTitleCertificate(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_TITLECERTIFICATE)));
            doctorLicenceVO.setQualificationCertificate(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE)));
            vos.add(doctorLicenceVO);
            //工作证，医师执业证
            DoctorBaseInfoVO doctorBaseInfoVO = doctorBaseInfoMap.get(doctorId);
            doctorBaseInfoVO.setEmCard(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_EMCARD)));
            doctorBaseInfoVO.setMedical(this.buildLicenceVo(licenceMap.get(Licence.DOCTOR_LICENCE_TYPE_MEDICAL)));
        });
        Map<Long, DoctorLicenceVO> doctorLicenceMap = vos.stream().collect(Collectors.toMap(DoctorLicenceVO::getDoctorId, e -> e));

        //获取银行卡信息
        List<BankCard> allDoctorBankCards = this.bankCardMapper.getBankCardInfoByDoctorIds(doctorIds);
        Map<Long, List<BankCard>> doctorBankCardMap = allDoctorBankCards.stream().collect(Collectors.groupingBy(BankCard::getUserId));
        Map<Long, List<BankCardVO>> doctorBankCardVOMap = doctorBankCardMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> {
                            Long doctorId = entry.getKey();
                            return entry.getValue().stream()
                                    .map(bankCard -> BankCardVO.builder()
                                            .bankCardId(bankCard.getId())
                                            .doctorId(doctorId)
                                            .name(doctorBaseInfoMap.get(doctorId).getName())
                                            .bankName(bankCard.getBankName())
                                            .branch(bankCard.getBranch())
                                            .color("")
                                            .isDefault(0)
                                            .longNum(bankCard.getBankCardNum())
                                            .build())
                                    .collect(Collectors.toList());
                        }
                ));
        List<DoctorDetailsVO> doctorDetailsVOS = new ArrayList<>();
        doctorBaseInfoVOS.forEach(d -> {
            DoctorDetailsVO doctorDetailsVO = new DoctorDetailsVO();
            doctorDetailsVO.setDoctorId(d.getId());
            doctorDetailsVO.setUcUserId(d.getUcUserId());
            doctorDetailsVO.setBaseInfo(d);
            doctorDetailsVO.setLicences(doctorLicenceMap.get(d.getId()));
            doctorDetailsVO.setBankcards(doctorBankCardVOMap.get(d.getId()));
            doctorDetailsVOS.add(doctorDetailsVO);
        });
        return doctorDetailsVOS;
    }
}
