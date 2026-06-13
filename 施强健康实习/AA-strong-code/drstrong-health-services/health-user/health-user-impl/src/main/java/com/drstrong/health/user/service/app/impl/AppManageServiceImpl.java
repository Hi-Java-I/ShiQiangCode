package com.drstrong.health.user.service.app.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DoctorCareerTypeEnum;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.dao.AppBaseInformationDao;
import com.drstrong.health.user.dao.AppTerminalConfigDao;
import com.drstrong.health.user.dao.AppUserConfigDao;
import com.drstrong.health.user.dao.PatientPersonalDoctorDao;
import com.drstrong.health.user.dto.AppInformationDTO;
import com.drstrong.health.user.dto.request.activity.AppManageSaveOrUpdateRequest;
import com.drstrong.health.user.dto.request.activity.AppManageUpdateStatusRequest;
import com.drstrong.health.user.dto.request.activity.AppManageUserConfigRequest;
import com.drstrong.health.user.dto.response.UserAppInformationResponse;
import com.drstrong.health.user.dto.response.UserAppListResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.entity.AppBaseInformationEntity;
import com.drstrong.health.user.entity.AppTerminalConfigEntity;
import com.drstrong.health.user.entity.AppUserConfigEntity;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.AppTerminalCodeEnum;
import com.drstrong.health.user.enums.AppTypeEnum;
import com.drstrong.health.user.remote.DoctorRemotePlus;
import com.drstrong.health.user.remote.ImRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.app.AppManageService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.vo.ProjectInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import org.springframework.beans.factory.annotation.Value;
import com.drstrong.health.user.vo.patient.PatientActivityInfoVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Author andy
 * @CDate 2025/5/6
 */
@Service
@Slf4j
public class AppManageServiceImpl implements AppManageService {

    @Resource
    private AppBaseInformationDao appBaseInformationDao;

    @Resource
    private AppTerminalConfigDao appTerminalConfigDao;

    @Resource
    private AppUserConfigDao appUserConfigDao;

    @Resource
    private PatientPersonalDoctorDao patientPersonalDoctorDao;

    @Resource
    private DoctorRemotePlus doctorRemotePlus;

    @Value("#{${app.extent.address.map:{}}}")
    private Map<String, String> appExtentAddressMap;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private IPatientService patientService;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void saveOrUpdate(AppManageSaveOrUpdateRequest appManageSaveOrUpdateRequest) {
        if (appManageSaveOrUpdateRequest.getAppId() == null) {
            saveApp(appManageSaveOrUpdateRequest);
        } else {
            updateApp(appManageSaveOrUpdateRequest);
        }
    }

    @Override
    public void updateStatus(AppManageUpdateStatusRequest appManageUpdateStatusRequest) {
        appBaseInformationDao.updateStatus(appManageUpdateStatusRequest);
    }

    @Override
    public void delete(Long appId) {
        appBaseInformationDao.deleteById(appId);
    }

    @Override
    public void insertUserConfig(AppManageUserConfigRequest appManageUserConfigRequest) {
        appUserConfigDao.clearUserConfig(appManageUserConfigRequest);

        if (CollectionUtil.isNotEmpty(appManageUserConfigRequest.getAppBaseCodeList())) {
            List<AppInformationDTO> terminalConfigAppInformationDTOS = appTerminalConfigDao.getAppList(appManageUserConfigRequest.getAppTerminalCode(), null);
            Map<String, AppInformationDTO> map = terminalConfigAppInformationDTOS.stream().collect(Collectors.toMap(AppInformationDTO::getAppCode, v -> v, (v1, v2) -> v1));
            appManageUserConfigRequest.getAppBaseCodeList().forEach(baseCode -> {
                AppUserConfigEntity appUserConfigEntity = BeanUtil.toBean(map.get(baseCode), AppUserConfigEntity.class);
                appUserConfigEntity.setAppTerminalCode(appManageUserConfigRequest.getAppTerminalCode());
                appUserConfigEntity.setAppBaseCode(baseCode);
                appUserConfigEntity.setAppUserRole(appManageUserConfigRequest.getAppUserRole());
                appUserConfigEntity.setAppUserId(appManageUserConfigRequest.getAppUserId());
                appUserConfigDao.insert(appUserConfigEntity);
            });
        }

    }

