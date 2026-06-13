package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ThirdPartyRegisterMqMsg;
import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import com.drstrong.health.common.vo.doctor.BankCardVO;
import com.drstrong.health.common.vo.doctor.DoctorBaseInfoVO;
import com.drstrong.health.common.vo.doctor.DoctorDetailsVO;
import com.drstrong.health.common.vo.doctor.DoctorLicenceVO;
import com.drstrong.health.redis.utils.RedissLockUtil;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.enums.ThirdPartyRegisterExamineEnum;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.third.party.remote.api.digitalmarketing.common.DigitalMarketingRemoteApi;
import com.drstrong.health.user.config.properties.MqProperties;
import com.drstrong.health.user.dao.ThirdPartyUserStatusMapper;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorResponse;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.entity.ThirdPartyUserStatus;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.ActivityProjectTypeEnum;
import com.drstrong.health.user.handler.CommonThirdDealHandler;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.remote.CMSRemotePlus;
import com.drstrong.health.user.remote.ThirdPartySignRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.bank.IThirdPartyBankInfoService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.ucenter.IThirdPartyUserStatusService;
import com.drstrong.health.user.utils.QiWeiMessageUtil;
import com.drstrong.health.user.vo.ThirdPartyUserStatusVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/3/31 14:55
 * @ClassName: ThirdPartyUserStatusServiceImpl
 * @Description : 三方用户审核状态ServiceImpl
 */
@Service
@Slf4j
public class ThirdPartyUserStatusServiceImpl extends ServiceImpl<ThirdPartyUserStatusMapper, ThirdPartyUserStatus> implements IThirdPartyUserStatusService {

    @Resource
    private ThirdPartySignRemotePlus thirdPartySignRemotePlus;

    @Resource
    private QiWeiMessageUtil qiWeiMessageUtil;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private DigitalMarketingRemoteApi digitalMarketingRemoteApi;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqProperties mqProperties;

    @Resource
    private CMSRemotePlus cmsRemotePlus;

    @Resource
    private CommonThirdDealHandler commonThirdDealHandler;

    @Resource
    private IThirdPartyBankInfoService thirdPartyBankInfoService;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public void reviewUserStatus(String apiKey, List<ReviewUserStatusRequest> reviewUserStatusRequestList) {
        log.info("三方回调保存用户状态信息入参：apiKey:{}, reviewUserStatusRequestList:{}", apiKey, reviewUserStatusRequestList);
        // 通过API-KEY判断来自于健康之路还是慧医道
        if (CollectionUtil.isEmpty(reviewUserStatusRequestList)) {
            log.error("三方回调保存用户状态信息入参为空, apiKey:{}", apiKey);
            return;
        }
        ThirdPartyApiInformationVO apiInformationVO = thirdPartySignRemotePlus.getInfoByApiKey(apiKey);
        if (ObjectUtil.isNull(apiInformationVO)) {
            log.error("API-KEY解析失败，无法解析出正常的三方信息, apiKey:{}, reviewUserStatusRequestList:{}", apiKey, reviewUserStatusRequestList);
            return;
        }
        // 每一个电话对应一个医生信息，只会有一条有效记录(后续就是修改)
        Integer thirdPartyType = apiInformationVO.getThirdPartyFlag();
        List<String> phoneList = reviewUserStatusRequestList.stream().map(ReviewUserStatusRequest::getOwnerPhone).distinct().collect(Collectors.toList());
        // 批量查询
        Map<String, DoctorVO> doctorMap = doctorService.queryDoctorInfoListByPhoneList(phoneList)
                .stream()
                .collect(Collectors.toMap(DoctorVO::getPhone, Function.identity(), (v1, v2) -> v1));
        // 批量新增 or 修改
        reviewUserStatusRequestList.parallelStream().forEach(reviewUserStatusRequest -> {
            // 加分布式锁(确保三方和健康之间互不影响)
            String ownerPhone = reviewUserStatusRequest.getOwnerPhone();
            String lockKey = RedisKeyGenerator.getDigitalMarketingThirdPartyUserStatus(ownerPhone);
            boolean lockAcquired = false;
            try {
                if (RedissLockUtil.tryLock(lockKey,30,10)) {
                    lockAcquired = true;
                    // 添加独立的事务(同service方法调用)
                    transactionTemplate.execute(status -> {
                        try {
                            dealReviewUserStatusByLock(apiKey, reviewUserStatusRequest, thirdPartyType, doctorMap);
                            return Boolean.TRUE;
                        } catch (Exception e) {
                            // 标记回滚
                            status.setRollbackOnly();
                            throw new RuntimeException("三方回调保存用户状态信息 事务执行失败 e:", e);
                        }
                    });
                } else {
                    log.error("三方回调保存用户状态信息获取锁失败 thirdPartyType:{} ownerPhone:{}", thirdPartyType, ownerPhone);
                }
            } catch (Exception e) {
                log.error("三方回调保存用户状态信息报错 thirdPartyType:{} ownerPhone:{} e:", thirdPartyType, ownerPhone, e);
            } finally {
                // 释放锁时，先检查当前持有锁的线程是否是持有锁的线程
                if (lockAcquired) {
                    log.info("三方回调保存用户状态信息完成释放锁，thirdPartyType:{}, ownerPhone:{}", thirdPartyType, ownerPhone);
                    RedissLockUtil.unlock(lockKey);
                }
            }
        });
    }

