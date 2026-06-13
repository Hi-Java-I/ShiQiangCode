package com.drstrong.health.user.handler;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.BdAccompanyExtInfoTypeEnum;
import com.drstrong.health.common.enums.BdAccompanyPatientStatusEnum;
import com.drstrong.health.common.enums.BdAccompanySourceEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.*;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.AmrRelationPrescriptionVO;
import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.drstrong.health.user.dao.BsUserInfoDao;
import com.drstrong.health.user.dto.request.OldOrNewPatientRequest;
import com.drstrong.health.user.dto.request.remarkInfo.SetRemarkRequest;
import com.drstrong.health.user.entity.BsUserInfoEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.remote.AssistantRemotePlus;
import com.drstrong.health.user.remote.B2cRemotePlus;
import com.drstrong.health.user.remote.EmrRemotePlus;
import com.drstrong.health.user.remote.RecomFeignPlus;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.remark.IRemarkInfoService;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.vo.OldOrNewPatientVO;
import com.drstrong.health.user.vo.ShippingInfoVO;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuyi
 */
@Component
@Slf4j
public class CommonBdAccompanyDealHandler {

    @Resource
    private AssistantRemotePlus assistantRemotePlus;

    @Resource
    private IUcUserService ucUserService;

    @Resource
    private B2cRemotePlus b2cRemotePlus;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IRemarkInfoService remarkInfoService;

    @Resource
    private BsUserInfoDao bsUserInfoDao;

    @Resource
    private EmrRemotePlus emrRemotePlus;

    @Resource
    private IPatientService patientService;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    private static final List<Integer> SMARK_SOURCE_LIST = Arrays.asList(
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_DETAIL_CODE.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE.getValue()
    );

    /**
     * 患者端-bd陪诊来源公共处理
     *
     * @param req
     * @return
     */
    public Result<Void> patientCommonHandle(PatientCommonHandleReq req) {
        log.info("患者端-bd陪诊/用药建议来源公共处理入参：{}", JSONObject.toJSONString(req));
        Ensure.that(req).isNotNull().orThrowBusinessException("入参不能为空");
        Ensure.that(req.getPhone()).isNotNullOrEmpty().orThrowBusinessException("手机号不能为空");
        Ensure.that(req.getPatientUcUserId()).isNotNull().orThrowBusinessException("患者ucid不能为空");

        //1、基本信息获取
        Long doctorId = doctorService.getDoctorIdByUcDoctorId(req.getDoctorUcId());
        UcUserEntity user = ucUserService.getById(req.getPatientUcUserId());
        Result<PatientVO> patientVOResult = patientService.selectOneByUcUserId(req.getPatientUcUserId());
        PatientVO patientVO = Optional.ofNullable(patientVOResult).map(Result::getData).orElse(null);
        if (Objects.isNull(patientVO)) {
            throw new BusinessException("患者信息不存在");
        }

        log.info("患者端-bd陪诊/用药建议来源公共处理：来源:{}", req.getSource());
        UcUserSourceEnum sourceEnum = UcUserSourceEnum.getByValue(req.getSource());
        if (sourceEnum == null) {
            log.error("未知来源类型: {}", req.getSource());
            return Result.failed("未知来源类型");
        }

        //2、处理来源
        switch (sourceEnum) {
            case WECHAT_DOCTOR_CODE:
            case WECHAT_PATIENT_DOCTOR_CODE:
            case WECHAT_BD_ACCOMPANY_DOCTOR_CODE:
            case BD_SMS_REGISTER_LINK:

                log.info("患者端-bd陪诊来源公共处理-扫码来源处理");
                //不存在加入陪诊列表，存在就更新信息
                BdAccompanyQueryRes bdAccompanyQueryRes = getBdAccompanyInfo(req, doctorId);
                scanBindDeal(req, bdAccompanyQueryRes, doctorId, patientVO, user);
                break;

            case WECHAT_BD_PAYMENT_DOCTOR_CODE:
            case BD_PAYMENT_LINK:

                log.info("患者端-bd陪诊来源公共处理-支付来源处理");
                BdAccompanyQueryRes bdAccompanyInfo = assistantRemotePlus.getBdAccompanyByPrescriptionSn(req.getPrescriptionSn());
                //场景一：无ucid患者需要合并预病历并全部认领
                //场景二：一开始无ucId开具预病历，后续有ucid患者需要合并预病历并全部认领
                //按照创建顺序依次创建预约单，并认领
                if (Objects.nonNull(bdAccompanyInfo)) {
                    log.info("patientReceiveUpdateAccompany 获取陪诊患者信息:{}", JSONObject.toJSONString(bdAccompanyInfo));

                    List<Long> existAccompanyIds = getExistAccompanyIds(req, bdAccompanyInfo, doctorId);

                    //处方认领
                    if (patientReceivePrescription(req, existAccompanyIds)) {

                        //合并预病历
                        margeAdvanceMedicalRecord(bdAccompanyInfo, existAccompanyIds);

                        //更新手机号和ucId
                        updatePhone(req, existAccompanyIds);

                        //同步备注
                        scanBindDeal(req, bdAccompanyInfo, doctorId, patientVO, user);

                    }

                }

                break;

            case PATIENT_MEDICATION_ADVICE_DETAIL_CODE:
            case PATIENT_MEDICATION_ADVICE_LINK:
            case PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE:

                log.info("患者端-用药建议详情来源公共处理");
                recomFeignPlus.patientReceivePrescription(req);
                break;

            default:
                log.info("患者端-bd陪诊/用药建议来源公共处理：其他来源不做处理");
                break;
        }

        return Result.success();
    }