    @Override
    public List<UserAppInformationResponse> getPatientAppList(String appTerminalCode, Long patientUcId) {
        List<AppInformationDTO> userConfigAppInformationDTOS = Lists.newArrayList();
        if (Objects.nonNull(patientUcId)) {
            Object cacheInfo = redisTemplate.opsForValue().get("PATIENT_APP" + patientUcId);
            if (Objects.nonNull(cacheInfo)) {
                List<String> appCodeList = (List<String>) cacheInfo;
                if (CollectionUtil.isNotEmpty(appCodeList)) {
                    userConfigAppInformationDTOS = appTerminalConfigDao.getAppListByAppCode(appCodeList).stream().sorted(Comparator.comparing(AppInformationDTO::getAppSort)).collect(Collectors.toList());
                    return BeanUtil.copyToList(userConfigAppInformationDTOS, UserAppInformationResponse.class);
                }
            }
        }
        if (Objects.isNull(patientUcId)) {
            userConfigAppInformationDTOS = appTerminalConfigDao.getAppList(appTerminalCode, null).stream()
                    .filter(s -> Lists.newArrayList("XFGY_PATIENT_PLATFORM", "ZLJL_PATIENT_PLATFORM", "ZXYZ_PATIENT_PLATFORM", "JZRGL_PATIENT_PLATFORM").contains(s.getAppCode()))
                    .collect(Collectors.toList());
        } else {
            userConfigAppInformationDTOS = appUserConfigDao.getAppList(appTerminalCode, AccountTypeEnum.PATIENT.getValue(), patientUcId);
            if (CollectionUtil.isEmpty(userConfigAppInformationDTOS)) {
                userConfigAppInformationDTOS = appTerminalConfigDao.getAppList(appTerminalCode, null);
            }
            if (CollectionUtil.isEmpty(userConfigAppInformationDTOS)) {
                return Lists.newArrayList();
            }
            Integer bindDoctorCount = patientPersonalDoctorDao.getPatientBindDoctorCount(patientUcId);
            PatientGroupChatIdDTO group = imRemotePlus.getPatientGroupChatIdByGroupType(patientUcId, null, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
            // 如果患者没有绑定医生，不显示 问诊医生 的应用
            if (Objects.isNull(bindDoctorCount) || bindDoctorCount <= 0) {
                userConfigAppInformationDTOS.removeIf(appInformationDTO -> Objects.equals(appInformationDTO.getAppCode(), AppTerminalCodeEnum.WZYS.getCode()));
            }
            //绑定医生且有导诊群才展示咨询医助
            if (bindDoctorCount == 0 && Objects.isNull(group.getGuideConsultGroupId()) && userConfigAppInformationDTOS.stream().map(AppInformationDTO::getAppCode).collect(Collectors.toList()).contains("ZXYZ_PATIENT_PLATFORM")) {
                userConfigAppInformationDTOS = userConfigAppInformationDTOS.stream().filter(s -> !s.getAppCode().equals("ZXYZ_PATIENT_PLATFORM")).collect(Collectors.toList());
            }
            List<ActivityManageInfoResponse> patientActivityProjectList = activityProjectPatientService.findPatientActivityProjectList(patientUcId);
            if (CollectionUtil.isEmpty(patientActivityProjectList) || CollectionUtil.isEmpty(patientActivityProjectList.stream().filter(s -> s.getProjectCode().equals(ActivityEnum.WORK_WOMEN.getCode()) || s.getProjectCode().equals(ActivityEnum.WORKING_WOMEN_REACH.getCode())).collect(Collectors.toList()))) {
                userConfigAppInformationDTOS = userConfigAppInformationDTOS.stream().filter(s -> !s.getAppCode().equals("ZYNX_PATIENT_PLATFORM")).collect(Collectors.toList());
            }
            PatientActivityInfoVO patientActivityInfoVO = patientService.getPatientActivityInfo(patientUcId).getData();
            if (!patientActivityInfoVO.getShowFindDoctor() || !userConfigAppInformationDTOS.stream().map(AppInformationDTO::getAppCode).collect(Collectors.toList()).contains("ZYS_PATIENT_PLATFORM")) {
                userConfigAppInformationDTOS = userConfigAppInformationDTOS.stream().filter(s -> !s.getAppCode().equals("ZYS_PATIENT_PLATFORM")).collect(Collectors.toList());
            }
            redisTemplate.opsForValue().set("PATIENT_APP" + patientUcId, userConfigAppInformationDTOS.stream().map(AppInformationDTO::getAppCode).collect(Collectors.toList()), 180, TimeUnit.SECONDS);
        }
        userConfigAppInformationDTOS = userConfigAppInformationDTOS.stream().sorted(Comparator.comparing(AppInformationDTO::getAppSort)).collect(Collectors.toList());
        return BeanUtil.copyToList(userConfigAppInformationDTOS, UserAppInformationResponse.class);
    }

    @Override
    public List<UserAppListResponse> getAppList(String appTerminalCode) {
        String hVersion = null;
        if (AccountTypeEnum.DOCTOR.getValue().equals(UserUtil.getRole())) {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            hVersion = request.getHeader(HeaderConstant.HEADER_VERSION);
            log.info("版本号：{}", hVersion);
        }
        List<AppInformationDTO> userConfigAppInformationDTOS = appUserConfigDao.getAppList(appTerminalCode, UserUtil.getRole(), UserUtil.getUserId());
        List<UserAppListResponse> result = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(userConfigAppInformationDTOS)) {
            log.info("Obtain personalized user configurations -- appTerminalCode：{},role：{},userId：{}", appTerminalCode, UserUtil.getRole(), UserUtil.getUserId());
            result = reorganizationStructure(userConfigAppInformationDTOS);
            //return reorganizationStructure(userConfigAppInformationDTOS);
        }
        List<AppInformationDTO> terminalConfigAppInformationDTOS = appTerminalConfigDao.getAppList(appTerminalCode, hVersion);
        if (CollectionUtil.isNotEmpty(terminalConfigAppInformationDTOS)) {
            log.info("Obtain the global configuration of the terminal -- appTerminalCode：{}", appTerminalCode);
            result = reorganizationStructure(terminalConfigAppInformationDTOS);
            //return reorganizationStructure(terminalConfigAppInformationDTOS);
        }
        if (AccountTypeEnum.DOCTOR.getValue().equals(UserUtil.getRole())) {
            DoctorVO doctorVO = doctorFacade.selectByUcUserId(UserUtil.getUserId()).getData();
            if (Objects.nonNull(doctorVO) && !doctorVO.getCareerType().equals(DoctorCareerTypeEnum.DOCTOR.getValue())) {
                for (UserAppListResponse userAppListResponse : result) {
                    //非医生职业不展示预病例应用
                    userAppListResponse.setUserAppInformationResponseList(userAppListResponse.getUserAppInformationResponseList().stream().filter(s -> !s.getAppCode().equals("YBL_DOCTOR_PLATFORM")).collect(Collectors.toList()));
                }
            }
        }
        return result;
    }