    public void dealReviewUserStatusByLock(String apiKey, ReviewUserStatusRequest reviewUserStatusRequest, Integer thirdPartyType, Map<String, DoctorVO> doctorMap) {
        String ownerPhone = reviewUserStatusRequest.getOwnerPhone();
        Map<String, ThirdPartyUserStatus> thirdPartyUserStatusMap = queryUserStatusMapByPhone(thirdPartyType, ownerPhone);
        // 修改 or 新增数据
        ThirdPartyUserStatus thirdPartyUserStatus = thirdPartyUserStatusMap.computeIfAbsent(ownerPhone, k -> {
            ThirdPartyUserStatus newStatus = new ThirdPartyUserStatus();
            newStatus.setThirdPartyApiKey(apiKey);
            newStatus.setThirdPartyType(thirdPartyType);
            newStatus.setPhone(ownerPhone);
            return newStatus;
        });
        // 修改逻辑
        thirdPartyUserStatus.setChangedAt(new Date());
        thirdPartyUserStatus.setUserStatus(reviewUserStatusRequest.getOwnerStatus());
        thirdPartyUserStatus.setExamineRemark(StrUtil.isEmpty(reviewUserStatusRequest.getOwnerRemarks()) ? "" : reviewUserStatusRequest.getOwnerRemarks());
        // 预警触发逻辑
        if (shouldTriggerWarning(thirdPartyUserStatus, doctorMap)) {
            DoctorVO doctor = doctorMap.get(ownerPhone);
            log.info("三方回调保存用户状态信息，注册失败/审核失败导致企微报警，thirdPartyUserStatus:{}, doctor:{}", thirdPartyUserStatus, doctor);
            qiWeiMessageUtil.sendDigitalMarketingWarning(
                    ThirdPartyEnum.getDescriptionByValue(thirdPartyType),
                    doctor.getName(),
                    doctor.getId(),
                    StrUtil.isEmpty(doctor.getBdUserName()) ? "暂无" : doctor.getBdUserName(),
                    reviewUserStatusRequest.getOwnerRemarks()
            );
        }
        if (ObjectUtil.isNull(thirdPartyUserStatus.getId())) {
            this.save(thirdPartyUserStatus);
        } else {
            this.updateById(thirdPartyUserStatus);
        }
        log.info("三方回调保存用户状态信息完成，thirdPartyUserStatus:{}", thirdPartyUserStatus);
    }

    /**
     * 预警判断条件独立
     */
    private static final List<Integer> FAILED_STATUS = Arrays.asList(
            ThirdPartyRegisterExamineEnum.REGISTER_SUBMIT_BUT_EXAMINE_FAIL.getValue(),
            ThirdPartyRegisterExamineEnum.REGISTER_FAIL.getValue()
    );

    /**
     * 校验是否符合预警条件（状态为注册失败 or 审核失败）
     *
     * @param thirdPartyUserStatus
     * @param doctorMap
     * @return
     */
    private boolean shouldTriggerWarning(ThirdPartyUserStatus thirdPartyUserStatus, Map<String, DoctorVO> doctorMap) {
        return FAILED_STATUS.contains(thirdPartyUserStatus.getUserStatus())
                && doctorMap.containsKey(thirdPartyUserStatus.getPhone());
    }