    private void margeAdvanceMedicalRecord(BdAccompanyQueryRes bdAccompanyInfo, List<Long> existAccompanyIds) {
        //陪诊id不一致，则需要合并预病历并更新手机号
        if (existAccompanyIds.size() > 1 && !bdAccompanyInfo.getId().equals(existAccompanyIds.get(0))) {
            log.info("patientReceiveUpdateAccompany 存在手机号相同的需要合并");
            //相同就诊日期存在相同手机号的患者，需要合并处理
            Result<Void> margeResult = recomFeignPlus.margeAdvanceMedicalRecord(existAccompanyIds);
            if (margeResult.isSuccess()) {
                log.info("patientReceiveUpdateAccompany 患者合并成功");
                //删除accompanyPatientsRecordIds中除了首个的其他患者
                List<Long> deleteIds = existAccompanyIds.subList(1, existAccompanyIds.size());
                if (CollUtil.isNotEmpty(deleteIds)) {
                    assistantRemotePlus.deleteAccompanyByIds(deleteIds);
                }
            }
        }
    }

    private List<Long> getExistAccompanyIds(PatientCommonHandleReq req, BdAccompanyQueryRes bdAccompanyInfo, Long doctorId) {
        Date visitTime = bdAccompanyInfo.getVisitTime();
        BdAccompanyQueryReq bdReq = new BdAccompanyQueryReq();
        bdReq.setDoctorId(doctorId);
        bdReq.setStartDate(visitTime.toString());
        bdReq.setEndDate(visitTime.toString());
        bdReq.setPhone(req.getPhone());
        List<BdAccompanyQueryRes> queryRes = assistantRemotePlus.queryAccompanyInfo(bdReq);
        List<Long> existAccompanyIds = queryRes.stream().map(BdAccompanyQueryRes::getId).collect(Collectors.toList());
        //需要把res的id加到existAccompanyIds中
        existAccompanyIds.add(bdAccompanyInfo.getId());
        return existAccompanyIds;
    }

    private void updatePhone(PatientCommonHandleReq req, List<Long> existAccompanyIds) {
        //更新手机号
        OldOrNewPatientRequest oldOrNewPatientRequest = new OldOrNewPatientRequest();
        oldOrNewPatientRequest.setPhone(req.getPhone());
        oldOrNewPatientRequest.setUcDoctorId(req.getDoctorUcId());
        OldOrNewPatientVO oldOrNewPatientVO = assistantRemotePlus.getPatientInfoByPhone(oldOrNewPatientRequest);
        BdAccompanyUpdateReq updateReq = new BdAccompanyUpdateReq();
        updateReq.setId(existAccompanyIds.get(0));
        updateReq.setPhone(req.getPhone());
        updateReq.setPatientUcUserId(oldOrNewPatientVO.getUcPatientId());
        assistantRemotePlus.updatePhone(updateReq);
    }