    private List<UserAppListResponse> reorganizationStructure(List<AppInformationDTO> appInformationDTOS) {
        List<ProjectInfoVO> projectInfoVOList = doctorRemotePlus.getProjectInfo();
        Map<String, ProjectInfoVO> projectMap = CollectionUtil.isNotEmpty(projectInfoVOList) ? projectInfoVOList.stream().collect(Collectors.toMap(ProjectInfoVO::getProjectName, v -> v, (v1, v2) -> v1)) : new HashMap<>();
        List<String> projectName = CollectionUtil.isNotEmpty(projectInfoVOList) ? new ArrayList<>(projectMap.keySet()) : new ArrayList<String>();
        ArrayList<UserAppListResponse> userAppListResponses = new ArrayList<>(appInformationDTOS.stream()
                // 按 appLevel 分组，使用 TreeMap 按键（appLevel）升序排序
                .collect(Collectors.groupingBy(
                        AppInformationDTO::getAppLevel,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                // 对每个分组内的列表进行处理
                                Collectors.toList(),
                                list -> new UserAppListResponse(list.get(0).getAppLevel(),
                                        list.stream().filter(o -> !AppTypeEnum.PROJECT.getValue().equals(o.getAppType()) || projectName.contains(o.getAppName()))
                                                // 按 appSort 升序排序
                                                .sorted(Comparator.comparingInt(AppInformationDTO::getAppSort))
                                                // 转换为 UserAppInformationResponse
                                                .map(o -> {
                                                    UserAppInformationResponse userAppInformationResponse = BeanUtil.toBean(o, UserAppInformationResponse.class);
                                                    userAppInformationResponse.setAppId(o.getId());
                                                    if (AppTypeEnum.PROJECT.getValue().equals(o.getAppType())) {
                                                        userAppInformationResponse.setAppExtentInfo(JSONUtil.toJsonStr(projectMap.get(o.getAppName())));
                                                    }
                                                    if (isNewCommonAppType(o)) {
                                                        String address = appExtentAddressMap.get(o.getAppCode());
                                                        if (StrUtil.isNotBlank(address)) {
                                                            userAppInformationResponse.setAppExtentInfo(address);
                                                        }
                                                    }
                                                    return userAppInformationResponse;
                                                })
                                                .collect(Collectors.toList()))
                        )
                ))
                .values());
        DoctorVO doctorVO = doctorFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        if (Objects.nonNull(doctorVO) && !doctorVO.getCareerType().equals(DoctorCareerTypeEnum.DOCTOR.getValue())) {
            //非医生职业不展示空中药房
            for (UserAppListResponse userAppListRespons : userAppListResponses) {
                userAppListRespons.setUserAppInformationResponseList(userAppListRespons.getUserAppInformationResponseList().stream().filter(s -> !s.getAppCode().equals("KZYF_DOCTOR_PLATFORM")).collect(Collectors.toList()));
            }
        }
        return userAppListResponses;
    }
    private boolean isNewCommonAppType(AppInformationDTO dto) {
        boolean match = AppTypeEnum.GENERAL.getValue().equals(dto.getAppType()) && appExtentAddressMap.containsKey(dto.getAppCode());
        if (match) {
            log.debug("通用类型命中扩展配置，code={}, 地址={}", dto.getAppCode(), appExtentAddressMap.get(dto.getAppCode()));
        }
        return match;
    }

    private void saveApp(AppManageSaveOrUpdateRequest appManageSaveOrUpdateRequest) {
        AppBaseInformationEntity appBaseInformationEntity = buildBaseInformationEntity(appManageSaveOrUpdateRequest, null);
        appBaseInformationDao.insert(appBaseInformationEntity);
        appTerminalConfigDao.insert(buildAppTerminalConfigEntity(appBaseInformationEntity.getAppCode(), appManageSaveOrUpdateRequest.getAppSort()));
    }

    private void updateApp(AppManageSaveOrUpdateRequest appManageSaveOrUpdateRequest) {
        AppBaseInformationEntity oldAppBaseInformationEntity = appBaseInformationDao.selectById(appManageSaveOrUpdateRequest.getAppId());
        AppBaseInformationEntity appBaseInformationEntity = buildBaseInformationEntity(appManageSaveOrUpdateRequest, oldAppBaseInformationEntity);
        appBaseInformationEntity.setId(oldAppBaseInformationEntity.getId());
        appBaseInformationDao.updateById(appBaseInformationEntity);

        appTerminalConfigDao.updateTerminalConfig(oldAppBaseInformationEntity.getAppCode(), appBaseInformationEntity.getAppCode(), appManageSaveOrUpdateRequest.getAppSort());
    }

    private AppBaseInformationEntity buildBaseInformationEntity(AppManageSaveOrUpdateRequest appManageSaveOrUpdateRequest, AppBaseInformationEntity oldAppBaseInformationEntity) {
        AppBaseInformationEntity appBaseInformationEntity = BeanUtil.toBean(appManageSaveOrUpdateRequest, AppBaseInformationEntity.class);
        if (oldAppBaseInformationEntity == null || !oldAppBaseInformationEntity.getAppName().equals(appManageSaveOrUpdateRequest.getAppName())) {
            appBaseInformationEntity.setAppCode(PinyinUtil.getFirstLetter(appBaseInformationEntity.getAppName(), "").toUpperCase() + StrUtil.UNDERLINE + appManageSaveOrUpdateRequest.getAppTerminalCode());
        }
        return appBaseInformationEntity;
    }

    private AppTerminalConfigEntity buildAppTerminalConfigEntity(String appCode, Integer appSort) {
        AppTerminalConfigEntity appTerminalConfigEntity = new AppTerminalConfigEntity();
        appTerminalConfigEntity.setAppBaseCode(appCode);
        appTerminalConfigEntity.setAppSort(appSort);
        return appTerminalConfigEntity;
    }
}