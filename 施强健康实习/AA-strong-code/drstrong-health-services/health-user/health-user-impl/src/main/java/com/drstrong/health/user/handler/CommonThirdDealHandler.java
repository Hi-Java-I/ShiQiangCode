package com.drstrong.health.user.handler;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DoctorRecordStatusEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import com.drstrong.health.common.vo.doctor.DoctorDetailsVO;
import com.drstrong.health.finance.model.enums.TaxStatusEnum;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.user.dto.request.activity.ActivityManageUpdateRequest;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorResponse;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.entity.ThirdPartyUserStatus;
import com.drstrong.health.user.remote.CMSRemotePlus;
import com.drstrong.health.user.remote.TaxStatusRemotePlus;
import com.drstrong.health.user.remote.ThirdPartySignRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.ucenter.IThirdPartyUserStatusService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Slf4j
public class CommonThirdDealHandler {

    @Resource
    private IDoctorService doctorService;

    @Resource
    private CMSRemotePlus cmsRemotePlus;

    @Resource
    private IThirdPartyUserStatusService thirdPartyUserStatusService;

    @Resource
    private TaxStatusRemotePlus taxStatusRemotePlus;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private ThirdPartySignRemotePlus thirdPartySignRemotePlus;

    @Resource
    private RedissonClient redissonClient;