    private boolean patientReceivePrescription(PatientCommonHandleReq req, List<Long> existAccompanyIds) {
        List<AmrRelationPrescriptionVO> amrRelationPrescriptions = recomFeignPlus.getPrescriptionSnListByAccompanyPatientsRecordIds(existAccompanyIds);
        boolean receiveSuccess = false;

        List<AmrRelationPrescriptionVO> unReceived = amrRelationPrescriptions.stream()
                .filter(p -> p.getReceiveState() == 0)
                .sorted(Comparator.comparing(AmrRelationPrescriptionVO::getCreatedAt))
                .collect(Collectors.toList());

        log.info("未认领的处方：{}", JSON.toJSONString(unReceived));
        for (AmrRelationPrescriptionVO pvo : unReceived) {
            PatientCommonHandleReq request = new PatientCommonHandleReq();
            BeanUtil.copyProperties(req, request);
            request.setPrescriptionSn(pvo.getPrescriptionSn());

            Result<Void> result = recomFeignPlus.patientReceivePrescription(request);
            if (result.isSuccess()) {
                receiveSuccess = true;
            } else {
                log.error("[患者端-bd陪诊来源公共处理:patientReceivePrescription]入参：{}，返参：{}", JSON.toJSONString(request), JSON.toJSONString(result));
            }
        }

        return receiveSuccess;
    }

    private BdAccompanyQueryRes getBdAccompanyInfo(PatientCommonHandleReq req, Long doctorId) {
        BdAccompanyQueryReq bdAccompanyQueryReq = new BdAccompanyQueryReq();
        bdAccompanyQueryReq.setPhone(req.getPhone());
        bdAccompanyQueryReq.setStartDate(DateUtil.beginOfDay(req.getScanTime()).toString());
        bdAccompanyQueryReq.setEndDate(DateUtil.endOfDay(req.getScanTime()).toString());
        bdAccompanyQueryReq.setDoctorId(doctorId);
        BdAccompanyQueryRes bdAccompanyQueryRes = assistantRemotePlus.findBdAccompanyOneByPhone(bdAccompanyQueryReq);
        return bdAccompanyQueryRes;
    }

    private void scanBindDeal(PatientCommonHandleReq req, BdAccompanyQueryRes bdAccompanyQueryRes, Long doctorId, PatientVO patientVO, UcUserEntity user) {
        if (Objects.isNull(bdAccompanyQueryRes)) {
            //新增患者到陪诊列表
            log.info("患者端-bd陪诊来源公共处理：新增患者到陪诊列表");
            addBdAccompanyPatient(req, doctorId, patientVO);
        } else {

            //更新患者信息
            log.info("患者端-bd陪诊来源公共处理：更新患者信息 bdAccompanyQueryRes:{}-user:{}", bdAccompanyQueryRes, user);
            updateBdAccompanyPatient(bdAccompanyQueryRes, user);

            List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList = bdAccompanyQueryRes.getBdAccompanyExtInfoVOList();
            log.info("患者端-bd陪诊来源公共处理：同步备注:{}", JSONObject.toJSONString(bdAccompanyExtInfoVOList));

            if (CollUtil.isNotEmpty(bdAccompanyExtInfoVOList)) {
                List<Long> extIds = new ArrayList<>();
                BdAccompanyExtInfoVO remarkInfo = bdAccompanyExtInfoVOList.stream()
                        .filter(x -> x.getExtInfoType().equals(BdAccompanyExtInfoTypeEnum.SYNERGY_REMARK.getType()))
                        .findFirst().orElse(null);
                if (remarkInfo != null && remarkInfo.getIsSync() == 0) {
                    //同步备注
                    BdUserRemarkUpdateRequest synergyRemark = remarkInfo.getSynergyRemark();
                    synergyRemark.setBeRemarkUserId(patientVO.getUcUserId());
                    synergyRemark.setBeRemarkId(patientVO.getId());
                    remarkInfo.setSynergyRemark(synergyRemark);
                    syncRemark(remarkInfo);
                    extIds.add(remarkInfo.getId());
                }

                //地址和诊疗记录无需同步

                //更新扩展信息同步状态
                updateBdAccompanyExtInfoSyncStatusByIds(extIds);
            }


        }
    }