    private Map<String, ThirdPartyUserStatus> queryUserStatusMapByPhone(Integer thirdPartyType, String phone) {
        if (StrUtil.isEmpty(phone) || ObjectUtil.isNull(thirdPartyType)) {
            return Maps.newHashMap();
        }
        LambdaQueryWrapper<ThirdPartyUserStatus> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ThirdPartyUserStatus::getPhone, phone);
        wrapper.eq(ThirdPartyUserStatus::getThirdPartyType, thirdPartyType);
        wrapper.eq(ThirdPartyUserStatus::getDelFlag, DelFlagEnum.NO.getValue());
        List<ThirdPartyUserStatus> thirdPartyUserStatusList = this.list(wrapper);
        if (CollectionUtil.isNotEmpty(thirdPartyUserStatusList)) {
            return thirdPartyUserStatusList.stream().collect(Collectors.toMap(ThirdPartyUserStatus::getPhone, dto -> dto, (v1, v2) -> v1));
        }
        return Maps.newHashMap();
    }

    @Override
    public void thirdRegister(ThirdPartyRegisterMqMsg msg) {
        DoctorDetailsVO doctorDetailsVOS = msg.getDoctorDetailsVOS();
        CommonRegisterRequest commonRegisterRequest = buildCommonRegisterRequest(doctorDetailsVOS, msg.getThirdPartyType());
        //只提交注册，third-party处理
        Result<DigitalMarketResult> register = digitalMarketingRemoteApi.register(commonRegisterRequest);
        log.info("thirdRegister 三方注册结果:{}", JSONObject.toJSONString(register));
    }

    private CommonRegisterRequest buildCommonRegisterRequest(DoctorDetailsVO doctorDetailsVO, Integer businessType) {
        DoctorBaseInfoVO baseInfo = doctorDetailsVO.getBaseInfo();
        if (Objects.isNull(baseInfo)) {
            throw new BusinessException("基础信息不存在");
        }
        DoctorLicenceVO licences = doctorDetailsVO.getLicences();
        if (Objects.isNull(licences)) {
            throw new BusinessException("证书信息不存在");
        }
        List<BankCardVO> bankcards = doctorDetailsVO.getBankcards();
        if (CollectionUtil.isEmpty(bankcards)) {
            log.warn("银行卡信息不存在");
        }
        if (ThirdPartyEnum.HUI_YI_DAO.getValue().equals(businessType)) {
            return CommonRegisterRequest.builder()
                    .businessType(businessType)
                    .userName(baseInfo.getName())
                    .telephone(baseInfo.getPhone())
                    .roleName("医生")
                    .province(baseInfo.getProvince())
                    .city(baseInfo.getCity())
                    .hospital(
                            CommonRegisterRequest.Hospital.builder()
                                    .name(baseInfo.getHospitalName())
                                    .departmentName(baseInfo.getDepartmentName())
                                    .titleName(baseInfo.getTitleName())
                                    .build()
                    )
                    .practiceCert(
                            CommonRegisterRequest.PracticeCert.builder()
                                    // 工作证
                                    .workCertification(Objects.isNull(baseInfo.getEmCard()) ? null : baseInfo.getEmCard().getUrls())
                                    //资格证书
                                    .qualificationCertification(Objects.isNull(licences.getQualificationCertificate()) ? null : licences.getQualificationCertificate().getUrls())
                                    //执业证
                                    .professionalCertification(Objects.isNull(licences.getTitleCertificate()) ? null : licences.getTitleCertificate().getUrls())
                                    .build()
                    )
                    .realNameCert(
                            CommonRegisterRequest.RealNameCert.builder()
                                    .idCardNo(Objects.isNull(licences.getIdCard()) ? null : licences.getIdCard().getNumber())
                                    .frontImageUrl(getUrlSafely(Objects.isNull(licences.getIdCard()) ? null : licences.getIdCard().getUrls(), 0))
                                    .versoImageUrl(getUrlSafely(Objects.isNull(licences.getIdCard()) ? null : licences.getIdCard().getUrls(), 1))
                                    .build()
                    )
                    .bankInfo(
                            CommonRegisterRequest.BankInfo.builder()
                                    .cardNo(CollUtil.isEmpty(bankcards) ? null : bankcards.get(0).getLongNum())
                                    .bank(CollUtil.isEmpty(bankcards) ? null : bankcards.get(0).getBankName())
                                    .bankBranch(CollUtil.isEmpty(bankcards) ? null : bankcards.get(0).getBranch())
                                    .build()
                    )
                    .build();
        } else {
            String bankType = "";
            if (CollUtil.isNotEmpty(bankcards)) {
                bankType = thirdPartyBankInfoService.matchBankType(bankcards.get(0).getBankName());
            }
            return CommonRegisterRequest.builder()
                    .businessType(businessType)
                    .userName(baseInfo.getName())
                    .telephone(baseInfo.getPhone())
                    .roleName("医生")
                    .account(
                            CommonRegisterRequest.Account.builder()
                                    .account(baseInfo.getPhone())
                                    .type("MOBILE")
                                    .build()
                    )
                    .hospital(
                            CommonRegisterRequest.Hospital.builder()
                                    .id(String.valueOf(baseInfo.getHospitalId()))
                                    .name(baseInfo.getHospitalName())
                                    .departmentId(String.valueOf(baseInfo.getDepartmentId()))
                                    .departmentName(baseInfo.getDepartmentName())
                                    .titleId(String.valueOf(baseInfo.getTitleId()))
                                    .titleName(baseInfo.getTitleName())
                                    .provinceName(baseInfo.getProvince())
                                    .cityName(baseInfo.getCity())
                                    .build()
                    )
                    .practiceCert(
                            CommonRegisterRequest.PracticeCert.builder()
                                    // 工作证
                                    .workCertification(Objects.isNull(baseInfo.getEmCard()) ? null : baseInfo.getEmCard().getUrls())
                                    //资格证书
                                    .qualificationCertification(Objects.isNull(licences.getQualificationCertificate()) ? null : licences.getQualificationCertificate().getUrls())
                                    //执业证
                                    .professionalCertification(Objects.isNull(licences.getTitleCertificate()) ? null : licences.getTitleCertificate().getUrls())
                                    //职称证
                                    .titleCertification(Objects.isNull(licences.getTitleCertificate()) ? null : licences.getTitleCertificate().getUrls())
                                    .build()
                    )
                    .realNameCert(
                            CommonRegisterRequest.RealNameCert.builder()
                                    .idCardNo(Objects.isNull(licences.getIdCard()) ? null : licences.getIdCard().getNumber())
                                    .frontImageUrl(getUrlSafely(Objects.isNull(licences.getIdCard()) ? null : licences.getIdCard().getUrls(), 0))
                                    .versoImageUrl(getUrlSafely(Objects.isNull(licences.getIdCard()) ? null : licences.getIdCard().getUrls(), 1))
                                    .build()
                    )
                    .bankInfo(
                            CommonRegisterRequest.BankInfo.builder()
                                    .bankNumber(CollUtil.isEmpty(bankcards) ? null : bankcards.get(0).getLongNum())
                                    .bankType(CollUtil.isEmpty(bankcards) ? null : bankType)
                                    .bankTypeName(CollUtil.isEmpty(bankcards) ? null : bankcards.get(0).getBankName())
                                    .bindMobile(CollUtil.isEmpty(bankcards) ? null : baseInfo.getPhone())
                                    .build()
                    )
                    .build();
        }

    }

    private static String getUrlSafely(List<String> urls, int index) {
        return Optional.ofNullable(urls)
                .orElse(Collections.emptyList())
                .stream()
                .skip(index)
                .findFirst()
                .orElseGet(() -> {
                    log.warn("身份证图片URL缺失索引: {}", index);
                    return "";
                });
    }

    @Override
    public void taxDealThirdRegister(List<Long> ucUserIds) {
        log.info("taxDealThirdRegister 临税完成处理医生三方注册 ucUserIds:{}", ucUserIds);
        if (CollUtil.isEmpty(ucUserIds)) {
            return;
        }
        //用户是否存在于数字营销项目中
        ActivityJoinRequest activityJoinRequest = new ActivityJoinRequest();
        activityJoinRequest.setUserType(AccountTypeEnum.DOCTOR.getValue());
        activityJoinRequest.setUcUserIds(ucUserIds);
        List<ActivityJoinResponse> activityJoinResponses = activityProjectPatientService.joinProjectDoctorAndPatientInfos(activityJoinRequest);

        // 过滤数字营销项目并分组
        Map<Long, List<ActivityJoinResponse>> userProjectMap = activityJoinResponses.stream()
                .filter(r -> ActivityProjectTypeEnum.DIGITAL_MARKETING.getCode().equals(r.getProjectType()))
                .collect(Collectors.groupingBy(ActivityJoinResponse::getUcUserId));
        log.info("taxDealThirdRegister 临税完成处理医生三方注册 userProjectMap:{}", JSONObject.toJSONString(userProjectMap));
        List<Long> doctorUcUserIds = new ArrayList<>(userProjectMap.keySet());

        List<DoctorDetailsVO> doctorDetailsVOS = commonThirdDealHandler.doHandlerDealThirdRegister(doctorUcUserIds, null);

        if (CollUtil.isEmpty(doctorDetailsVOS)){
            log.info("taxDealThirdRegister 临税完成处理医生三方注册 doctorDetailsVOS为空");
            return;
        }
        //需要知道该用户加入了项目，并且需要知道该用户初始化了哪个三方
        List<String> phones = doctorDetailsVOS.stream().map(p -> p.getBaseInfo().getPhone()).collect(Collectors.toList());
        LambdaQueryWrapper<ThirdPartyUserStatus> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ThirdPartyUserStatus::getPhone, phones)
                .eq(ThirdPartyUserStatus::getUserStatus, ThirdPartyRegisterExamineEnum.NOT_REGISTER.getValue())
                .eq(ThirdPartyUserStatus::getDelFlag, 0)
                .orderByAsc(ThirdPartyUserStatus::getCreatedAt);
        List<ThirdPartyUserStatus> registerThirdList = this.list(queryWrapper);
        Map<String, Integer> registerThirdMap = registerThirdList.stream().collect(Collectors.toMap(ThirdPartyUserStatus::getPhone, ThirdPartyUserStatus::getThirdPartyType, (v1, v2) -> v1));


        doctorDetailsVOS.forEach(doctorDetailsVO -> {
            //取创建时间靠前的项目需要
            Integer thirdPartyType = registerThirdMap.get(doctorDetailsVO.getBaseInfo().getPhone());
            ThirdPartyRegisterMqMsg msg = ThirdPartyRegisterMqMsg.builder()
                    .doctorDetailsVOS(doctorDetailsVO)
                    .thirdPartyType(thirdPartyType)
                    .businessNode(2).build();
            mqMessageHandler.sendMsg(mqProperties.getDoctorRegisterTopic(), null, msg);
            log.info("临税登记完成绑定医生消息成功 ucUserId:{}", doctorDetailsVO.getUcUserId());
        });

    }

    @Override
    public List<ThirdPartyUserStatus> selectRegisterByPhonesAndThirdPartyType(List<String> phones, Integer value) {
        if (CollUtil.isEmpty(phones)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ThirdPartyUserStatus> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Objects.nonNull(value), ThirdPartyUserStatus::getThirdPartyType, value)
                .in(ThirdPartyUserStatus::getPhone, phones)
                //审核中 审核通过
                .in(ThirdPartyUserStatus::getUserStatus, ThirdPartyRegisterExamineEnum.REGISTER_SUCCESS_AND_EXAMINE_SUCCESS.getValue(), ThirdPartyRegisterExamineEnum.REGISTER_SUBMIT_IN_EXAMINE.getValue())
                .eq(ThirdPartyUserStatus::getDelFlag, 0)
                .groupBy(ThirdPartyUserStatus::getPhone);
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<ThirdPartyUserStatusVO> queryUserStatusByPhone(String phone) {
        if (StrUtil.isBlank(phone)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ThirdPartyUserStatus> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ThirdPartyUserStatus::getPhone, phone);
        return BeanUtil.copyToList(list(queryWrapper), ThirdPartyUserStatusVO.class);
    }


    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void initThirdRegisterData(ActivityCMSDoctorResponse doctor, Integer thirdType, ThirdPartyApiInformationVO info) {
        log.info("initThirdRegisterData doctor:{},thirdType:{},info:{}", doctor, thirdType, JSONObject.toJSONString(info));
        if (doctor == null || StrUtil.isBlank(doctor.getPhone()) || Objects.isNull(thirdType) || Objects.isNull(info) || StrUtil.isBlank(info.getThirdPartyApiKey())) {
            return;
        }

        LambdaQueryWrapper<ThirdPartyUserStatus> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ThirdPartyUserStatus::getThirdPartyType, thirdType)
                .eq(ThirdPartyUserStatus::getPhone, doctor.getPhone())
                .eq(ThirdPartyUserStatus::getDelFlag, 0)
                .last("limit 1");
        ThirdPartyUserStatus one = this.getOne(queryWrapper);
        // 检查已有记录
        if (one != null) {
            log.info("initThirdRegisterData doctor:{} 已存在", doctor.getPhone());
            return;
        }

        ThirdPartyUserStatus entity = ThirdPartyUserStatus.builder()
                .thirdPartyApiKey(info.getThirdPartyApiKey())
                .phone(doctor.getPhone())
                .thirdPartyType(thirdType)
                .userStatus(ThirdPartyRegisterExamineEnum.NOT_REGISTER.getValue())
                .build();
        this.save(entity);
    }
}