    public List<DoctorDetailsVO> doHandlerDealThirdRegister(List<Long> ucUserIds, Integer thirdType) {
        log.info("doHandlerDealThirdRegister 处理医生三方注册 ucUserIds:{},thirdType:{}", ucUserIds, thirdType);
        //1、获取认证通过医生
        List<ActivityCMSDoctorResponse> activityCMSDoctorResponses = doctorService.selectCMSDoctorSimpleUserInfoByUcUserIds(ucUserIds);
        List<Long> approvedUcUserIds = activityCMSDoctorResponses.stream()
                .filter(doctor -> DoctorRecordStatusEnum.SUCCESS.getValue().equals(doctor.getStatus()))
                .map(ActivityCMSDoctorResponse::getUcUserId)
                .collect(Collectors.toList());
        if (approvedUcUserIds.isEmpty()) {
            log.info("doHandlerDealThirdRegister 处理医生三方注册 approvedUcUserIds为空 认证未通过");
            return Lists.newArrayList();
        }

        //2、获取临税登记完成医生
        List<TaxStatusResponse> taxStatusResponseList = taxStatusRemotePlus.selectByUcUserIdsAndAgencyId(approvedUcUserIds, 2);
        List<Long> taxDoctorUcUserIds = taxStatusResponseList.stream()
                .filter(taxStatusResponse -> TaxStatusEnum.SUCCESS.getValue().equals(taxStatusResponse.getTaxStatus()))
                .map(TaxStatusResponse::getUcUserId)
                .collect(Collectors.toList());
        if (taxDoctorUcUserIds.isEmpty()) {
            log.warn("doHandlerDealThirdRegister 处理医生三方注册 taxDoctorUcUserIds的医生为空 临税登记未通过");
            return Lists.newArrayList();
        }

        //3、获取三方注册信息
        Map<Long, String> doctorIdAndPhoneMap = activityCMSDoctorResponses.stream().collect(Collectors.toMap(ActivityCMSDoctorResponse::getId, ActivityCMSDoctorResponse::getPhone));
        //获取手机号集合去三方查询是否注册
        List<String> phones = new ArrayList<>(doctorIdAndPhoneMap.values());
        List<ThirdPartyUserStatus> thirdPartyUserStatuses = thirdPartyUserStatusService.selectRegisterByPhonesAndThirdPartyType(phones, thirdType);
        List<String> hasRegisterPhones = thirdPartyUserStatuses.stream().map(ThirdPartyUserStatus::getPhone).collect(Collectors.toList());
        //过滤掉已注册的
        log.info("taxDealThirdRegister 处理医生三方注册 phones:{},hasRegisterPhones:{}", phones, hasRegisterPhones);
        phones.removeAll(hasRegisterPhones);
        if (phones.isEmpty()) {
            log.warn("taxDealThirdRegister 处理医生三方注册 phones为空 三方已注册");
            return Lists.newArrayList();
        }
        List<Long> doctorIds = doctorIdAndPhoneMap.entrySet().stream()
                .filter(entry -> phones.contains(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        List<DoctorDetailsVO> details = cmsRemotePlus.details(doctorIds);

        //4、获取银行卡信息
        details = details.stream()
                .filter(doctorDetailsVO ->
                        doctorDetailsVO.getBankcards() != null &&
                                !doctorDetailsVO.getBankcards().isEmpty()
                )
                .collect(Collectors.toList());

        if (details.isEmpty()) {
            log.warn("doHandlerDealThirdRegister 处理医生三方注册 银行卡信息为空");
            return Lists.newArrayList();
        }
        return details;
    }

    public void openBacklog(ActivityManageUpdateRequest activityManageUpdateRequest, List<Long> addedDoctorIds) {
        log.info("openBacklog 默认开启待办 activityManageUpdateRequest:{},addedDoctorIds:{}", JSONObject.toJSONString(activityManageUpdateRequest), addedDoctorIds);
        if (addedDoctorIds.isEmpty() || Objects.isNull(activityManageUpdateRequest) || Objects.isNull(activityManageUpdateRequest.getId())) {
            return;
        }
        Long projectId = activityManageUpdateRequest.getId();
        LambdaUpdateWrapper<ActivityProjectPatientEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ActivityProjectPatientEntity::getProjectId, projectId)
                .eq(ActivityProjectPatientEntity::getUserType, AccountTypeEnum.DOCTOR.getValue())
                .in(ActivityProjectPatientEntity::getUcUserId, addedDoctorIds)
                .eq(ActivityProjectPatientEntity::getUserStatus, 0)
                .eq(ActivityProjectPatientEntity::getDelFlag, 0)
                .set(ActivityProjectPatientEntity::getBacklogFlag, 1);
        activityProjectPatientService.update(wrapper);
    }

    public void initThirdRegister(List<Long> addedDoctorIds, Integer thirdType) {
        log.info("initThirdRegister 初始化三方注册 addedDoctorIds:{},value:{}", addedDoctorIds, thirdType);
        if (addedDoctorIds.isEmpty() || Objects.isNull(thirdType)) {
            return;
        }
        ThirdPartyApiInformationVO information = thirdPartySignRemotePlus.getThirdPartyApiInformationByFlag(thirdType);
        if (Objects.isNull(information)) {
            log.warn("initThirdRegister 初始化三方注册 第三方信息为空 thirdType:{}", thirdType);
            return;
        }
        List<ActivityCMSDoctorResponse> doctorInfos = doctorService.selectCMSDoctorSimpleUserInfoByUcUserIds(addedDoctorIds);
        Map<Long, ActivityCMSDoctorResponse> doctorMap = doctorInfos.stream().collect(Collectors.toMap(ActivityCMSDoctorResponse::getId, e -> e));

        // 为每个医生生成独立锁
        doctorInfos.forEach(d -> {
            String lockKey = RedisKeyGenerator.getDigitalMarketingThirdPartyUserStatus(d.getPhone());
            RLock lock = redissonClient.getLock(lockKey);
            try {
                if (lock.tryLock()) {
                    thirdPartyUserStatusService.initThirdRegisterData(doctorMap.get(d.getId()), thirdType, information);
                }
            } catch (Exception e) {
                log.error("initThirdRegister 加锁业务处理异常 doctorId:{}", d.getId(), e);
            } finally {
                lock.unlock();
            }
        });
        log.info("initThirdRegister 初始化三方注册完成 addedDoctorIds:{},value:{}", addedDoctorIds, thirdType);
    }
}