    private void updateBdAccompanyExtInfoSyncStatusByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        assistantRemotePlus.updateBdAccompanyExtInfoSyncStatusByIds(ids);
    }

    private void syncSupplementMedicalRecord(BdAccompanyQueryRes bdAccompanyQueryRes, List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList, UcUserEntity user) {
        BdAccompanyExtInfoVO remarkInfo = bdAccompanyExtInfoVOList.stream()
                .filter(b -> BdAccompanyExtInfoTypeEnum.TREATMENT_RECORD.getType().equals(b.getExtInfoType()))
                .findFirst()
                .orElse(null);
        if (Objects.nonNull(remarkInfo)
                && Objects.nonNull(bdAccompanyQueryRes.getPatientStatus())
                && bdAccompanyQueryRes.getPatientStatus() < BdAccompanyPatientStatusEnum.CONFIRMED_REVISIT.getCode()) {
            BdSupplementMedicalRecordDTO supplementMedicalRecordDTO = remarkInfo.getSupplementMedicalRecordDTO();
            Result<PatientVO> patientVOResult = patientService.selectOneByUcUserId(user.getId());
            PatientVO patientVO = Optional.ofNullable(patientVOResult).map(Result::getData).orElse(null);
            log.info("syncSupplementMedicalRecord patientVO:{}", JSONObject.toJSONString(patientVO));
            if (Objects.nonNull(patientVO)) {
                supplementMedicalRecordDTO.setPatientId(patientVO.getId());
                supplementMedicalRecordDTO.setRole(AccountTypeEnum.ASSISTANT.getValue());
                supplementMedicalRecordDTO.setBdUserUcId(bdAccompanyQueryRes.getBdUcUserId());
                supplementMedicalRecordDTO.setUcPatientId(String.valueOf(user.getId()));
                emrRemotePlus.supplementMedicalRecordNotAuth(supplementMedicalRecordDTO);
            }
        }
    }

    private void syncAddress(List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList, UcUserEntity user) {
        List<BdShippingInfoParamVO> addressInfos = bdAccompanyExtInfoVOList.stream()
                .filter(b -> BdAccompanyExtInfoTypeEnum.ADDRESS.getType().equals(b.getExtInfoType()))
                .map(BdAccompanyExtInfoVO::getShippingInfoParamVO)
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(addressInfos)) {
            Map<Long, List<ShippingInfoVO>> patientAddressMap = b2cRemotePlus.getPatientAddressMap(Collections.singletonList(user.getId()));
            List<ShippingInfoVO> shippingInfoVOS = patientAddressMap.getOrDefault(user.getId(), new ArrayList<>());
            addressInfos.forEach(tempAddress -> {
                // 构造临时地址特征字符串（包含关键比对字段）
                String tempAddressFeature = tempAddress.getReceiver() + tempAddress.getPhone()
                        + tempAddress.getProvince() + tempAddress.getCity()
                        + tempAddress.getCounty() + tempAddress.getAddr();

                // 验证是否已存在相同地址
                boolean exists = shippingInfoVOS.stream()
                        .map(existingAddress -> existingAddress.getReceiver() + existingAddress.getPhone()
                                + existingAddress.getProvince() + existingAddress.getCity()
                                + existingAddress.getCounty() + existingAddress.getAddr())
                        .anyMatch(existingFeature -> existingFeature.equals(tempAddressFeature));

                // 不存在则新增地址
                if (!exists) {
                    BdShippingInfoParamVO newAddress = getBdShippingInfoParamVO(user, tempAddress);

                    // 调用远程接口保存地址
                    b2cRemotePlus.saveShippingInfo(newAddress);
                }
            });
        }
    }

    private static BdShippingInfoParamVO getBdShippingInfoParamVO(UcUserEntity user, BdShippingInfoParamVO tempAddress) {
        BdShippingInfoParamVO newAddress = new BdShippingInfoParamVO();
        newAddress.setUcUserId(String.valueOf(user.getId()));
        newAddress.setReceiver(tempAddress.getReceiver());
        newAddress.setPhone(tempAddress.getPhone());
        newAddress.setProvince(tempAddress.getProvince());
        newAddress.setCity(tempAddress.getCity());
        newAddress.setCounty(tempAddress.getCounty());
        newAddress.setAddr(tempAddress.getAddr());
        newAddress.setCityId(tempAddress.getCityId());
        newAddress.setZipcode(tempAddress.getZipcode());
        // 默认设置为非默认地址
        newAddress.setDefaultAddr(0);
        newAddress.setAddSource(1);
        return newAddress;
    }

    private void syncRemark(BdAccompanyExtInfoVO remarkInfo) {
        if (Objects.nonNull(remarkInfo)) {
            BdUserRemarkUpdateRequest synergyRemark = remarkInfo.getSynergyRemark();

            BsUserInfoEntity userInfoEntity = bsUserInfoDao.getBdByUcUserId(synergyRemark.getRemarkUserId());
            //其他备注
            SetRemarkRequest remarkRequest = new SetRemarkRequest();
            remarkRequest.setRemarkId(userInfoEntity.getUcUserId());
            remarkRequest.setRemarkPersonType(synergyRemark.getRemarkUserType());
            remarkRequest.setBeRemarkId(synergyRemark.getBeRemarkId());
            remarkRequest.setBeRemarkUcUserId(synergyRemark.getBeRemarkUserId());
            remarkRequest.setBeRemarkContent(synergyRemark.getRemark());
            remarkRequest.setBeRemarkType(2);
            remarkRequest.setBeRemarkPersonType(synergyRemark.getBeRemarkUserType());
            remarkRequest.setBusinessId(synergyRemark.getBusinessId());
            remarkRequest.setChangedAt(synergyRemark.getChangedAt());
            remarkInfoService.bdRemarkPatientNotAuth(remarkRequest);

            // 协同备注
            SetRemarkRequest synergyRequest = BeanUtil.toBean(remarkRequest, SetRemarkRequest.class);
            synergyRequest.setRemarkPersonType(synergyRemark.getRemarkUserType());
            synergyRequest.setBeRemarkContent(synergyRemark.getSynergyRemark());
            synergyRequest.setBeRemarkType(3);
            synergyRequest.setChangedAt(synergyRemark.getChangedAt());
            remarkInfoService.bdRemarkPatientNotAuth(synergyRequest);
        }
    }

    private void updateBdAccompanyPatient(BdAccompanyQueryRes bdAccompanyQueryRes, UcUserEntity user) {
        BdAccompanyUpdateReq bdAccompanyUpdateReq = new BdAccompanyUpdateReq();
        bdAccompanyUpdateReq.setId(bdAccompanyQueryRes.getId());
        bdAccompanyUpdateReq.setPatientUcUserId(user.getId());
        assistantRemotePlus.updateBdAccompany(bdAccompanyUpdateReq);
    }

    private void addBdAccompanyPatient(PatientCommonHandleReq req, Long doctorId, PatientVO patientVO) {
        BdAccompanySaveReq bdAccompanySaveReq = new BdAccompanySaveReq();
        bdAccompanySaveReq.setPhone(req.getPhone());
        bdAccompanySaveReq.setVisitTime(new Date());
        bdAccompanySaveReq.setDoctorId(doctorId);
        bdAccompanySaveReq.setScanTime(req.getScanTime());
        bdAccompanySaveReq.setSaveType(BdAccompanySourceEnum.SCAN_INPUT.getCode());
        //患者平台信息
        bdAccompanySaveReq.setPatientUcUserId(patientVO.getUcUserId());
        bdAccompanySaveReq.setPatientName(StrUtil.isBlank(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName());
        bdAccompanySaveReq.setAge(patientVO.getAge());
        bdAccompanySaveReq.setGender(patientVO.getGender());
        bdAccompanySaveReq.setIdCard(patientVO.getIdCard());
        bdAccompanySaveReq.setPerfectInfo(StrUtil.isNotEmpty(patientVO.getName()));
        assistantRemotePlus.scanAddBdAccompany(bdAccompanySaveReq);
    }


    public BdAccompanyQueryRes getPatientAccompanyInfo(BdAccompanyQueryReq req) {
        log.info("getPatientAccompanyInfo 入参:{}", JSONObject.toJSONString(req));
        Ensure.that(req).isNotNull().orThrowBusinessException("参数不能为空");
        Ensure.that(req.getDoctorId()).isNotNull().orThrowBusinessException("医生id不能为空");
        Ensure.that(req.getPhone()).isNotNullOrEmpty().orThrowBusinessException("手机号不能为空");
        return assistantRemotePlus.findBdAccompanyOneByPhone(req);
    }

    public Result<BdAccompanyQueryRes> getPatientAccompanyInfoFromMini(BdAccompanyQueryReq req, Long operatorId) {
        log.info("getPatientAccompantInfoFromMini req:{}", req);
        Ensure.that(req).isNotNull().orThrowBusinessException("请求参数不能为空");
        Ensure.that(req.getDoctorId()).isNotNull().orThrowBusinessException("医生id不能为空");
        //前端传入的doctorId实际为ucDoctorId需要转化
        req.setDoctorId(doctorService.getDoctorIdByUcDoctorId(req.getDoctorId()));
        UserVO userPhone = ucUserService.getUserPhoneById(operatorId);
        log.info("getPatientAccompantInfoFromMini userPhone:{}", userPhone);
        if (Objects.isNull(userPhone) || StrUtil.isEmpty(userPhone.getPhone())) {
            return Result.success();
        }
        req.setPhone(userPhone.getPhone());
        BdAccompanyQueryRes bdAccompanyOneByPhone = assistantRemotePlus.findBdAccompanyOneByPhone(req);
        return Result.success(bdAccompanyOneByPhone);
    }

    /**
     * 发送处方时建立医患绑定关系时同步备注
     *
     * @param bdAccompanyExtInfoVOList
     */
    public Result<Void> syncRemarkFromRecom(List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList) {
        log.info("syncRemarkFromRecom bdAccompanyExtInfoVOList:{}", bdAccompanyExtInfoVOList);
        List<Long> extIds = new ArrayList<>();
        BdAccompanyExtInfoVO remarkInfo = bdAccompanyExtInfoVOList.stream()
                .filter(x -> x.getExtInfoType().equals(BdAccompanyExtInfoTypeEnum.SYNERGY_REMARK.getType()))
                .findFirst().orElse(null);
        if (remarkInfo != null && remarkInfo.getIsSync() == 0) {
            //同步备注
            syncRemark(remarkInfo);
            extIds.add(remarkInfo.getId());
        }
        //更新扩展信息同步状态
        updateBdAccompanyExtInfoSyncStatusByIds(extIds);
        return Result.success();
    }

    public Result<Void> patientCommonHandleRefresh(PatientCommonHandleReq req) {
        log.info("patientCommonHandleRefresh req:{}", req);
        if (!SMARK_SOURCE_LIST.contains(req.getSource())){
            log.info("非智能处方来源，不处理");
            return Result.success();
        }
        Ensure.that(req).isNotNull().orThrowBusinessException("请求参数不能为空");
        Ensure.that(req.getSource()).isNotNull().orThrowBusinessException("来源不能为空");
        Ensure.that(req.getDoctorUcId()).isNotNull().orThrowBusinessException("医生id不能为空");
        Ensure.that(req.getPrescriptionSn()).isNotNullOrEmpty().orThrowBusinessException("处方编号不能为空");

        Long patientUcUserId = req.getPatientUcUserId();
        if (patientUcUserId == null || patientUcUserId == 0L) {
            patientUcUserId = UserUtil.getUserId();
        }
        UcUserEntity user = ucUserService.getById(patientUcUserId);
        req.setPhone(user.getMobile());
        req.setPatientUcUserId(patientUcUserId);
        req.setScanTime(new Date());
        return patientCommonHandle(req);
    }
}
