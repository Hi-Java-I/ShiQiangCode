package com.drstrong.health.user.service.ucenter.impl;

import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.drstrong.health.message.remote.api.tccc.TcccServiceApi;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.user.client.StrongAccountClient;
import com.drstrong.health.user.config.wx.WeChatConfig;
import com.drstrong.health.user.constants.DoctorConstant;
import com.drstrong.health.user.constants.PatientConstant;
import com.drstrong.health.user.constants.SmsCacheConstants;
import com.drstrong.health.user.constants.StrongPath;
import com.drstrong.health.user.dao.*;
import com.drstrong.health.user.domain.register.Register;
import com.drstrong.health.user.dto.*;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.enums.*;
import com.drstrong.health.user.feign.IDoctorFeignClient;
import com.drstrong.health.user.feign.RecomFeginClient;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.properties.strong.StrongAccountProperties;
import com.drstrong.health.user.service.bs.IBsUserInfoService;
import com.drstrong.health.user.service.doctor.*;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.ucenter.*;
import com.drstrong.health.user.service.verify.PhoneVerify;
import com.drstrong.health.user.service.verify.SmsCodeVerify;
import com.drstrong.health.user.service.verify.VerifyContainer;
import com.drstrong.health.user.service.wexin.WxApiService;
import com.drstrong.health.user.utils.DateUtils;
import com.drstrong.health.user.utils.TitleUtil;
import com.drstrong.health.user.vo.*;
import com.drstrong.health.user.wechat.WeChatUserInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service("ucUserService")
@Slf4j
public class UcUserServiceImpl extends ServiceImpl<UcUserDao, UcUserEntity> implements IUcUserService {
    private static final String PATIENT_BIND_MOBILE_NOTICE = "手机号已注册了医生端，换绑后需要该手机号登录，是否继续？";
    private static final String DOCTOR_BIND_MOBILE_NOTICE = "手机号已注册了患者端，换绑后需要该手机号登录，是否继续？";


    @Autowired
    private IDrLoginService drLoginService;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private IUcLoginInfoService ucLoginInfoService;

    @Autowired
    private IUcWeixinOpenidService ucWeixinOpenidService;

    @Autowired
    private IUcWeixinInfoService ucWeixinInfoService;

    @Autowired
    private WeChatConfig weChatConfig;

    @Autowired
    private WxApiService wxApiService;

    @Autowired
    private IUcWeixinOpenidService weixinOpenidService;

    @Autowired
    private IUcWeixinInfoService weixinInfoService;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private IBsUserInfoService bsUserInfoService;

    @Autowired
    private DrLoginDao drLoginDao;

    @Autowired
    private DoctorDao doctorDao;

    @Autowired
    private PatientDao patientDao;

    @Autowired
    private BsUserInfoDao bsUserInfoDao;

    @Autowired
    private RecomFeginClient recomFeginClient;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private LoginFacade loginFacade;

    @Autowired
    private UcCenterFactory ucCenterFactory;

    @Autowired
    private IDrHospitalService drHospitalService;

    @Autowired
    private IDrDepartmentService drDepartmentService;

    @Autowired
    private IDrRecordRelationService drRecordRelationService;

    @Autowired
    private TcccServiceApi tcccServiceApi;


    @Autowired
    private IUcPatientAccountTypeInfoService ucPatientAccountTypeInfoService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Autowired
    private IUcUserService ucUserService;

    @Autowired
    private IUcUserRoleService ucUserRoleService;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    IUcScanRecordService ucScanRecordService;

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;

    /**
     * 清空用户表数据
     */
    @Override
    public void realDelAll() {
        baseMapper.deleteUcUser();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void clearInitData() {
        // 清空医助初始化信息
        bsUserInfoService.resetUcUserData();

        // 清空患者初始化信息
        patientService.resetUcUserData();

        // 清空医生初始化信息
        doctorService.resetUcUserData();

        // 清空登录医生初始化信息
        drLoginService.resetUcUserData();

        // 清空用户中心相关表数据
        ucLoginInfoService.realDelAll();
//        ucUserRoleService.realDelAll();
        this.realDelAll();
    }

    // 线程池大小
    private final Integer FIX_POOL_SIZE = 6;

    // 数据页码
    private AtomicInteger page;

    // 记录插入的文档总数
    private AtomicLong countTotal;

    // 线程池Count
    private CountDownLatch countDownLatch;

    private void initParams() {
        page = new AtomicInteger(-1); // 赋初始值
        countTotal = new AtomicLong(0); // 赋初始值
        countDownLatch = new CountDownLatch(FIX_POOL_SIZE);
    }

    // 同步医生数据到用户表中（单个执行）
    @Override
    public void syncDoctorDataToUser(Integer size, boolean isBatch) throws InterruptedException {
        log.info("start syncDoctorDataToUser, size={}, isBatch ={}", size, isBatch);
        QueryWrapper<DrLoginEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda()
                .eq(DrLoginEntity::getUcUserId, GlobalConstant.DEFAULT);
        List<DrLoginEntity> list = drLoginService.list(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            log.info("syncDoctorDataToUser没有待处理的记录");
            return;
        }

        // 根据电话号码去重
        List<DrLoginEntity> uniquePhoneList = list.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(DrLoginEntity::getPhoneNum))), ArrayList::new));

        if (isBatch) {
            batchProcessDoctorByPhone(size, uniquePhoneList);
        } else {
            // 通过电话号码初始化医生数据
            processDoctorByPhone(uniquePhoneList);
        }
        log.info("end syncDoctorDataToUser, size={}, isBatch ={}", size, isBatch);

    }

    private void processDoctorByPhone(List<DrLoginEntity> uniquePhoneList) {
        List<List<DrLoginEntity>> uniquePhoneBatchList = Lists.partition(uniquePhoneList, 500);

        for (List<DrLoginEntity> uniquePhoneBatch : uniquePhoneBatchList) {
            List<DrLoginEntity> savedDrLoginEntities = Lists.newArrayList();

            uniquePhoneBatch.forEach(drLoginEntity -> getSaveUcUserByMobile2(savedDrLoginEntities, drLoginEntity));

            if (!CollectionUtils.isEmpty(savedDrLoginEntities)) {
                // 批量更新dr_login表中的uc_user_id
                batchProcessDoctorData(savedDrLoginEntities);
            }
        }

    }

    private void batchProcessDoctorByPhone(Integer size, List<DrLoginEntity> uniquePhoneList) {
        List<List<DrLoginEntity>> uniquePhoneBatchList = Lists.partition(uniquePhoneList, size);

        uniquePhoneBatchList.forEach(drLoginEntities -> batchGetSaveUcUserByDoctorMobile(drLoginEntities));
    }

    private void processByMulti(List<DrLoginEntity> savedDrLoginEntities, List<DrLoginEntity> uniquePhoneList) throws InterruptedException {
        initParams();

        final long startTime = System.currentTimeMillis();

        final long endPage = uniquePhoneList.size() - 1;

        final ExecutorService pool = Executors.newFixedThreadPool(FIX_POOL_SIZE);
        for (int i = 0; i < FIX_POOL_SIZE; i++) {
            Thread.sleep(100);

            pool.execute(() -> {
                runTask(savedDrLoginEntities, uniquePhoneList, endPage);
            });
        }
        countDownLatch.await();

        log.info("syncDoctorDataToUser2 更新记录数：{} savedSize={}，共消耗时间：{} ms", countTotal, savedDrLoginEntities.size(), System.currentTimeMillis() - startTime);
        pool.shutdownNow();
    }

    private void runTask(List<DrLoginEntity> savedDrLoginEntities, List<DrLoginEntity> uniquePhoneList, long endPage) {
        try {
            while (true) {
                int currentPage = setPage();
                if (currentPage > endPage) {
                    break;
                }

                log.info("runTask currentPage={}", currentPage);

                DrLoginEntity drLoginEntity = uniquePhoneList.get(currentPage);
                getSaveUcUserByMobile2(savedDrLoginEntities, drLoginEntity);
            }
        } finally {
            countDownLatch.countDown();
        }
    }

    private int setPage() {
        return page.addAndGet(1);
    }

    private UcLoginInfoEntity buildLoginInfo(DrLoginEntity drLoginEntity) {
        return UcLoginInfoEntity.builder().userId(drLoginEntity.getUcUserId())
                .deviceSn(drLoginEntity.getDeviceSn())
                .accountType(2)
                .platformType(1)
                .model(drLoginEntity.getModel())
                .ip(drLoginEntity.getIp())
                .loginAddr(drLoginEntity.getLoginAddr())
                .createdBy(GlobalConstant.INIT)
                .changedBy(GlobalConstant.INIT)
                .build();
    }

    private UcUserRoleEntity buildDoctorRole(DrLoginEntity drLoginEntity) {
        return UcUserRoleEntity.builder().userId(drLoginEntity.getUcUserId())
                .roleId(AccountTypeEnum.DOCTOR.getLongValue())  // 患者角色id
                .createdBy(GlobalConstant.INIT)
                .changedBy(GlobalConstant.INIT)
                .build();
    }

    private UcUserRoleEntity buildPatientRole(PatientEntity patientEntity) {
        return UcUserRoleEntity.builder().userId(patientEntity.getUcUserId())
                .roleId(AccountTypeEnum.PATIENT.getLongValue()) // 医生角色id
                .createdBy(GlobalConstant.INIT)
                .changedBy(GlobalConstant.INIT)
                .build();
    }

    @Override
    public void syncPatientDataToUser(Integer size, boolean isBatch) throws InterruptedException {
        log.info("start syncPatientDataToUser, size={}, isBatch ={}", size, isBatch);
        updateBatchPatientDataByUcUser();

        synPatientDataToUser2(size, isBatch);

        log.info("end syncPatientDataToUser, size={}, isBatch ={}", size, isBatch);
    }

    private void updateBatchPatientDataByUcUser() {
//        Map<String, Long> unionIdAndUcUserIdMap = this.getUnionIdAndUcUserIdMap();
        long start = System.currentTimeMillis();
        Map<String, Long> unionIdAndUcUserIdMap = patientService.getWxUnionIdAndUcUserIdMap();
        log.info("getWxUnionIdAndUcUserIdMap needTime={} ms", (System.currentTimeMillis() - start));
        if (CollectionUtils.isEmpty(unionIdAndUcUserIdMap)) {
            return;
        }

        QueryWrapper<PatientEntity> wrapper = Wrappers.query();
        wrapper.lambda()
                .eq(PatientEntity::getUcUserId, GlobalConstant.DEFAULT)
                .ne(PatientEntity::getWxUnionId, GlobalConstant.EMPTY_STRING)
                .select(PatientEntity::getId, PatientEntity::getWxUnionId);
        List<PatientEntity> patientEntities = patientService.list(wrapper);
        if (CollectionUtils.isEmpty(patientEntities)) {
            log.info("updateBatchPatientDataByUcUser没有待处理的记录");
            return;
        }

        patientEntities.forEach(patientEntity -> {
            patientEntity.setUcUserId(unionIdAndUcUserIdMap.get(patientEntity.getWxUnionId()));
            patientEntity.setWxUnionId(null);
            patientEntity.setChangedAt(new Date());
        });

        List<PatientEntity> updatePatientEnities = patientEntities.stream().filter(p -> Objects.nonNull(p.getUcUserId())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(updatePatientEnities)) {
            return;
        }
        patientService.updateBatchById(updatePatientEnities);
    }

    private Map<String, Long> getUnionIdAndUcUserIdMap() {
        QueryWrapper<UcUserEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda().select(UcUserEntity::getId, UcUserEntity::getUnionId);
        List<UcUserEntity> ucUserEntities = this.list(queryWrapper);
        return ucUserEntities.stream().collect(Collectors.toMap(UcUserEntity::getUnionId, UcUserEntity::getId));
    }

    private void synPatientDataToUser2(Integer size, boolean isBatch) {
        QueryWrapper<PatientEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda()
                .eq(PatientEntity::getUcUserId, GlobalConstant.DEFAULT)
                .ne(PatientEntity::getWxUnionId, GlobalConstant.EMPTY_STRING)
                .select(PatientEntity::getId, PatientEntity::getPhone, PatientEntity::getNickName, PatientEntity::getName,
                        PatientEntity::getAge, PatientEntity::getIdCard, PatientEntity::getGender, PatientEntity::getHeadUrl,
                        PatientEntity::getWxUnionId, PatientEntity::getAgencyId);
        List<PatientEntity> list = patientService.list(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            log.info("syncPatientDataToUser2没有待处理的记录");
            return;
        }

        // 根据wxUnionId分组
        Map<String, List<PatientEntity>> patientMap = list.stream().collect(Collectors.groupingBy(PatientEntity::getWxUnionId));

        // 获取医生和医助待处理的电话号码列表
//        List<String> doctorAndBsUserInfoPhoneList = this.getDoctorAndBsUserInfoPhoneList();

        List<PatientEntity> singleWxUnionIdPatientList = Lists.newArrayList();
        patientMap.forEach((wxUnionId, patientEntityList) -> {
            if (patientEntityList.size() == 1) {
                singleWxUnionIdPatientList.add(patientEntityList.get(0));
            } else {
                ArrayList<PatientEntity> patientList = patientEntityList.stream()
                        .filter(p -> MobileUtil.isMobileNum(p.getPhone()))
                        .collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(PatientEntity::getPhone))), ArrayList::new));
                if (CollectionUtils.isEmpty(patientList)) { // 没有电话号码
                    singleWxUnionIdPatientList.add(patientEntityList.get(0));
                } else if (patientList.size() == 1) { // 电话号码只有一个
                    singleWxUnionIdPatientList.add(patientList.get(0));
                } else { // 有多个电话号码
                    // 通过医生/医助电话号码找到对应的患者进行注册
//                    PatientEntity patientEntity = patientEntityList.stream()
//                            .filter(p -> doctorAndBsUserInfoPhoneList.contains(p.getPhone()))
//                            .findFirst()
//                            .orElse(getLatestPatient(patientEntityList));
                    // 选择最近的患者，优先取桐庐
                    singleWxUnionIdPatientList.add(getLatestPatient(patientEntityList));
                }
            }
        });

        if (isBatch) {
            // 通过微信unionId批量处理患者数据
            batchProcessPatientByWxUnionId(size, singleWxUnionIdPatientList);
        } else {
            // 通过微信unionId初始化患者数据
            processPatientByWxUnionId(singleWxUnionIdPatientList);
        }

        updateBatchPatientDataByUcUser();
    }

    // 选择最近的患者，优先取桐庐
    private PatientEntity getLatestPatient(List<PatientEntity> patientList) {
        return patientList.stream()
                .sorted(Comparator.comparing(PatientEntity::getId).reversed())
                .filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId()))
                .findFirst().orElse(patientList.get(0));
    }

    private void processPatientByWxUnionId(List<PatientEntity> wxUnionIdPatientList) {
        if (!CollectionUtils.isEmpty(wxUnionIdPatientList)) {
//            List<PatientEntity> uniqueWxUnionIdList = wxUnionIdPatientList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(PatientEntity::getWxUnionId))), ArrayList::new));
            List<List<PatientEntity>> uniqueWxUnionIdBatchList = Lists.partition(wxUnionIdPatientList, 100);
            for (List<PatientEntity> patientEntities : uniqueWxUnionIdBatchList) {
                List<PatientEntity> savedPatientEntities = Lists.newArrayList();

                patientEntities.forEach(patientEntity -> getSaveUcUserByWxUnionId2(savedPatientEntities, patientEntity));

//                if (uniqueWxUnionIdList.size() < FIX_POOL_SIZE) {
//                    patientEntities.forEach(patientEntity -> getSaveUcUserByWxUnionId2(savedPatientEntities, patientEntity));
//                } else {
//                    doTaskByWxUnionId(savedPatientEntities, patientEntities);
//                }

                if (!CollectionUtils.isEmpty(savedPatientEntities)) {
                    // 批量更新patient表中的uc_user_id
                    batchUpdatePatientData(savedPatientEntities);
                }
            }
        }
    }

    private void processPatientByPhone(List<PatientEntity> phonePatientList) {
        if (!CollectionUtils.isEmpty(phonePatientList)) {
            List<PatientEntity> uniquePhoneList = phonePatientList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(PatientEntity::getPhone))), ArrayList::new));
            List<List<PatientEntity>> uniquePhoneBatchList = Lists.partition(uniquePhoneList, 100);

            for (List<PatientEntity> patientEntities : uniquePhoneBatchList) {
                List<PatientEntity> savedPatientEntities = Lists.newArrayList();

                patientEntities.forEach(patientEntity -> getSaveUcUserByMobile2(savedPatientEntities, patientEntity));

                if (!CollectionUtils.isEmpty(savedPatientEntities)) {
                    // 批量更新patient表中的uc_user_id
                    batchUpdatePatientData(savedPatientEntities);
                }
            }
        }
    }

    private void batchProcessPatientByWxUnionId(Integer size, List<PatientEntity> wxUnionIdPatientList) {
        List<PatientEntity> uniqueWxUnionIdList = wxUnionIdPatientList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(PatientEntity::getWxUnionId))), ArrayList::new));
        if (!CollectionUtils.isEmpty(uniqueWxUnionIdList)) {
            List<List<PatientEntity>> uniqueWxUnionIdBatchList = Lists.partition(wxUnionIdPatientList, size);
            uniqueWxUnionIdBatchList.forEach(patientEntities -> batchGetSaveUcUserByPatientWxUnionId(patientEntities));
        }
    }

    private void batchProcessPatientByPhone(Integer size, List<PatientEntity> phonePatientList) {
        List<PatientEntity> uniquePhoneList = phonePatientList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(PatientEntity::getPhone))), ArrayList::new));
        if (!CollectionUtils.isEmpty(uniquePhoneList)) {
            List<List<PatientEntity>> uniquePhoneBatchList = Lists.partition(uniquePhoneList, size);
            uniquePhoneBatchList.forEach(patientEntities -> batchGetSaveUcUserByPatientMobile(patientEntities));
        }
    }

//    private void doTaskByPhone(List<PatientEntity> savedPatientEntities, List<PatientEntity> uniquePhoneList) throws InterruptedException {
//        initParams();
//
//        final long startTime = System.currentTimeMillis();
//
//        final int endPage = uniquePhoneList.size() - 1;
//
//        final ExecutorService pool = Executors.newFixedThreadPool(FIX_POOL_SIZE);
//        for (int i = 0; i < FIX_POOL_SIZE; i++) {
//            pool.execute(() -> {
//                runTaskByPhone(savedPatientEntities, uniquePhoneList, endPage);
//            });
//        }
//        countDownLatch.await();
//
//        log.info("doTaskByPhone 更新记录数：{} savedSize={}，共消耗时间：{} ms", countTotal, savedPatientEntities.size(), System.currentTimeMillis() - startTime);
//        pool.shutdownNow();
//    }

    private void doTaskByWxUnionId(List<PatientEntity> savedPatientEntities, List<PatientEntity> uniqueWxUnionIdList) throws InterruptedException {
        initParams();

        final long startTime = System.currentTimeMillis();

        final int endPage = uniqueWxUnionIdList.size() - 1;

        final ExecutorService pool = Executors.newFixedThreadPool(FIX_POOL_SIZE);
        for (int i = 0; i < FIX_POOL_SIZE; i++) {
            pool.execute(() -> {
                runTaskByWxUnionId(savedPatientEntities, uniqueWxUnionIdList, endPage);
            });
        }
        countDownLatch.await();

        log.info("doTaskByWxUnionId 更新记录数：{} savedSize={}，共消耗时间：{} ms", countTotal, savedPatientEntities.size(), System.currentTimeMillis() - startTime);
        pool.shutdownNow();
    }

//    private void runTaskByPhone(List<PatientEntity> savedPatientEntities, List<PatientEntity> list, int endPage) {
//        try {
//            while (true) {
//                int currentPage = setPage();
//                if (currentPage > endPage) {
//                    break;
//                }
//
//                log.info("runTaskByPhone currentPage={}", currentPage);
//
//                PatientEntity patientEntity = list.get(currentPage);
//                getSaveUcUserByMobile2(savedPatientEntities, patientEntity);
//            }
//        } finally {
//            countDownLatch.countDown();
//        }
//    }

    private void runTaskByWxUnionId(List<PatientEntity> savedPatientEntities, List<PatientEntity> list, int endPage) {
        try {
            while (true) {
                int currentPage = setPage();
                if (currentPage > endPage) {
                    break;
                }

                log.info("runTaskByWxUnionId currentPage={}", currentPage);

                PatientEntity patientEntity = list.get(currentPage);
                getSaveUcUserByWxUnionId2(savedPatientEntities, patientEntity);
            }
        } finally {
            countDownLatch.countDown();
        }
    }

    @Override
    public UcUserEntity selectByMobile(String mobile) {
        if (CharSequenceUtil.isEmpty(mobile)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR.getMessage());
        }
        return getBaseMapper().selectByMobile(mobile);
    }

    @Override
    public UcUserEntity selectByUnionId(String unionId) {
        if (CharSequenceUtil.isEmpty(unionId)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR.getMessage());
        }
        return getBaseMapper().selectByUnionId(unionId);
    }

    @Override
    public UcUserEntity selectByErpId(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowParameterException("erpId不能为空！");
        return getBaseMapper().selectByErpId(erpId);
    }

    private void getSaveUcUserByMobile(List<DrLoginEntity> savedDrLoginEntities, DrLoginEntity drLoginEntity) {
        String mobile = drLoginEntity.getPhoneNum().trim();
        if (mobile.isEmpty() || !MobileUtil.isMobileNum(mobile)) {
            return;
        }

        QueryWrapper<UcUserEntity> userQueryWrapper = Wrappers.query();
        userQueryWrapper.eq("mobile", mobile);
        int count = this.count(userQueryWrapper);
        if (count == 0) {
            // 根据医生的电话号码远程调用用户中台服务的获取用户信息接口
            String userId = this.getUserIdByQueryMobile(mobile);
            if (StringUtils.isEmpty(userId)) {
                // 根据医生的电话号码远程调用用户中台服务的注册用户信息接口
                userId = this.getUserIdByRegisterMobile(mobile, null);
            }

            if (StringUtils.isEmpty(userId)) {
                log.error("getSaveUcUserByMobile获取userId失败, mobile={}", mobile);
            } else {
                // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
                UcUserEntity ucUserEntity = UcUserEntity.builder().id(Long.valueOf(userId))
                        .mobile(mobile)
                        .pwd(drLoginEntity.getPassword())
                        .salt(drLoginEntity.getSalt())
                        .createdBy(GlobalConstant.INIT.intValue())
                        .changedBy(GlobalConstant.INIT.intValue())
                        .build();

                DoctorEntity doctorEntity = doctorService.getDoctorByUserId(drLoginEntity.getId() + "");
                if (doctorEntity != null) {
                    ucUserEntity.setRealName(doctorEntity.getName());
                    ucUserEntity.setGender(doctorEntity.getGender());
                    ucUserEntity.setIdCard(doctorEntity.getIdNo());
                }

                if (this.saveOrUpdate(ucUserEntity)) {
                    drLoginEntity.setUcUserId(ucUserEntity.getId());
                    drLoginEntity.setChangedBy(GlobalConstant.INIT + "");
                    savedDrLoginEntities.add(drLoginEntity);
                }
            }
        }
    }

    private void getSaveUcUserByMobile2(List<DrLoginEntity> savedDrLoginEntities, DrLoginEntity drLoginEntity) {
        String mobile = drLoginEntity.getPhoneNum().trim();
        if (mobile.isEmpty() || !MobileUtil.isMobileNum(mobile)) {
            return;
        }

        // 根据医生的电话号码远程调用用户中台服务的获取用户信息接口
        String userId = this.getUserIdByQueryMobile(mobile);
        if (StringUtils.isEmpty(userId)) {
            // 根据医生的电话号码远程调用用户中台服务的注册用户信息接口
            userId = this.getUserIdByRegisterMobile(mobile, null);
        }

        if (StringUtils.isEmpty(userId)) {
            log.error("getSaveUcUserByMobile获取userId失败, mobile={}", mobile);
        } else {
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(Long.valueOf(userId))
                    .mobile(mobile)
                    .pwd(drLoginEntity.getPassword())
                    .salt(drLoginEntity.getSalt())
                    .createdBy(GlobalConstant.INIT.intValue())
                    .changedBy(GlobalConstant.INIT.intValue())
                    .build();

            DoctorEntity doctorEntity = doctorService.getDoctorByUserId(drLoginEntity.getId() + "");
            if (doctorEntity != null) {
                ucUserEntity.setRealName(doctorEntity.getName());
                ucUserEntity.setGender(doctorEntity.getGender());
                ucUserEntity.setIdCard(doctorEntity.getIdNo());
            }

            if (this.saveOrUpdate(ucUserEntity)) {
                drLoginEntity.setUcUserId(ucUserEntity.getId());
                drLoginEntity.setChangedBy(GlobalConstant.INIT + "");
                savedDrLoginEntities.add(drLoginEntity);

//                countTotal.addAndGet(1L);
            }
        }
    }

    private void batchGetSaveUcUserByDoctorMobile(List<DrLoginEntity> drLoginEntities) {
        // 获取有效电话号码的登录医生列表
        List<DrLoginEntity> mobileDrLoginEntities = drLoginEntities.stream()
                .filter(d -> StringUtils.isNotEmpty(d.getPhoneNum()) && MobileUtil.isMobileNum(d.getPhoneNum()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(mobileDrLoginEntities)) {
            return;
        }

        // 构建向用户中台服务的批量注册接口的请求参数
        List<MobileRegisterDTO> mobileRegisterList = mobileDrLoginEntities.stream().map(this::buildMobileRegisterDTO)
                .collect(Collectors.toList());
        // 返回批量注册接口结果
        Map<String, Long> mobileRegisterMap = this.batchGetUserIdByRegisterMobile(mobileRegisterList);

        // 构建电话号码为key，value为对应登录医生的Map
        Map<String, DrLoginEntity> mobileDrLoginMap = mobileDrLoginEntities.stream().collect(Collectors.toMap(DrLoginEntity::getPhoneNum, Function.identity()));

        List<DrLoginEntity> savedDrLoginEntities = Lists.newArrayList();
        mobileRegisterMap.forEach((mobile, userId) -> {
            DrLoginEntity drLoginEntity = mobileDrLoginMap.get(mobile);
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(Long.valueOf(userId))
                    .mobile(mobile)
                    .pwd(drLoginEntity.getPassword())
                    .salt(drLoginEntity.getSalt())
                    .createdBy(GlobalConstant.INIT.intValue())
                    .changedBy(GlobalConstant.INIT.intValue())
                    .build();

            DoctorEntity doctorEntity = doctorService.getDoctorByUserId(drLoginEntity.getId() + "");
            if (doctorEntity != null) {
                ucUserEntity.setRealName(doctorEntity.getName());
                ucUserEntity.setGender(doctorEntity.getGender());
                ucUserEntity.setIdCard(doctorEntity.getIdNo());
            }

            if (this.saveOrUpdate(ucUserEntity)) {
                drLoginEntity.setUcUserId(ucUserEntity.getId());
                drLoginEntity.setChangedBy(GlobalConstant.INIT + "");
                savedDrLoginEntities.add(drLoginEntity);
            }
        });

        if (!CollectionUtils.isEmpty(savedDrLoginEntities)) {
            batchProcessDoctorData(savedDrLoginEntities);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchProcessDoctorData(List<DrLoginEntity> savedDrLoginEntities) {
        // 批量更新dr_login表中的uc_user_id
        drLoginService.updateBatchById(savedDrLoginEntities);

        // 批量构建医生角色对象，并保存到角色表中
//        List<UcUserRoleEntity> ucUserRoleEntities = savedDrLoginEntities.stream().map(this::buildDoctorRole).collect(Collectors.toList());
//        ucUserRoleService.saveBatch(ucUserRoleEntities);

        // 批量构建设备信息对象，并保存到设备表中
        List<UcLoginInfoEntity> ucLoginInfoEntities = savedDrLoginEntities.stream().map(this::buildLoginInfo).collect(Collectors.toList());
        ucLoginInfoService.saveBatch(ucLoginInfoEntities);
    }

    private void batchGetSaveUcUserByPatientMobile(List<PatientEntity> patientEntities) {
        // 构建向用户中台服务的批量注册接口的请求参数
        List<MobileRegisterDTO> mobileRegisterList = patientEntities.stream().map(this::buildMobileRegisterDTO)
                .collect(Collectors.toList());
        // 返回批量注册接口结果
        Map<String, Long> mobileRegisterMap = this.batchGetUserIdByRegisterMobile(mobileRegisterList);
        if (CollectionUtils.isEmpty(mobileRegisterMap)) {
            return;
        }

        // 构建电话号码为key，value为对应患者的Map
        Map<String, PatientEntity> mobilePatientMap = patientEntities.stream().collect(Collectors.toMap(PatientEntity::getPhone, Function.identity()));

        List<PatientEntity> savedPatientEntities = Lists.newArrayList();

        mobileRegisterMap.forEach((mobile, userId) -> {
            PatientEntity patientEntity = mobilePatientMap.get(mobile);
            if (Objects.isNull(patientEntity)) {
                return;
            }
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(userId)
                    .nickname(patientEntity.getNickName())
                    .realName(patientEntity.getName())
                    .age(patientEntity.getAge())
                    .idCard(patientEntity.getIdCard())
                    .gender(getUcUserGenderFromPatient(patientEntity))
                    .mobile(mobile)
                    .headUrl(patientEntity.getHeadUrl())
                    .unionId(StringUtils.isEmpty(patientEntity.getWxUnionId()) ? null : patientEntity.getWxUnionId())
                    .changedBy(-11)
                    .build();
            if (this.saveOrUpdate(ucUserEntity)) {
                PatientEntity updatePatientEntity = getUpdatePatientEntity(userId, patientEntity);
                savedPatientEntities.add(updatePatientEntity);
            }
        });

        if (!CollectionUtils.isEmpty(savedPatientEntities)) {
            batchUpdatePatientData(savedPatientEntities);
        }

    }

    //    @Transactional(rollbackFor = Exception.class)
    public void batchUpdatePatientData(List<PatientEntity> savedPatientEntities) {
        // 批量更新patient表中的uc_user_id
        patientService.updateBatchById(savedPatientEntities);

//        List<UcUserRoleEntity> ucUserRoleEntities = savedPatientEntities.stream().map(this::buildPatientRole).collect(Collectors.toList());
//        ucUserRoleService.saveBatch(ucUserRoleEntities);
    }

    private void batchGetSaveUcUserByPatientWxUnionId(List<PatientEntity> patientEntities) {
        // 构建向用户中台服务的批量注册接口的请求参数
        List<WxUnionIdRegisterDTO> wxUnionIdRegisterList = patientEntities.stream().map(this::buildWxUnionIdRegisterDTO)
                .collect(Collectors.toList());
        // 返回批量注册接口结果
        Map<String, Long> wxUnionIdRegisterMap = this.batchGetUserIdByRegisterWxUnionId(wxUnionIdRegisterList);
        if (CollectionUtils.isEmpty(wxUnionIdRegisterMap)) {
            return;
        }

        // 构建微信unionid为key，value为对应患者的Map
        Map<String, PatientEntity> wxUnionIdPatientMap = patientEntities.stream().collect(Collectors.toMap(PatientEntity::getWxUnionId, Function.identity()));

        List<PatientEntity> savedPatientEntities = Lists.newArrayList();

        wxUnionIdRegisterMap.forEach((wxUnionId, userId) -> {
            PatientEntity patientEntity = wxUnionIdPatientMap.get(wxUnionId);
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(userId)
                    .unionId(wxUnionId)
                    .nickname(patientEntity.getNickName())
                    .realName(patientEntity.getName())
                    .age(patientEntity.getAge())
                    .idCard(patientEntity.getIdCard())
                    .gender(getUcUserGenderFromPatient(patientEntity))
                    .mobile(patientEntity.getPhone())
                    .headUrl(patientEntity.getHeadUrl())
                    .createdBy(GlobalConstant.INIT.intValue())
                    .changedBy(GlobalConstant.INIT.intValue())
                    .build();
            if (this.saveOrUpdate(ucUserEntity)) {
                PatientEntity updatePatientEntity = getUpdatePatientEntity(userId, patientEntity);
                savedPatientEntities.add(updatePatientEntity);
            }
        });

        if (!CollectionUtils.isEmpty(savedPatientEntities)) {
            // 批量更新patient表中的uc_user_id
            batchUpdatePatientData(savedPatientEntities);
        }

    }

    private PatientEntity getUpdatePatientEntity(Long userId, PatientEntity patientEntity) {
        Long patientId = patientEntity.getId();
        PatientEntity updatePatientEntity = new PatientEntity();
        updatePatientEntity.setId(patientId);
        updatePatientEntity.setUcUserId(userId);
        updatePatientEntity.setChangedAt(new Date());

        if (FlagEnum.UNSUBSCRIBE.getCode().equals(patientEntity.getFlag())) {
            updatePatientEntity.setFlag(FlagEnum.UNSUBSCRIBE_INIT.getCode());
        }
        return updatePatientEntity;
    }

    private MobileRegisterDTO buildMobileRegisterDTO(DrLoginEntity drLoginEntity) {
        return MobileRegisterDTO.builder()
                .mobile(drLoginEntity.getPhoneNum())
                .build();
    }

    private MobileRegisterDTO buildMobileRegisterDTO(PatientEntity patientEntity) {
        return MobileRegisterDTO.builder()
                .mobile(patientEntity.getPhone())
                .name(patientEntity.getName())
                .build();
    }

    private WxUnionIdRegisterDTO buildWxUnionIdRegisterDTO(PatientEntity patientEntity) {
        return WxUnionIdRegisterDTO.builder()
                .wxUnionId(patientEntity.getWxUnionId())
                .phone(patientEntity.getPhone())
                .name(patientEntity.getName())
                .build();
    }

    private void getSaveUcUserByMobile(List<PatientEntity> patientEntities, PatientEntity patientEntity) {
        String mobile = patientEntity.getPhone().trim();
        String name = patientEntity.getName();

        QueryWrapper<UcUserEntity> userQueryWrapper = Wrappers.query();
        userQueryWrapper.eq("mobile", mobile);

        UcUserEntity ucUserDb = this.getOne(userQueryWrapper);
        if (ucUserDb == null) {
            // 根据患者的电话号码远程调用用户中台服务的获取用户信息接口
            String userId = this.getUserIdByQueryMobile(mobile);
            if (StringUtils.isEmpty(userId)) {
                // 根据患者的电话号码远程调用用户中台服务的注册用户信息接口
                userId = this.getUserIdByRegisterMobile(mobile, name);
            }

            if (StringUtils.isEmpty(userId)) {
                log.error("getSaveUcUserByMobile获取userId失败, mobile={}", mobile);
            } else {
                // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
                UcUserEntity ucUserEntity = UcUserEntity.builder().id(Long.valueOf(userId))
                        .nickname(patientEntity.getNickName())
                        .realName(name)
                        .age(patientEntity.getAge())
                        .idCard(patientEntity.getIdCard())
                        .gender(getUcUserGenderFromPatient(patientEntity))
                        .mobile(mobile)
                        .headUrl(patientEntity.getHeadUrl())
//                        .accountStatus(getUcUserAccountStatusFromPatient(patientEntity))
                        .createdAt(new Date())
                        .createdBy(0)
                        .build();
                if (this.save(ucUserEntity)) {
                    patientEntity.setUcUserId(ucUserEntity.getId());
                    patientEntities.add(patientEntity);
                }
            }
        } else if (Objects.isNull(ucUserDb.getUnionId())) {
            ucUserDb.setUnionId(patientEntity.getWxUnionId());
            ucUserDb.setNickname(patientEntity.getNickName());
            ucUserDb.setRealName(patientEntity.getName());
            ucUserDb.setAge(patientEntity.getAge());
            ucUserDb.setIdCard(patientEntity.getIdCard());
            ucUserDb.setGender(getUcUserGenderFromPatient(patientEntity));
            ucUserDb.setHeadUrl(patientEntity.getHeadUrl());
//            ucUserDb.setAccountStatus(getUcUserStatusFromPatient(patientEntity));
            ucUserDb.setChangedBy(0);

            if (this.updateById(ucUserDb)) {
                patientEntity.setUcUserId(ucUserDb.getId());
                patientEntities.add(patientEntity);
            }
        }
    }

    private void getSaveUcUserByMobile2(List<PatientEntity> patientEntities, PatientEntity patientEntity) {
        String mobile = patientEntity.getPhone().trim();
        String name = patientEntity.getName();

        // 根据患者的电话号码远程调用用户中台服务的获取用户信息接口
        String userId = this.getUserIdByQueryMobile(mobile);
        if (StringUtils.isEmpty(userId)) {
            // 根据患者的电话号码远程调用用户中台服务的注册用户信息接口
            userId = this.getUserIdByRegisterMobile(mobile, name);
        }

        if (StringUtils.isEmpty(userId)) {
            log.error("getSaveUcUserByMobile获取userId失败, mobile={}", mobile);
        } else {
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(Long.valueOf(userId))
                    .nickname(patientEntity.getNickName())
                    .realName(name)
                    .age(patientEntity.getAge())
                    .idCard(patientEntity.getIdCard())
                    .gender(getUcUserGenderFromPatient(patientEntity))
                    .mobile(mobile)
                    .headUrl(patientEntity.getHeadUrl())
                    .unionId(StringUtils.isEmpty(patientEntity.getWxUnionId()) ? null : patientEntity.getWxUnionId())
                    .changedBy(-11)
                    .build();
            if (this.saveOrUpdate(ucUserEntity)) {
                PatientEntity updatePatientEntity = getUpdatePatientEntity(ucUserEntity.getId(), patientEntity);
                patientEntities.add(updatePatientEntity);
//                countTotal.addAndGet(1L);
            }
        }
    }

    private Integer getUcUserGenderFromPatient(PatientEntity patientEntity) {
        /**
         * uc_user表：性别 0：男性 1：女性 2：未知
         * patient表：性别 0：女性 1：男性 2：未知
         */
        Integer gender = patientEntity.getGender();
        if ("0".equals(gender)) {
            return 1;
        } else if ("1".equals(gender)) {
            return 0;
        }
        return gender;
    }

    private Integer getWxInfoSexFromPatient(PatientEntity patientEntity) {
        /**
         * uc_weixin_info表：性别 0：未知 1：男性 2：女性
         *        patient表：性别 0：女性 1：男性 2：未知
         */
        Integer gender = patientEntity.getGender();
        if ("0".equals(gender)) {
            return 2;
        } else if ("1".equals(gender)) {
            return 1;
        }
        return gender;
    }

    private Integer getUcUserAccountStatusFromPatient(PatientEntity patientEntity) {
        /**
         * uc_user表：   状态 0：禁用  1：正常
         * patient表：账户状态 0：正常  1：禁用
         */
        Integer accountStatus = patientEntity.getAccountStatus();
        if ("0".equals(accountStatus)) {
            return 1;
        } else if ("1".equals(accountStatus)) {
            return 0;
        }
        return accountStatus;
    }

    private void getSaveUcUserByWxUnionId2(List<PatientEntity> savedPatientEntities, PatientEntity patientEntity) {
        String wxUnionId = patientEntity.getWxUnionId();
        String phone = patientEntity.getPhone();
        String name = patientEntity.getName();
        // 根据微信的unionId远程调用用户中台服务的获取用户信息接口
        String userId = this.getUserIdByQueryWxUnionId(phone, wxUnionId);
        if (StringUtils.isEmpty(userId)) {
            // 根据微信的unionId远程调用用户中台服务的注册用户信息接口
            WxUnionIdRegisterDTO dto = WxUnionIdRegisterDTO.builder()
                    .wxUnionId(wxUnionId)
                    .phone(phone)
                    .name(name)
                    .build();
            userId = this.getUserIdByRegisterWxUnionId(dto);

            if ("-2010".equals(userId)) { // 只能根据微信注册
                patientEntity.setPhone(null);

                userId = this.getUserIdByQueryWxUnionId(null, wxUnionId);
            }
        }

        if (StringUtils.isEmpty(userId)) {
            log.error("getSaveUcUserByWxUnionId获取userId失败, wxUnionId={}", wxUnionId);
        } else {
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(Long.valueOf(userId))
                    .unionId(wxUnionId)
                    .nickname(patientEntity.getNickName())
                    .realName(name)
                    .age(patientEntity.getAge())
                    .idCard(patientEntity.getIdCard())
                    .gender(getUcUserGenderFromPatient(patientEntity))
                    .mobile(patientEntity.getPhone())
                    .headUrl(patientEntity.getHeadUrl())
                    .createdBy(GlobalConstant.INIT.intValue())
                    .changedBy(GlobalConstant.INIT.intValue())
                    .build();
            if (this.saveOrUpdate(ucUserEntity)) {
                PatientEntity updatePatientEntity = getUpdatePatientEntity(ucUserEntity.getId(), patientEntity);
                savedPatientEntities.add(updatePatientEntity);
//                countTotal.addAndGet(1L);
            }
        }
    }

    /**
     * @description: 通过电话号码获取用户id（网络波动时重试3次）
     * @param: mobile
     * @author: Mars
     * @date: 2021/8/30 14:11
     */
    public String getUserIdByQueryMobile(String mobile) {

        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                long start = System.currentTimeMillis();
                responseJ = StrongAccountClient.queryUserInfoByMobile(mobile);
                log.info("getUserIdByQueryMobile 耗时：{}ms", (System.currentTimeMillis() - start));
                break;
            } catch (Exception e) {
                count++;
            }
        } while (count <= 3);

        if (count > 3) {
            log.error("queryUserInfoByMobile重试三次后仍然出现网络超时，mobile={}", mobile);
            throw new BusinessException("网络异常");
        }

        if (responseJ == null || !responseJ.containsKey("code")) {
            log.error("queryUserInfoByMobile查询失败，mobile={}， responseJ={}", mobile, responseJ);
            throw new BusinessException("查询失败");
        }

        JSONObject dataJ = responseJ.getJSONObject("data");
        if (dataJ == null || !dataJ.containsKey("userId")) {
            return null;
        }

        return dataJ.getString("userId");
    }

    /**
     * @description: 通过微信unionId获取用户id（网络波动时重试3次）
     * @param: wxUnionId
     * @author: Mars
     * @date: 2021/8/30 14:11
     */
    public String getUserIdByQueryWxUnionId(String phone, String wxUnionId) {
        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                responseJ = StrongAccountClient.queryUserInfoByWxUnionId(phone, wxUnionId);
                break;
            } catch (Exception e) {
                count++;
            }
        } while (count <= 3);

        if (count > 3) {
            log.error("queryUserInfoByWxUnionId重试三次后仍然出现网络超时，phone={}, wxUnionId={}", phone, wxUnionId);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        if (responseJ == null || !responseJ.containsKey("code")) {
            log.error("queryUserInfoByWxUnionId查询失败，phone={}, wxUnionId={}, responseJ={}", phone, wxUnionId, responseJ);
            throw new BusinessException("查询失败");
        }

        JSONObject dataJ = responseJ.getJSONObject("data");
        if (dataJ == null || !dataJ.containsKey("userId")) {
            log.error("queryUserInfoByWxUnionId查询失败，phone={}, wxUnionId={}, responseJ={}", phone, wxUnionId, responseJ);
            return null;
        }

        return dataJ.getString("userId");
    }

    /**
     * @description: 通过微信unionId获取用户id（网络波动时重试3次）
     * @param: wxUnionId
     * @author: Mars
     * @date: 2021/8/30 14:11
     */
    public String getUserIdByQueryAliPayId(String phone, String aliPayId) {
        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                responseJ = StrongAccountClient.queryUserInfoByAliPayId(phone, aliPayId);
                break;
            } catch (Exception e) {
                count++;
            }
        } while (count <= 3);

        if (count > 3) {
            log.error("getUserIdByQueryAliPayId重试三次后仍然出现网络超时，phone={}, aliPayId={}", phone, aliPayId);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        if (responseJ == null || !responseJ.containsKey("code")) {
            log.error("getUserIdByQueryAliPayId查询失败，phone={}, aliPayId={}, responseJ={}", phone, aliPayId, responseJ);
            throw new BusinessException("查询失败");
        }

        JSONObject dataJ = responseJ.getJSONObject("data");
        if (dataJ == null || !dataJ.containsKey("userId")) {
            log.error("getUserIdByQueryAliPayId查询失败，phone={}, aliPayId={}, responseJ={}", phone, aliPayId, responseJ);
            return null;
        }

        return dataJ.getString("userId");
    }

    /**
     * @description: 通过微信erpId获取用户id（网络波动时重试3次）
     */
    @Override
    public String getUserIdByQueryErpId(String erpId) {
        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                responseJ = StrongAccountClient.queryUserInfoByErpId(erpId);
                break;
            } catch (Exception e) {
                count++;
            }
        } while (count <= 3);

        if (count > 3) {
            log.error("getUserIdByQueryErpId重试三次后仍然出现网络超时，wxUnionId={}", erpId);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        if (responseJ == null || !responseJ.containsKey("code")) {
            log.error("getUserIdByQueryErpId查询失败，wxUnionId={}, responseJ={}", erpId, responseJ);
            throw new BusinessException("查询失败");
        }

        JSONObject dataJ = responseJ.getJSONObject("data");
        if (dataJ == null || !dataJ.containsKey("userId")) {
            return null;
        }

        return dataJ.getString("userId");
    }

    /**
     * @description: 通过电话号码注册用户，得到用户id（网络波动时重试3次）
     * @param: mobile
     * @param: name
     * @author: Mars
     * @date: 2021/8/30 14:11
     */
    public String getUserIdByRegisterMobile(String mobile, String name) {
        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                responseJ = StrongAccountClient.registerUserInfoByMobile(mobile, name);
                if (responseJ == null || !responseJ.containsKey("code")) {
                    log.error("registerUserInfoByMobile注册用户失败，mobile={}, responseJ={}", mobile, responseJ);
                    return null;
                }

                JSONObject dataJ = responseJ.getJSONObject("data");
                if (dataJ == null || !dataJ.containsKey("userInfo")) {
                    log.error("registerUserInfoByMobile获取用户信息失败，mobile={}, responseJ={}", mobile, responseJ);
                    return null;
                }

                JSONObject userInfoJ = dataJ.getJSONObject("userInfo");
                return userInfoJ.getString("userId");
            } catch (Exception e) {
                // 注册出现调用超时时调用查询用户信息接口，确认是否已完成注册
                String userId = this.getUserIdByQueryMobile(mobile);
                if (userId != null) {
                    return userId;
                }
                count++;
            }
        } while (count <= 2);

        if (count > 2) {
            log.error("registerUserInfoByMobile重试两次后仍然出现网络超时，mobile={}", mobile);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        return null;
    }

    public Map<String, Long> batchGetUserIdByRegisterWxUnionId(List<WxUnionIdRegisterDTO> dtoList) {
        long start = System.currentTimeMillis();
        JSONObject responseJ = StrongAccountClient.batchRegisterUserInfoByWxUnionId(dtoList);
        log.info("batchRegisterUserInfoByWxUnionId耗时：{} ms", (System.currentTimeMillis() - start));

        if (responseJ == null || !responseJ.containsKey("code")) {
            log.error("batchRegisterUserInfoByWxUnionId批量注册用户异常，dtoList={}, responseJ={}", dtoList, responseJ);
            return null;
        }

        JSONObject dataJ = responseJ.getJSONObject("data");
        if (dataJ == null || !dataJ.containsKey("userInfos")) {
            log.error("batchRegisterUserInfoByWxUnionId获取用户信息失败，dtoList={}, responseJ={}", dtoList, responseJ);
            return null;
        }

        JSONArray userInfoArr = dataJ.getJSONArray("userInfos");
        if (CollectionUtils.isEmpty(userInfoArr)) {
            log.error("batchRegisterUserInfoByWxUnionId获取用户信息为空，dtoList={}, responseJ={}", dtoList, responseJ);
            return null;
        }
        Map<String, Long> resultMap = Maps.newHashMap();
        for (Object userInfoObj : userInfoArr) {
            JSONObject userInfoJ = (JSONObject) userInfoObj;
            if (!userInfoJ.containsKey("userId")) {
                log.error("batchRegisterUserInfoByWxUnionId获取userId失败，userInfoJ={}", userInfoJ);
                continue;
            }

            JSONObject thirdPartyPlatformAccount = userInfoJ.getJSONObject("thirdPartyPlatformAccount");
            if (thirdPartyPlatformAccount == null || !thirdPartyPlatformAccount.containsKey("account")) {
                log.error("batchRegisterUserInfoByWxUnionId获取account失败，userInfoJ={}", userInfoJ);
                continue;
            }

            resultMap.put(thirdPartyPlatformAccount.getString("account"), userInfoJ.getLong("userId"));
        }

        return resultMap;
    }

    @Override
    public Map<String, Long> batchGetUserIdByRegisterMobile(List<MobileRegisterDTO> dtoList) {
        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                long start = System.currentTimeMillis();
                responseJ = StrongAccountClient.batchRegisterUserInfoByMobile(dtoList);
                log.info("batchRegisterUserInfoByMobile耗时：{} ms", (System.currentTimeMillis() - start));

                if (responseJ == null || !responseJ.containsKey("code")) {
                    log.error("batchRegisterUserInfoByMobile批量注册用户异常，dtoList={}, responseJ={}", dtoList, responseJ);
                    return null;
                }

                JSONObject dataJ = responseJ.getJSONObject("data");
                if (dataJ == null || !dataJ.containsKey("userInfos")) {
                    log.error("batchRegisterUserInfoByMobile获取用户信息失败，dtoList={}, responseJ={}", dtoList, responseJ);
                    return null;
                }

                JSONArray userInfoArr = dataJ.getJSONArray("userInfos");
                Map<String, Long> resultMap = Maps.newHashMap();
                for (Object userInfoObj : userInfoArr) {
                    JSONObject userInfoJ = (JSONObject) userInfoObj;
                    if (!userInfoJ.containsKey("userId")) {
                        log.error("batchRegisterUserInfoByMobile获取用户id失败，userInfoJ={}", userInfoJ);
                    } else {
                        resultMap.put(userInfoJ.getString("mobile"), userInfoJ.getLong("userId"));
                    }
                }

                return resultMap;
            } catch (Exception e) {
                count++;
            }
        } while (count <= 2);

        if (count > 2) {
            log.error("batchRegisterUserInfoByMobile重试两次后仍然出现网络超时，dtoList={}", dtoList);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        return null;
    }

    @Override
    public void processDoctorAndPatientData() {
//        drLoginDao.updateUcUserIdByUcUser();
        patientService.updateUcUserIdByUcUser();
        doctorDao.updateUcUserIdByUcUser();
    }

    @Override
    public void updateUcUserIdForBusinessData(String tableName, String field) {
        if ("ucDoctorId".equals(field)) {
            baseMapper.updateUcDoctorIdForBusinessData(tableName);
        } else if ("ucPatientId".equals(field)) {
            baseMapper.updateUcPatientIdForBusinessData(tableName);
        } else if ("userId".equals(field)) {
            baseMapper.updateUcPatientIdForBusinessDataByUserId(tableName);
        } else {
            baseMapper.updateUcDoctorIdForBusinessData(tableName);
            baseMapper.updateUcPatientIdForBusinessData(tableName);
        }
    }

    @Override
    public List<String> getDoctorAndBsUserInfoPhoneList() {
        List<String> phoneList = Lists.newArrayList();
        List<String> doctorPhoneList = drLoginDao.getPhoneList();
        if (!CollectionUtils.isEmpty(doctorPhoneList)) {
            phoneList.addAll(doctorPhoneList);
        }
        List<String> bsUserInfoPhoneList = bsUserInfoDao.getPhoneList();
        if (!CollectionUtils.isEmpty(bsUserInfoPhoneList)) {
            phoneList.addAll(bsUserInfoPhoneList);
        }

        return phoneList;
    }

    @Override
    public Long getPatientInitPendingCount() {
        return patientDao.getInitUcUserIdPendingCount();
    }

    @Override
    public Long getDoctorInitPendingCount() {
        List<String> initUcUserIdPendingPhone = drLoginDao.getInitUcUserIdPendingPhone();
        return initUcUserIdPendingPhone.stream().filter(MobileUtil::isMobileNum).count();
    }

    @Override
    public Long getBsUserInfoInitPendingCount() {
        return bsUserInfoDao.getInitUcUserIdPendingCount();
    }

    @Override
    public void batchUpdateDoctorUcUserIdByDrLogin() {
        QueryWrapper<DrLoginEntity> wrapper = Wrappers.query();
        wrapper.lambda()
                .gt(DrLoginEntity::getUcUserId, GlobalConstant.DEFAULT)
                .select(DrLoginEntity::getId, DrLoginEntity::getUcUserId);
        List<DrLoginEntity> drLoginEntities = drLoginService.list(wrapper);
        if (CollectionUtils.isEmpty(drLoginEntities)) {
            return;
        }

        Map<Long, Long> drLoginIdAndUcUserIdMap = drLoginEntities.stream().collect(Collectors.toMap(d -> d.getId(), d -> d.getUcUserId()));

        List<DoctorEntity> pendingDoctor = getPendingDoctor();

        List<DoctorEntity> updateDoctorList = Lists.newArrayList();
        for (DoctorEntity doctorEntity : pendingDoctor) {
            Long ucUserId = drLoginIdAndUcUserIdMap.get(doctorEntity.getUserId());

            if (Objects.nonNull(ucUserId)) {
                DoctorEntity updateDoctorEntity = new DoctorEntity();
                updateDoctorEntity.setId(doctorEntity.getId());
                updateDoctorEntity.setUcUserId(ucUserId);
                updateDoctorList.add(updateDoctorEntity);
            }
        }

        if (!CollectionUtils.isEmpty(updateDoctorList)) {
            doctorService.updateBatchById(updateDoctorList);
        }
    }

    private List<DoctorEntity> getPendingDoctor() {
        QueryWrapper<DoctorEntity> wrapper = Wrappers.query();
        wrapper.lambda()
                .eq(DoctorEntity::getUcUserId, GlobalConstant.DEFAULT)
                .select(DoctorEntity::getId, DoctorEntity::getUserId);
        return doctorService.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleChangeMobile(Long ucUserId, String newMobile, Boolean needUpdateDoctor) {
        handleChangeMobile(ucUserId, newMobile, needUpdateDoctor, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleChangeMobileForCms(String oldMobile, String newMobile, Boolean needUpdateDoctor) {
        Ensure.that(oldMobile).isNotNullOrEmpty().orThrowBusinessException("旧手机参数不能为空");
        Ensure.that(newMobile).isNotNullOrEmpty().orThrowBusinessException("新手机不能为空");

        UcUserEntity ucUser = selectByMobile(oldMobile);
        if (null != ucUser) {
            handleChangeMobile(ucUser.getId(), newMobile, needUpdateDoctor);
        } else {
            throw new BusinessException("原手机号对应的账号不存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleChangeMobile(Long ucUserId, String newMobile, Boolean needUpdateDoctor, Boolean isPatientLogout) {
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("用户中心ID不能为空！");
        Ensure.that(newMobile).isNotNullOrEmpty().orThrowParameterException("新手机不能为空！");
        IBaseResult exec = new PhoneVerify(newMobile).exec();
        if (Boolean.FALSE.equals(ResultStatus.isSuccess(exec))) {
            throw new BusinessException(exec.getMessage());
        }

        UcUserEntity oldUser = getBaseMapper().selectById(ucUserId);
        Ensure.that(oldUser).isNotNull().orThrowBusinessException("旧用户不存在，不需要换绑");
        Ensure.that(oldUser.getUcRoleList()).isNotEmpty().orThrowBusinessException("旧用户不存在角色");

        if (newMobile.equalsIgnoreCase(oldUser.getMobile())) {
            throw new BusinessException("原手机号与新手机号不能相同");
        }

        UcUserEntity newUcUser = getBaseMapper().selectByMobile(newMobile);
        if (null == newUcUser) {
            oldUser.setMobile(newMobile);
            updateById(oldUser);

            // 判断是否存在患者角色
            if (oldUser.getUcRoleList().stream().anyMatch(x -> AccountTypeEnum.isPatient(x.getId().intValue()))) {
                List<PatientEntity> patientEntities = patientService.selectByUcUserId(oldUser.getId());
                patientEntities.forEach(patient -> {
                    patient.setPhone(newMobile);
                    patientService.saveOrUpdate(patient);
                });

                // 患者端退出登录
                if (Boolean.TRUE.equals(isPatientLogout)) {
                    log.info("[患者退出登录]ucUserId:{}", ucUserId);
                    loginFacade.logoutById(AccountTypeEnum.PATIENT.getValue(), ucUserId);
                }
            }

            if (Boolean.TRUE.equals(needUpdateDoctor) && oldUser.getUcRoleList().stream().anyMatch(x -> AccountTypeEnum.isDoctor(x.getId().intValue()))) {
                DoctorEntity doctor = doctorService.getDoctorByUcUserId(ucUserId);
                Ensure.that(doctor).isNotNull().orThrowBusinessException("医生不存在");
                Ensure.that(doctor.getUserId()).isNotNull().orThrowBusinessException("医生不存在");
                doctor.setPhone(newMobile);
                doctorService.saveOrUpdate(doctor);

                DrLoginEntity drLogin = drLoginService.getById(doctor.getUserId());
                drLogin.setPhoneNum(newMobile);
                drLogin.setToken(CharSequenceUtil.EMPTY);
                drLogin.setChangedAt(new Date());
                drLoginService.updateById(drLogin);

                // 修改电子签名预留手机号
                if (DoctorConstant.RECORD_STATUS_SUCCESS == doctor.getRecordStatus()) {
                    try {
                        log.info("修改爱签手机号, 用户中心ID：{}，手机：{}", ucUserId, newMobile);
                        recomFeginClient.esignPhoneModify(doctor.getId(), newMobile);
                    } catch (Exception e) {
                        log.error("修改电子签名手机号失败, 用户中心ID：{}，手机：{}", ucUserId, newMobile, e);
                        throw new BusinessException("修改爱签手机失败");
                    }

                }

                // 医生端退出登录
                log.info("[医生退出登录]doctorId:{}", doctor.getId());
                doctorFeignClient.logout(doctor.getId());
                loginFacade.logoutById(AccountTypeEnum.DOCTOR.getValue(), doctor.getUcUserId());
            }

            StrongAccountClient.modifyMobile(newMobile, oldUser.getId());
        } else {
            throw new BusinessException("新手机号已注册账号，无法换绑");
        }
    }

    /**
     * 患者注销
     *
     * @param phone
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelPatient(String phone) {
        log.info("start invoke cancelPatient,phone:{},userId:{}", phone, UserUtil.getUserId());
        String randomPrefix = "--" + RandomUtil.randomString(4);
        if (StrUtil.isEmpty(phone)) {
            throw new BusinessException("手机号格式不正确");
        }
        PatientEntity patientEntity = patientService.getBaseMapper().selectOne(new LambdaQueryWrapper<PatientEntity>().eq(PatientEntity::getPhone, phone));
        if (Objects.isNull(patientEntity)) {
            throw new BusinessException("手机号下无绑定的患者");
        }
        UcUserEntity ucUserEntity = ucUserService.selectByMobile(phone);
        if (Objects.isNull(ucUserEntity)) {
            throw new BusinessException("手机号下无绑定的用户");
        }
        // 原始对象复制一份，用于记录日志
        PatientEntity sourceLogPatientEntity = BeanUtil.copyProperties(patientEntity, PatientEntity.class);

        UcWeixinInfoEntity ucWeixinInfoEntity = ucWeixinInfoService.getOne(new LambdaQueryWrapper<UcWeixinInfoEntity>()
                .eq(UcWeixinInfoEntity::getUserId, ucUserEntity.getId()));
        List<UcWeixinOpenidEntity> weixinOpenidEntityList = ucWeixinOpenidService.getBaseMapper().selectList(new LambdaQueryWrapper<UcWeixinOpenidEntity>()
                .eq(UcWeixinOpenidEntity::getUserId, ucUserEntity.getId()));
        // 查询扫码记录表的Id
        List<Long> scanRecordIds = ucScanRecordService.listScanRecordIdByUnionId(ucUserEntity.getUnionId());

        log.info("更新前患者的基本信息,patientEntity:{},ucUserEntity:{},ucWeixinInfoEntity:{},weixinOpenidEntityList:{}", JSON.toJSONString(patientEntity), JSON.toJSONString(ucUserEntity), JSON.toJSONString(ucWeixinInfoEntity), JSON.toJSONString(weixinOpenidEntityList));
        patientEntity.setName(CharSequenceUtil.EMPTY);
        patientEntity.setNickName(CharSequenceUtil.EMPTY);
        patientEntity.setIdCard(CharSequenceUtil.EMPTY);
        patientEntity.setEncryptIdCard(CharSequenceUtil.EMPTY);
        patientEntity.setOpenId(StrUtil.isNotBlank(patientEntity.getOpenId()) ? randomPrefix + patientEntity.getOpenId() : null);
        patientEntity.setUnionId(StrUtil.isNotBlank(patientEntity.getUnionId()) ? randomPrefix + patientEntity.getUnionId() : null);
        patientEntity.setChangedAt(new Date());
        patientService.getBaseMapper().updateById(patientEntity);

        ucUserEntity.setNickname(CharSequenceUtil.EMPTY);
        ucUserEntity.setRealName(CharSequenceUtil.EMPTY);
        ucUserEntity.setIdCard(CharSequenceUtil.EMPTY);
        ucUserEntity.setEncryptIdCard(CharSequenceUtil.EMPTY);
        ucUserEntity.setUnionId(StrUtil.isNotBlank(ucUserEntity.getUnionId()) ? randomPrefix + ucUserEntity.getUnionId() : null);
        ucUserEntity.setDelFlag(DelFlagEnum.YES.getValue());
        ucUserService.getBaseMapper().updateById(ucUserEntity);

        ucWeixinInfoEntity.setUnionId(StrUtil.isNotBlank(ucWeixinInfoEntity.getUnionId()) ? randomPrefix + ucWeixinInfoEntity.getUnionId() : null);
        ucWeixinInfoEntity.setDelFlag(DelFlagEnum.YES.getValue());
        ucWeixinInfoService.getBaseMapper().updateById(ucWeixinInfoEntity);

        if (CollectionUtil.isNotEmpty(weixinOpenidEntityList)) {
            for (UcWeixinOpenidEntity ucWeixinOpenidEntity : weixinOpenidEntityList) {
                ucWeixinOpenidEntity.setDelFlag(DelFlagEnum.YES.getValue());
                ucWeixinOpenidEntity.setOpenId(StrUtil.isNotBlank(ucWeixinOpenidEntity.getOpenId()) ? randomPrefix + ucWeixinOpenidEntity.getOpenId() : null);
                ucWeixinOpenidEntity.setUnionId(StrUtil.isNotBlank(ucWeixinOpenidEntity.getUnionId()) ? randomPrefix + ucWeixinOpenidEntity.getUnionId() : null);
                ucWeixinOpenidService.getBaseMapper().updateById(ucWeixinOpenidEntity);
            }
        }
        if (CollUtil.isNotEmpty(scanRecordIds)) {
            // 这里的UnionId和OpenId已经在上面修改完成
            ucScanRecordService.updateScanRecordEntityByIds(scanRecordIds, patientEntity.getUnionId(), patientEntity.getOpenId());
        }
        log.info("患者基本信息更新成功");
        cancelPatientAccount(patientEntity.getUnionId(), ucUserEntity.getId());
        //注销患者手机号
        String newPhone = phone.substring(0, 3) + RandomUtil.randomInt(1000, 10000) + phone.substring(7);
        log.info("患者更改后的手机号:{}", newPhone);
        SpringUtil.getBean(IUcUserService.class).handleChangeMobile(patientEntity.getUcUserId(), newPhone, Boolean.FALSE, Boolean.TRUE);
        //记录操作日志
        HealthLog build = HealthLog.builder()
                .source("cancel_patient")
                .tag(logTag)
                .businessId(phone)
                .objectId(patientEntity.getUcUserId().toString())
                .createdAt(new Date())
                .createdById(UserUtil.getUserId().toString())
                .uploaderType(UserUtil.getRole())
                .contentMaps(JSON.parseObject(JSON.toJSONString(sourceLogPatientEntity), new TypeReference<Map<String, String>>() {
                }))
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
        log.info("患者注销成功~");
    }

    private void cancelPatientAccount(String unionId, Long ucUserId) {
        try {
            String url = StrongAccountProperties.getUrl(StrongPath.CANCEL_USER_ACCOUNT);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
            String jsonRequest = "{\"overrideIfExists\": true, \"platform\": \"HUIHUI\",  \"thirdAccount\": {\"account\": \"%s\", \"platformId\": 7001}, \"userId\": %s}";
            HttpEntity<String> requestEntity = new HttpEntity<>(String.format(jsonRequest, unionId, ucUserId), headers);
            ResponseEntity<String> responseEntity = new RestTemplate().exchange(url, HttpMethod.POST, requestEntity, String.class);
            log.info("注销患者帐号结果:{}", responseEntity);
        } catch (Exception e) {
            throw new BusinessException("注销患者帐号异常");
        }
    }

    @Override
    public void resetUcUserIdForBusinessData(String tableName) {
        baseMapper.resetUcUserIdForBusinessData(tableName);
    }

    @Override
    public String bindMobileNotice() {
        Long userId = UserUtil.getUserId();
        UcUserEntity ucUser = getBaseMapper().selectById(userId);
        if (null != ucUser && CollUtil.isNotEmpty(ucUser.getUcRoleList()) && ucUser.getUcRoleList().size() > 1) {
            Integer roleId = UserUtil.getRole();
            if (AccountTypeEnum.isPatient(roleId)) {
                return PATIENT_BIND_MOBILE_NOTICE;
            } else if (AccountTypeEnum.isDoctor(roleId)) {
                return DOCTOR_BIND_MOBILE_NOTICE;
            }
        }
        return CharSequenceUtil.EMPTY;
    }

    @Override
    public void checkNewMobile(String mobile) {
        Ensure.that(mobile).isNotNullOrEmpty().orThrowParameterException("手机号不能为空");
        Long userId = UserUtil.getUserId();
        UcUserEntity ucUser = getBaseMapper().selectById(userId);
        if (mobile.equalsIgnoreCase(ucUser.getMobile())) {
            throw new BusinessException(SmsResultEnum.SAME_PHONE_ERROR);
        }

        UcUserEntity ucUserInDb = selectByMobile(mobile);
        if (null != ucUserInDb) {
            throw new BusinessException(SmsResultEnum.PHONE_EXIST_ERROR);
        }
    }

    @Override
    public void initUnsubscribePatientData(Integer size, boolean isBatch) {
        if (Objects.isNull(size)) {
            size = 100;
        }

        List<PatientEntity> unsubscribePatientList = getUnsubscribePatientData();
        log.info("unsubscribePatientList size = {}", unsubscribePatientList.size());
        // 筛选出有效电话号码的患者列表
        unsubscribePatientList = unsubscribePatientList.stream().filter(p -> MobileUtil.isMobileNum(p.getPhone())).collect(Collectors.toList());
        log.info("unsubscribePatientList 有效电话号码数：{}", unsubscribePatientList.size());
        if (CollectionUtils.isEmpty(unsubscribePatientList)) {
            log.info("initUnsubscribePatientData没有待处理的记录");
            return;
        }

        log.info("initUnsubscribePatientData更新记录数：{}", unsubscribePatientList.size());

        // 只能通过手机号注册
        if (isBatch) {
            // 通过电话号码批量处理患者数据
            batchProcessPatientByPhone(size, unsubscribePatientList);
        } else {
            // 通过电话号码初始化患者数据
            processPatientByPhone(unsubscribePatientList);
        }

        // 获取待更新数
        int pendingCount = getPendingCount();
        log.info("initPatientData pendingCount={}", pendingCount);
        if (pendingCount == 0) {
            log.info("initPatientData再次初始化完成！");
        } else {
            log.info("initPatientData初始化未全部完成，待更新记录数：{}", pendingCount);
        }

    }

    @Override
    public boolean existsByUnionIdAndAccountType(String unionId, Integer accountType) {
        if (CharSequenceUtil.isNotBlank(unionId)) {
            return false;
        }
        UcUserEntity ucUser = getBaseMapper().selectByUnionId(unionId);

        if (null == ucUser) {
            return false;
        }
        List<Integer> roleIdList = ucUser.getUcRoleList().stream().map(UcRoleEntity::getId).map(Long::intValue).collect(Collectors.toList());
        return roleIdList.contains(accountType);
    }

    @Override
    public UcUserEntity getUserInfo() {
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        UcUserEntity ucUserEntity = getBaseMapper().selectById(userId);
        ucCenterFactory.getServiceByAccountType(role).fillUcUserInfo(ucUserEntity);
        return ucUserEntity;
    }

    private int getPendingCount() {
        QueryWrapper<PatientEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda()
                .eq(PatientEntity::getUcUserId, GlobalConstant.DEFAULT) // 没有用户中心id
                .eq(PatientEntity::getWxUnionId, GlobalConstant.EMPTY_STRING) // wx_union_id为空
                .eq(PatientEntity::getFlag, 3) // 没有关注公众号
                .isNotNull(PatientEntity::getPhone) // 有手机号码
                .select(PatientEntity::getPhone);
        List<PatientEntity> list = patientService.list(queryWrapper);
        list = list.stream().filter(p -> MobileUtil.isMobileNum(p.getPhone())).collect(Collectors.toList());
        return list.size();
    }

    private List<PatientEntity> getUnsubscribePatientData() {
        QueryWrapper<PatientEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda()
                .eq(PatientEntity::getUcUserId, GlobalConstant.DEFAULT) // 没有用户中心id
                .eq(PatientEntity::getWxUnionId, GlobalConstant.EMPTY_STRING) // wx_union_id为空
                .eq(PatientEntity::getFlag, FlagEnum.UNSUBSCRIBE.getCode()) // 没有关注公众号
                .isNotNull(PatientEntity::getPhone) // 有手机号码
                .select(PatientEntity::getId, PatientEntity::getPhone, PatientEntity::getNickName, PatientEntity::getName,
                        PatientEntity::getAge, PatientEntity::getIdCard, PatientEntity::getGender, PatientEntity::getHeadUrl,
                        PatientEntity::getAgencyId, PatientEntity::getFlag);
        return patientService.list(queryWrapper);
    }

    private List<PatientEntity> gedPatientData() {
        QueryWrapper<PatientEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda()
                .eq(PatientEntity::getUcUserId, GlobalConstant.DEFAULT) // 没有用户中心id
                .eq(PatientEntity::getWxUnionId, GlobalConstant.EMPTY_STRING) // wx_union_id为空
                .eq(PatientEntity::getFlag, 3) // 没有关注公众号
                .isNotNull(PatientEntity::getPhone) // 有手机号码
                .select(PatientEntity::getId, PatientEntity::getPhone, PatientEntity::getNickName, PatientEntity::getName,
                        PatientEntity::getAge, PatientEntity::getIdCard, PatientEntity::getGender, PatientEntity::getHeadUrl,
                        PatientEntity::getWxUnionId, PatientEntity::getAgencyId);
        return patientService.list(queryWrapper);
    }

    /**
     * @description: 通过微信unionId注册用户，得到用户id（网络波动时重试3次）
     * @param: wxUnionId
     * @param: name
     * @author: Mars
     * @date: 2021/8/30 14:11
     */
    public String getUserIdByRegisterWxUnionId(WxUnionIdRegisterDTO dto) {
        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                responseJ = StrongAccountClient.registerUserInfoByWxUnionId(dto);
                if (responseJ == null || !responseJ.containsKey("code")) {
                    log.error("registerUserInfoByWxUnionId注册用户失败，dto={}, responseJ={}", dto, responseJ);
                    return null;
                }

                JSONObject dataJ = responseJ.getJSONObject("data");
                if (dataJ == null || !dataJ.containsKey("userInfo")) {
                    log.error("registerUserInfoByWxUnionId获取用户信息失败，dto={}, responseJ={}", dto, responseJ);
                    if ("2010".equals(responseJ.getString("code"))) { // 只能微信注册
                        return "-2010";
                    }
                    return null;
                }

                JSONObject userInfoJ = dataJ.getJSONObject("userInfo");

                // TODO

                return userInfoJ.getString("userId");
            } catch (Exception e) {
                // 注册出现调用超时时调用查询用户信息接口，确认是否已完成注册
                String userId = this.getUserIdByQueryWxUnionId(dto.getPhone(), dto.getWxUnionId());
                if (userId != null) {
                    return userId;
                }
                count++;
            }
        } while (count <= 2);

        if (count > 2) {
            log.error("registerUserInfoByWxUnionId重试两次后仍然出现网络超时，dto={}", dto);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        return null;
    }

    /**
     * 通过手机号和unionId在用户中台进行注册
     *
     * @param wxUnionId
     * @param mobile
     * @param name
     * @return
     */
    public String getUserIdByRegisterWxUnionIdAndMobile(String wxUnionId, String mobile, String name) {
        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                responseJ = StrongAccountClient.registerUserInfoByWxUnionIdAndMobile(wxUnionId, mobile, name);
                if (responseJ == null || !responseJ.containsKey("code")) {
                    log.error("getUserIdByRegisterWxUnionIdAndMobile注册用户失败，wxUnionId={}, responseJ={}", wxUnionId, responseJ);
                    return null;
                }

                JSONObject dataJ = responseJ.getJSONObject("data");
                if (dataJ == null || !dataJ.containsKey("userInfo")) {
                    log.error("getUserIdByRegisterWxUnionIdAndMobile获取用户信息失败，wxUnionId={}, responseJ={}", wxUnionId, responseJ);
                    return null;
                }

                JSONObject userInfoJ = dataJ.getJSONObject("userInfo");
                return userInfoJ.getString("userId");
            } catch (Exception e) {
                // 注册出现调用超时时调用查询用户信息接口，确认是否已完成注册
                String userId = this.getUserIdByQueryWxUnionId(mobile, wxUnionId);
                if (userId != null) {
                    return userId;
                }
                count++;
            }
        } while (count <= 2);

        if (count > 2) {
            log.error("getUserIdByRegisterWxUnionIdAndMobile重试两次后仍然出现网络超时，mobile= {}, wxUnionId={}", mobile, wxUnionId);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        return null;
    }

    /**
     * 通过手机号和aliPayId在用户中台进行注册
     *
     * @param wxUnionId
     * @param mobile
     * @param name
     * @return
     */
    public String getUserIdByRegisterAliPayIdAndMobile(String aliPayId, String mobile, String name) {
        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                responseJ = StrongAccountClient.registerUserInfoByAliPayIdAndMobile(aliPayId, mobile, name);
                if (responseJ == null || !responseJ.containsKey("code")) {
                    log.error("getUserIdByRegisterAliPayIdAndMobile注册用户失败，mobile={}, aliPayId={}, responseJ={}", mobile, aliPayId, responseJ);
                    return null;
                }

                JSONObject dataJ = responseJ.getJSONObject("data");
                if (dataJ == null || !dataJ.containsKey("userInfo")) {
                    log.error("getUserIdByRegisterAliPayIdAndMobile获取用户信息失败，mobile={},aliPayId={}, responseJ={}", mobile, aliPayId, responseJ);
                    return null;
                }

                JSONObject userInfoJ = dataJ.getJSONObject("userInfo");
                return userInfoJ.getString("userId");
            } catch (Exception e) {
                // 注册出现调用超时时调用查询用户信息接口，确认是否已完成注册
                String userId = this.getUserIdByQueryAliPayId(mobile, aliPayId);
                if (userId != null) {
                    return userId;
                }
                count++;
            }
        } while (count <= 2);

        if (count > 2) {
            log.error("getUserIdByRegisterAliPayIdAndMobile重试两次后仍然出现网络超时，mobile= {}, aliPayId={}", mobile, aliPayId);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        return null;
    }


    /**
     * @description: 通过微信unionId注册用户，得到用户id（网络波动时重试3次）
     * @param: wxUnionId
     * @param: name
     * @author: Mars
     * @date: 2021/8/30 14:11
     */
    @Override
    public String getUserIdByRegisterErpId(String erpId, String name) {
        JSONObject responseJ = null;
        int count = 0;
        do {
            try {
                responseJ = StrongAccountClient.registerUserInfoByErpId(erpId, name);
                if (responseJ == null || !responseJ.containsKey("code")) {
                    log.error("registerUserInfoByErpId注册用户失败，erpId={}, responseJ={}", erpId, responseJ);
                    return null;
                }

                JSONObject dataJ = responseJ.getJSONObject("data");
                if (dataJ == null || !dataJ.containsKey("userInfo")) {
                    log.error("registerUserInfoByErpId获取用户信息失败，erpId={}, responseJ={}", erpId, responseJ);
                    return null;
                }

                JSONObject userInfoJ = dataJ.getJSONObject("userInfo");

                // TODO

                return userInfoJ.getString("userId");
            } catch (Exception e) {
                // 注册出现调用超时时调用查询用户信息接口，确认是否已完成注册
                String userId = this.getUserIdByQueryErpId(erpId);
                if (userId != null) {
                    return userId;
                }
                count++;
            }
        } while (count <= 2);

        if (count > 2) {
            log.error("getUserIdByRegisterErpId重试两次后仍然出现网络超时，erpId={}", erpId);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        return null;
    }


    @Override
    public boolean existsMutliAccountByMobileAndUnionId(String mobile, String unionId) {
        Long idByMobile = getBaseMapper().selectIdByMobile(mobile);
        Long idByUnionId = getBaseMapper().selectIdByUnionId(unionId);
        if (null != idByMobile && null != idByUnionId) {
            return !idByMobile.equals(idByUnionId);
        } else {
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveUserAndWeChatInfo(UcUserEntity ucUser, Register register, boolean isRegister) {
        ucUser.setMobile(register.getMobile());
        ucUser.setUnionId(register.getUnionId());
        WeChatUserInfo weChatUserInfo = register.getWeChatUserInfo();
        if (null != weChatUserInfo) {
            ucUser.setNickname(weChatUserInfo.getNickName());
            ucUser.setGender(weChatUserInfo.getGender());
            ucUser.setHeadUrl(weChatUserInfo.getHeadUrl());
        }

        // 注册需要
        if (isRegister) {
            saveOrUpdate(ucUser);
            ucWeixinOpenidService.save(initUcWeixinOpenidByUcUserAndRegister(ucUser, register));
            ucWeixinInfoService.save(initUcWeixinInfoEntityByUcUserAndRegister(ucUser, register));
        } else {
            saveOrUpdate(ucUser);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void resetWxData() {
        weixinInfoService.realDelAll();
        weixinOpenidService.realDelAll();
    }

    // 初始化微信数据
    @Override
    public void initWxData() {
        this.resetWxData();
        initWxDataByAll();
    }

    private void initWxDataByAll() {
        QueryWrapper<PatientEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda()
                .ne(PatientEntity::getWxUnionId, GlobalConstant.EMPTY_STRING)
                .gt(PatientEntity::getUcUserId, GlobalConstant.DEFAULT)
                .select(PatientEntity::getUcUserId, PatientEntity::getOpenId, PatientEntity::getWxUnionId, PatientEntity::getAgencyId,
                        PatientEntity::getNickName, PatientEntity::getGender, PatientEntity::getHeadUrl);

        List<PatientEntity> patientEntities = patientService.list(queryWrapper);

        if (CollectionUtils.isEmpty(patientEntities)) {
            return;
        }

        // 根据uc_user_id分组
        Map<String, PatientEntity> ucUserIdAndAgencyIdPatientMap = patientEntities.stream()
                .collect(Collectors.groupingBy(p -> p.getUcUserId() + "-" + p.getAgencyId(), Collectors.collectingAndThen(Collectors.toList(), this::getSinglePatient)));

        // 插入uc_weixin_openid
        List<UcWeixinOpenidEntity> savedUcWeixinOpenidEntities = ucUserIdAndAgencyIdPatientMap.values().stream().map(this::buildWexinOpenid).collect(Collectors.toList());
        weixinOpenidService.saveBatch(savedUcWeixinOpenidEntities);

        // 插入uc_weixin_info
        Map<Long, PatientEntity> ucUserIdAndUnionIdPatientMap = patientEntities.stream()
                .collect(Collectors.groupingBy(p -> p.getUcUserId(), Collectors.collectingAndThen(Collectors.toList(), this::getSinglePatient)));
        List<UcWeixinInfoEntity> savedUcWeixinInfoEntities = ucUserIdAndUnionIdPatientMap.values().stream().map(this::buildWexinInfo).collect(Collectors.toList());
        weixinInfoService.saveBatch(savedUcWeixinInfoEntities);
    }

    private PatientEntity getSinglePatient(List<PatientEntity> patientList) {
        if (patientList.size() == 1) {
            return patientList.get(0);
        } else {
            Long ucUserId = patientList.get(0).getUcUserId();

            UcUserEntity ucUserEntity = getUnionIdByUcUserId(ucUserId);
            if (Objects.isNull(ucUserEntity)) {
                return getLatestPatient(patientList);
            }

            String unionId = ucUserEntity.getUnionId();
            List<PatientEntity> unionIdPatientList = patientList.stream().filter(p -> p.getWxUnionId().equals(unionId)).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(unionIdPatientList)) {
                return getLatestPatient(patientList);
            }

            return unionIdPatientList.stream().filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst().orElse(unionIdPatientList.get(0));
        }
    }

    private UcUserEntity getUnionIdByUcUserId(Long ucUserId) {
        QueryWrapper<UcUserEntity> wrapper = Wrappers.query();
        wrapper.lambda()
                .eq(UcUserEntity::getId, ucUserId)
                .select(UcUserEntity::getUnionId);
        return this.getOne(wrapper);
    }

    @Override
    public Result<Void> cancelAccount(String smsCode) {
        if (CharSequenceUtil.isEmpty(smsCode)) {
            return Result.failed(SmsResultEnum.SMS_CODE_EMPTY_ERROR);
        }

        Long userId = UserUtil.getUserId();
        UcUserEntity user = getById(userId);

        VerifyContainer cancel = new VerifyContainer();
        IBaseResult result = cancel.addStrategy(new PhoneVerify(user.getMobile()))
                .addStrategy(new SmsCodeVerify(user.getMobile(), smsCode, SmsCacheConstants.PHONE_CANCEL_KEY)).exec();

        if (ResultStatus.isSuccess(result)) {
            user.setDelFlag(DelFlagEnum.YES.getValue());
            saveOrUpdate(user);
            return Result.success();
        } else {
            return Result.failed(result);
        }
    }

    @Override
    public Result<String> selectMobileById(Long id) {
        if (null == id) {
            return Result.failed(ResultStatus.PARAM_ERROR);
        }

        String mobile = getBaseMapper().selectMobileById(id);
        Result<String> result = new Result<>();
        return result.data(mobile).type(ResultStatus.SUCCESS);
    }

    @Override
    public Result<Void> checkMobile(String smsCode) {
        if (CharSequenceUtil.isEmpty(smsCode)) {
            return Result.failed(SmsResultEnum.SMS_CODE_EMPTY_ERROR);
        }
        Long userId = UserUtil.getUserId();
        String mobile = selectMobileById(userId).getData();

        VerifyContainer check = new VerifyContainer();
        IBaseResult result = check.addStrategy(new SmsCodeVerify(mobile, smsCode, SmsCacheConstants.PHONE_BIND_KEY)).exec();
        return ResultStatus.isSuccess(result) ? Result.success(result) : Result.failed(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> bindMobile(String mobile, String smsCode) {
        if (CharSequenceUtil.isEmpty(mobile) || CharSequenceUtil.isEmpty(smsCode)) {
            return Result.failed(ResultStatus.PARAM_ERROR);
        }
        // 手机已被绑定
        UcUserEntity ucUser = selectByMobile(mobile);
        if (null != ucUser) {
            return Result.failed(SmsResultEnum.PHONE_EXIST_ERROR);
        }

        VerifyContainer bind = new VerifyContainer();
        IBaseResult result = bind.addStrategy(new PhoneVerify(mobile))
                .addStrategy(new SmsCodeVerify(mobile, smsCode, SmsCacheConstants.PHONE_BIND_KEY)).exec();

        if (ResultStatus.isSuccess(result)) {
            Long userId = UserUtil.getUserId();
            handleChangeMobile(userId, mobile, true, false);
            return Result.success(result);
        } else {
            return Result.failed(result);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> registerUserAndEM(UcUserEntity ucUser, AccountTypeEnum accountTypeEnum) {
        saveOrUpdate(ucUser);
        return registerEM(ucUser, accountTypeEnum);
    }

    @Override
    public Result<Void> registerEM(UcUserEntity ucUser, AccountTypeEnum accountType) {
        EmUserDTO emUserDTO = new EmUserDTO();
        emUserDTO.setUserId(ucUser.getId());
        emUserDTO.setAccountType(accountType);
        CommonResponse<Void> emResult = imServiceApi.registerEmUser(emUserDTO);
        // 环信接口注册接口调用成功
        if (ResultStatus.SUCCESS.getCode().equalsIgnoreCase(String.valueOf(emResult.getCode()))) {
            return Result.success();
        } else {
            log.error("注册环信用户失败，userId:{}, mobile:{}, erpId:{}, 环信返回结果：{}", ucUser.getId(), ucUser.getMobile(), ucUser.getErpId(), emResult.getMsg());
            throw new BusinessException("注册环信用户失败");
        }
    }

    @Override
    public boolean modifyPassword(String password) {
        Long userId = UserUtil.getUserId();
        return getBaseMapper().updatePasswordById(userId, password) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindWx(String code, WxMaUserInfoDto dto) {
        WxMaJscode2SessionResult wxMaJscode2SessionResult = wxApiService.getWxUnionId(code);
        String unionid = wxMaJscode2SessionResult.getUnionid();  // 微信unionid
        String openid = wxMaJscode2SessionResult.getOpenid(); // 微信openid
        if (StringUtils.isEmpty(unionid) || StringUtils.isEmpty(openid)) {
            throw new BusinessException(ServerErrorCodeEnum.DATA_ERROR);
        }
        Long userId = UserUtil.getUserId(); // 用户中心的用户id

        checkHasBindOther(unionid, userId, ServerErrorCodeEnum.FAIL_BIND_WEIXIN_INFO);

        // 校验
        UcUserEntity ucUserEntity = this.getById(userId);
        if (Objects.isNull(ucUserEntity)) {
            throw new BusinessException(ResultStatus.NOT_FOUND);
        }

        if (!unionid.equals(ucUserEntity.getUnionId())) { // 无需更新
            if (Objects.nonNull(ucUserEntity.getUnionId())) {
                log.error("bindWx当前用户已绑定过其他微信，不能绑定该微信，userId={}, unionid={}, ucUnionId={}", userId, unionid, ucUserEntity.getUnionId());
                throw new BusinessException(ServerErrorCodeEnum.FAIL_BIND_WEIXIN_INFO);
            }
            ucUserEntity.setUnionId(unionid); // 更新用户中心表中的unionId
            ucUserEntity.setNickname(dto.getNickName());
            ucUserEntity.setGender(dto.getGender());
            ucUserEntity.setHeadUrl(dto.getAvatarUrl());
            ucUserEntity.setChangedBy(GlobalConstant.BIND_WX.intValue());

            this.updateById(ucUserEntity);
        }

        // 绑定微信后，根据ucUserId更新patient表中的信息（包括桐庐和海南）
        List<PatientEntity> patientEntities = patientService.selectByUcUserId(userId);
        if (ObjectUtils.isEmpty(patientEntities)) {
            log.error("bindWx通过用户中心的患者用户id获取不到患者信息，ucUserId={}", userId);
            throw new BusinessException(ServerErrorCodeEnum.DATA_ERROR);
        }
        patientEntities.forEach(p -> updatePatientInfo(p, unionid, openid, dto));
        patientService.updateBatchById(patientEntities);
        //调用im更新用户信息
        EmUserDTO emUserDTO = new EmUserDTO();
        emUserDTO.setUserId(userId);
        emUserDTO.setUsername( StringUtils.isNotEmpty(ucUserEntity.getRealName()) ? ucUserEntity.getRealName() : dto.getNickName());
        emUserDTO.setHeadUrl(dto.getAvatarUrl());
        log.info("调用im更新用户信息： userId：{}， name：{}, healUrl:{}", emUserDTO.getUserId(), emUserDTO.getUsername(), emUserDTO.getHeadUrl());
        CommonResponse commonResponse = imServiceApi.updateEmUser(emUserDTO);
        log.info("调用im更新用户信息 resultCode:{}, msg:{}", commonResponse.getCode(), commonResponse.getMsg());

        // 先通过user_id、open_id、union_id、account_type=1（患者）、platform_type=2（微信小程序）查询记录数
        // 如果记录数大于0，则不进行更新；否则新增一条记录
        saveWeixinOpenid(unionid, openid, userId);

        // 更新或修改微信信息
        saveOrUpdateWeixinInfo(dto, unionid, userId);


    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindUnionId(String openId, String unionId, Long ucUserId) {
        checkHasBindOther(unionId, ucUserId, ServerErrorCodeEnum.PHONE_ALREADY_BIND_ERROR);

        // 校验
        UcUserEntity ucUserEntity = this.getById(ucUserId);
        if (Objects.isNull(ucUserEntity)) {
            throw new BusinessException(ResultStatus.NOT_FOUND);
        }

        if (!unionId.equals(ucUserEntity.getUnionId())) { // 无需更新
            if (CharSequenceUtil.isNotEmpty(ucUserEntity.getUnionId())) {
                log.error("bindWx当前用户已绑定过其他微信，不能绑定该微信，userId={}, unionid={}, ucUnionId={}", ucUserId, unionId, ucUserEntity.getUnionId());
                throw new BusinessException(ServerErrorCodeEnum.PHONE_ALREADY_BIND_ERROR);
            }
            ucUserEntity.setUnionId(unionId); // 更新用户中心表中的unionId
            this.updateById(ucUserEntity);
        }

        weixinOpenidService.saveOrUpdate(UcWeixinOpenidDTO.builder()
                .accountType(AccountTypeEnum.PATIENT.getValue())
                .platformType(PlatformTypeEnum.WECHAT_APPLET.getValue())
                .openId(openId)
                .unionId(unionId)
                .userId(ucUserId)
                .build());
    }

    @Override
    @Transactional
    public Result<Void> bindAliPayUserId(String aliPayId, Long ucUserId) {
        // 校验
        UcUserEntity ucUserEntity = this.getById(ucUserId);
        if (Objects.isNull(ucUserEntity)) {
            log.error("bindAliPayUserId 未查询到该用户信息, aliPayId={}, ucUserId={}", aliPayId, ucUserId);
            return Result.failed(ResultStatus.NOT_FOUND.getMessage());
        }

        if (StringUtils.isEmpty(aliPayId) || ucUserId == null) {
            log.error("bindAliPayUserId 参数异常, aliPayId={}, ucUserId={}", aliPayId, ucUserId);
            return Result.failed(ResultStatus.PARAM_ERROR.getMessage());
        }
        Integer count = ucPatientAccountTypeInfoService.countByAliPayIdAndUcUserId(aliPayId, ucUserId);
        if (count > 0) {
            log.info("already binded. bindAliPayUserId param aliPayId={}, ucUserId={}", aliPayId, ucUserId);
            return Result.success();
        }
        log.info("bindAliPayUserId begin, param aliPayId={}, ucUserId={}", aliPayId, ucUserId);

        // 保存数据库  saveOrUpdate保证了三个字段的联合唯一性, 即使执行多次也不会造成数据异常
        ucPatientAccountTypeInfoService.saveUcPatientAccountTypeInfo(aliPayId, ucUserId, PatientConstant.PATIENT_ACCOUNT_TYPE_ALIPAY);
        return Result.success();

        /*// 此处之后开始插入数据的代码，防止重复插入数据
        String key = RedisKeyGenerator.genBindAliPayId(ucUserId, aliPayId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, 0, 10L, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("bindAliPayUserId 已有任务正在处理中, 请等待处理完成后再处理, redisKey={}", key);
            return Result.failed("当前正在处理中");
        }*/

        /*// 同一个支付宝id只能绑定一个患者账号 因此list > 1时 或者
        List<UcPatientAccountTypeInfoEntity> list = ucPatientAccountTypeInfoService.listByAliPayId(aliPayId);
        if (CollectionUtil.isNotEmpty(list) && (list.size() > 1 || !ucUserId.equals(list.get(0).getId()))) {
            log.error("bindAliPayUserId 数据异常 同一个支付宝id只能绑定一个患者账号, aliPayId={}, ucUserId={}, list.size={}, list={}",
                    aliPayId, ucUserId, list.size(), list);
            return Result.failed("同一个支付宝id只能绑定一个患者账号");
        }*/
    }

    private void checkHasBindOther(String unionid, Long userId, ServerErrorCodeEnum errorCodeEnum) {
        QueryWrapper<UcUserEntity> wrapper = Wrappers.query();
        wrapper.lambda()
                .eq(UcUserEntity::getUnionId, unionid)
                .ne(UcUserEntity::getId, userId);
        if (this.count(wrapper) > 0) {
            throw new BusinessException(errorCodeEnum);
        }
    }

    @Override
    public Long getUcUserIdByUnionId(String unionId, Integer accountType) {
        Ensure.that(unionId).isNotNullOrEmpty().orThrowParameterException("unionId参数不能为空！");
        UcUserEntity ucUser = selectByUnionId(unionId);

        if (existsUser(ucUser, accountType)) {
            return ucUser.getId();
        }
        return null;
    }

    private boolean existsUser(UcUserEntity ucUser, Integer accountType) {
        if (null != ucUser) {
            return ucUser.getUcRoleList().stream().map(UcRoleEntity::getRoleName).collect(Collectors.toList()).contains(AccountTypeEnum.getByValue(accountType).getDescription());
        } else {
            return false;
        }
    }

    private void updatePatientInfo(PatientEntity patientEntity, String unionid, String openid, WxMaUserInfoDto dto) {
//        patientEntity.setOpenId(openid);
//        patientEntity.setUnionId(unionid);
        if (Objects.isNull(patientEntity.getGender())) {
            patientEntity.setGender(getPatientGender(dto.getGender()));
        }
        patientEntity.setHeadUrl(dto.getAvatarUrl());
        patientEntity.setNickName(dto.getNickName());
        patientEntity.setChangedAt(new Date());
//        patientEntity.setWxUnionId(unionid);
    }

    private Integer getPatientGender(Integer wxGender) {
        switch (wxGender) {
            case 0:
                return 2;
            case 2:
                return 0;
        }
        return wxGender;
    }


    private void saveWeixinOpenid(String unionid, String openid, Long userId) {
        if (!weixinOpenidService.checkWeixinOpenidExist(userId, unionid, openid,
                AccountTypeEnum.PATIENT.getValue(), PlatformTypeEnum.WECHAT_APPLET.getValue())) {
            UcWeixinOpenidEntity weixinOpenidEntity = UcWeixinOpenidEntity.builder()
                    .userId(userId)
                    .openId(openid)
                    .unionId(unionid)
                    .accountType(AccountTypeEnum.PATIENT.getValue())
                    .platformType(PlatformTypeEnum.WECHAT_APPLET.getValue())
                    .createdBy(GlobalConstant.BIND_WX)
                    .changedBy(GlobalConstant.BIND_WX)
                    .build();
            weixinOpenidService.save(weixinOpenidEntity);
        }
    }

    private void saveOrUpdateWeixinInfo(WxMaUserInfoDto dto, String unionid, Long userId) {
        // 删除同一个用户不同的unionId的微信记录
        UcWeixinInfoEntity weixinInfoEntity = processWeixinInfo(unionid, userId);

        if (Objects.isNull(weixinInfoEntity)) {
            weixinInfoEntity = new UcWeixinInfoEntity();
            weixinInfoEntity.setUserId(userId);
            weixinInfoEntity.setUnionId(unionid);
            weixinInfoEntity.setCreatedBy(GlobalConstant.BIND_WX);
        }

        weixinInfoEntity.setNickName(dto.getNickName());
        weixinInfoEntity.setWxLanguage(dto.getLanguage());
        weixinInfoEntity.setSex(dto.getGender());
        weixinInfoEntity.setProvince(dto.getProvince());
        weixinInfoEntity.setCity(dto.getCity());
        weixinInfoEntity.setCountry(dto.getCountry());
        weixinInfoEntity.setHeadImg(dto.getAvatarUrl());
        if (StringUtils.isEmpty(weixinInfoEntity.getSubscribeTime())) {
            weixinInfoEntity.setSubscribeTime(DateUtils.getCurrentTimeMillis() + "");
        }
        weixinInfoEntity.setSubscribe(SubscribeEnum.YES.getCode());
        weixinInfoEntity.setChangedBy(GlobalConstant.BIND_WX);

        weixinInfoService.saveOrUpdate(weixinInfoEntity);

        // 保存数据库  saveOrUpdate保证了三个字段的联合唯一性, 即使执行多次也不会造成数据异常
        ucPatientAccountTypeInfoService.saveUcPatientAccountTypeInfo(unionid, userId, PatientConstant.PATIENT_ACCOUNT_TYPE_WECHAT);
    }

    private UcWeixinInfoEntity processWeixinInfo(String unionid, Long userId) {
        UcWeixinInfoEntity weixinInfoEntity = null;
        QueryWrapper<UcWeixinInfoEntity> query = Wrappers.query();
        query.lambda().eq(UcWeixinInfoEntity::getUserId, userId);

        List<UcWeixinInfoEntity> list = weixinInfoService.list(query);
        if (!CollectionUtils.isEmpty(list)) {
            Map<Boolean, List<UcWeixinInfoEntity>> weixinInfoMap = list.stream().collect(Collectors.partitioningBy(w -> unionid.equals(w.getUnionId())));
            List<UcWeixinInfoEntity> invalidWeixinInfoEntities = weixinInfoMap.get(Boolean.FALSE);
            if (!CollectionUtils.isEmpty(invalidWeixinInfoEntities)) {
                weixinInfoService.removeByIds(invalidWeixinInfoEntities);
            }

            List<UcWeixinInfoEntity> validWeixinInfoEntities = weixinInfoMap.get(Boolean.TRUE);
            if (!CollectionUtils.isEmpty(validWeixinInfoEntities)) {
                if (validWeixinInfoEntities.size() != 1) {
                    throw new BusinessException(ServerErrorCodeEnum.DATA_ERROR);
                }
                weixinInfoEntity = validWeixinInfoEntities.get(0);
            }
        }
        return weixinInfoEntity;
    }

    private void updateWeixinInfoData(PatientEntity p) {
        if (checkWeixinInfoExist(p)) { // 已存在该微信信息数据，不做任何处理
            return;
        }

        UcWeixinInfoEntity ucWeixinInfoEntity = this.buildWexinInfo(p);
        ucWeixinInfoService.save(ucWeixinInfoEntity);
    }

    private void updateWeixinOpenidData(PatientEntity patientEntity) {
//        if (checkWeixinOpenidExist(patientEntity)) { // 已存在该微信openid数据，不做任何处理
//            return;
//        }
        UcWeixinOpenidEntity ucWeixinOpenidEntity = this.buildWexinOpenid(patientEntity);
        ucWeixinOpenidService.save(ucWeixinOpenidEntity);
    }

    private boolean checkWeixinInfoExist(PatientEntity p) {
        QueryWrapper<UcWeixinInfoEntity> wrapper = Wrappers.query();
        wrapper.lambda().eq(UcWeixinInfoEntity::getUserId, p.getUcUserId())
                .eq(UcWeixinInfoEntity::getUnionId, p.getWxUnionId());
        int count = ucWeixinInfoService.count(wrapper);
        return count > 0;
    }

    private boolean checkWeixinOpenidExist(PatientEntity p) {
        QueryWrapper<UcWeixinOpenidEntity> wrapper = Wrappers.query();
        wrapper.lambda().eq(UcWeixinOpenidEntity::getUserId, p.getUcUserId())
                .eq(UcWeixinOpenidEntity::getAccountType, AccountTypeEnum.PATIENT.getValue())
                .eq(UcWeixinOpenidEntity::getOpenId, p.getOpenId());
        int count = ucWeixinOpenidService.count(wrapper);
        return count > 0;
    }

    private UcWeixinInfoEntity buildWexinInfo(PatientEntity patientEntity) {
        return UcWeixinInfoEntity.builder()
                .userId(patientEntity.getUcUserId())
                .unionId(patientEntity.getWxUnionId())
                .nickName(patientEntity.getNickName())
                .sex(getWxInfoSexFromPatient(patientEntity))
                .headImg(patientEntity.getHeadUrl())
                .createdBy(GlobalConstant.INIT)
                .subscribe(SubscribeEnum.YES.getCode())
                .subscribeTime(DateUtils.getCurrentTimeMillis() + "")
                .build();
    }

    private UcWeixinOpenidEntity buildWexinOpenid(PatientEntity patientEntity) {
        return UcWeixinOpenidEntity.builder()
                .userId(patientEntity.getUcUserId())
                .openId(patientEntity.getOpenId())
                .unionId(patientEntity.getWxUnionId())
                .accountType(AccountTypeEnum.PATIENT.getValue())
                .platformType(getPlatformTypeOfWx(patientEntity))
                .createdBy(GlobalConstant.INIT)
                .build();
    }

    private Integer getPlatformTypeOfWx(PatientEntity patientEntity) {
        Integer agencyId = patientEntity.getAgencyId();
        if (AgencyEnum.HAINAN.getCode().equals(agencyId)) {
            return 3;
        } else if (AgencyEnum.TONGLU.getCode().equals(agencyId)) {
            return 4;
        } else {
            return agencyId;
        }

    }


    private UcWeixinInfoEntity initUcWeixinInfoEntityByUcUserAndRegister(UcUserEntity ucUser, Register register) {
        UcWeixinInfoEntity ucWeixinInfoEntity = UcWeixinInfoEntity.initDefault(ucUser.getId(), register.getUnionId());

        WeChatUserInfo weChatUserInfo = register.getWeChatUserInfo();
        if (null != weChatUserInfo) {
            ucWeixinInfoEntity.setNickName(weChatUserInfo.getNickName());
            ucWeixinInfoEntity.setSex(weChatUserInfo.getGender());
            ucWeixinInfoEntity.setProvince(weChatUserInfo.getProvince());
            ucWeixinInfoEntity.setCity(weChatUserInfo.getCity());
            ucWeixinInfoEntity.setCountry(weChatUserInfo.getCountry());
            ucWeixinInfoEntity.setHeadImg(weChatUserInfo.getHeadUrl());
        }
        return ucWeixinInfoEntity;
    }

    private UcWeixinOpenidEntity initUcWeixinOpenidByUcUserAndRegister(UcUserEntity ucUser, Register register) {
        UcWeixinOpenidEntity ucWeixinOpenidEntity = new UcWeixinOpenidEntity();
        ucWeixinOpenidEntity.setAccountType(register.getAccountType());
        ucWeixinOpenidEntity.setOpenId(register.getOpenId());
        ucWeixinOpenidEntity.setCreatedAt(LocalDateTime.now());
        ucWeixinOpenidEntity.setCreatedBy(GlobalConstant.ADMIN);
        ucWeixinOpenidEntity.setUserId(ucUser.getId());
        ucWeixinOpenidEntity.setDelFlag(DelFlagEnum.NO.getValue());
        ucWeixinOpenidEntity.setUnionId(register.getUnionId());
        ucWeixinOpenidEntity.setPlatformType(register.getPlatformType());
        if (PlatformTypeEnum.isWeChatApplet(register.getPlatformType())) {
            ucWeixinOpenidEntity.setAppId(weChatConfig.miniappProperties().getAppId());
        }
        return ucWeixinOpenidEntity;
    }

    @Override
    public Result<List<SimpleUcUserVO>> getUcUserInfoByIds(List<Long> ids) {
        Wrapper<UcUserEntity> queryWrapper = Wrappers.<UcUserEntity>lambdaQuery()
                .in(UcUserEntity::getId, ids);
        List<UcUserEntity> list = this.list(queryWrapper);

        List<SimpleUcUserVO> collect = list.stream().map(ucUserEntity -> BeanUtil.toBean(ucUserEntity, SimpleUcUserVO.class)).collect(Collectors.toList());
        return Result.success(collect);
    }

    @Override
    public Result<UserUnionIdVO> jsCode2UserInfo(String jsCode) {
        log.info("jsCode2UserInfo, jsCode={}", jsCode);
        if (StringUtils.isEmpty(jsCode)) {
            return Result.failed("jsCode不能为空");
        }

        WxMaJscode2SessionResult wxMaJscode2SessionResult = wxApiService.getWxUnionId(jsCode);
        log.info("jsCode2UserInfo getWxUnionId, result={}", wxMaJscode2SessionResult);
        String unionId = Optional.ofNullable(wxMaJscode2SessionResult).map(WxMaJscode2SessionResult::getUnionid).orElse(null);
        if (StringUtils.isEmpty(jsCode)) {
            return Result.failed("根据jsCode获取unionId失败");
        }

        UcUserEntity ucUserEntity = selectByUnionId(unionId);
        if (ucUserEntity == null) {
            return Result.failed("根据unionId获取user失败");
        }

        UserUnionIdVO userUnionIdVO = new UserUnionIdVO();
        BeanUtil.copyProperties(ucUserEntity, userUnionIdVO);

        return Result.success(userUnionIdVO);
    }

    @Override
    public UcUserVO selectByUcUserIdAndName(UcUserDTO ucUserDTO) {
        Ensure.that(ucUserDTO).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        final String doctorName = ucUserDTO.getDoctorName();
        final String patientName = ucUserDTO.getPatientName();
        Long doctorId = ucUserDTO.getDoctorId();
        Long patientId = ucUserDTO.getPatientId();
        UcUserVO ucUserVO = new UcUserVO();

        if(Objects.nonNull(doctorId) || Objects.nonNull(patientId) || CharSequenceUtil.isNotEmpty(patientName) || CharSequenceUtil.isNotEmpty(doctorName)){
            if (Objects.nonNull(doctorId) || CharSequenceUtil.isNotEmpty(doctorName)) {
                ucUserVO.setUcDoctorIdList(doctorService.getUcDoctorIdListByDoctorIdAndName(doctorId, doctorName));
            }
            if (Objects.nonNull(patientId) || CharSequenceUtil.isNotEmpty(patientName)) {
                ucUserVO.setUcPatientIdList(patientService.getUcPatientIdListByPatientIdAndName(patientId, patientName));
            }
        }else {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        return ucUserVO;
    }

    @Override
    public List<DoctorInfoVO> getDoctorInfos(DoctorInfosDTO doctorInfosDTO) {
        log.info("/user-info/doctors/get getDoctorInfos param={}", doctorInfosDTO);
        List<DoctorInfoVO> vos = new ArrayList<>();
        // 参数校验
        if (CollectionUtil.isEmpty(doctorInfosDTO.getDoctorIds()) && CollectionUtil.isEmpty(doctorInfosDTO.getUcDoctorIds())) {
            log.error("/user-info/doctors/get getDoctorInfos 入参为空, doctorInfosDTO={}", doctorInfosDTO);
            return vos;
        }
        // 查询医生表
        List<DoctorEntity> doctorEntityList = doctorService.list(Wrappers.<DoctorEntity>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(doctorInfosDTO.getDoctorIds()), DoctorEntity::getId, doctorInfosDTO.getDoctorIds())
                .in(CollectionUtil.isNotEmpty(doctorInfosDTO.getUcDoctorIds()), DoctorEntity::getUcUserId, doctorInfosDTO.getUcDoctorIds()));
        if (CollectionUtil.isEmpty(doctorEntityList)) {
            log.info("/user-info/doctors/get getDoctorInfos 未查询医生结果为空, doctorInfosDTO={}", doctorInfosDTO);
            return vos;
        }

        // 查询医院表
        Map<Integer, DrHospitalEntity> hospitalEntityMap = new HashMap<>();
        Set<Integer> hospitalIds = doctorEntityList.stream().filter(i -> i.getHospitalId() != null)
                .map(DoctorEntity::getHospitalId).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(hospitalIds)) {
            List<DrHospitalEntity> drHospitalEntities = drHospitalService.listByIds(hospitalIds);
            hospitalEntityMap = drHospitalEntities.stream().collect(Collectors.toMap(DrHospitalEntity::getId, i -> i));
        }

        // 查询科室表
        Map<Integer, DrDepartmentEntity> drDepartmentEntityMap = new HashMap<>();
        Set<Integer> departmentIds = doctorEntityList.stream().filter(i -> i.getDepartmentId() != null)
                .map(DoctorEntity::getDepartmentId).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(departmentIds)) {
            List<DrDepartmentEntity> drDepartmentEntities = drDepartmentService.listByIds(departmentIds);
            drDepartmentEntityMap = drDepartmentEntities.stream().collect(Collectors.toMap(DrDepartmentEntity::getId, i -> i));
        }

        // 查询医生归属地
        Map<Long, DrRecordRelationEntity> drRecordRelationEntityMap = new HashMap<>();
        Set<Long> doctorIds = doctorEntityList.stream().map(DoctorEntity::getId).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(doctorIds)) {
            List<DrRecordRelationEntity> relations = drRecordRelationService.list(Wrappers.<DrRecordRelationEntity>lambdaQuery()
                    .in(DrRecordRelationEntity::getDoctorId, doctorIds));
            drRecordRelationEntityMap = relations.stream().collect(Collectors.toMap(DrRecordRelationEntity::getDoctorId, i -> i));
        }

        for (DoctorEntity doctor : doctorEntityList) {
            vos.add(getDoctorInfoVO(hospitalEntityMap, drDepartmentEntityMap, drRecordRelationEntityMap, doctor));
        }

        return vos;
    }

    private DoctorInfoVO getDoctorInfoVO(Map<Integer, DrHospitalEntity> hospitalEntityMap, Map<Integer,
            DrDepartmentEntity> drDepartmentEntityMap, Map<Long, DrRecordRelationEntity> relationsMap, DoctorEntity doctor) {
        DoctorInfoVO vo = new DoctorInfoVO();
        vo.setDoctorId(doctor.getId());
        vo.setUcDoctorId(doctor.getUcUserId());
        vo.setDoctorName(doctor.getName() == null ? "" : doctor.getName());
        vo.setAuthStatus(doctor.getStatus());
        vo.setHeadUrl(doctor.getHeadUrl());
        vo.setTitleId(doctor.getTitleId());
        vo.setTitle(doctor.getTitleId() == null ? "" : TitleUtil.getTitle(doctor.getTitleId()));
        vo.setExpertise(doctor.getExpertise() == null ? "" : doctor.getExpertise());
        vo.setIntroduction(doctor.getIntroduction() == null ? "" : doctor.getIntroduction());
        vo.setHospitalId(doctor.getHospitalId());
        vo.setHospitalName(doctor.getHospitalName() == null ? "" : doctor.getHospitalName());
        // 有可能为空，则直接取dr_hosptial表的值
        if (StringUtils.isEmpty(vo.getHospitalName()) && hospitalEntityMap.get(doctor.getHospitalId()) != null) {
            vo.setHospitalName(hospitalEntityMap.get(doctor.getHospitalId()).getName());
        }
        // 医院级别  dr_hospital表的 level_type 和 level 字段
        vo.setHospitalLevel(hospitalEntityMap.get(doctor.getHospitalId()) == null ? "" : hospitalEntityMap.get(doctor.getHospitalId()).getLevel());
        vo.setHospitalLevelType(hospitalEntityMap.get(doctor.getHospitalId()) == null ? null : hospitalEntityMap.get(doctor.getHospitalId()).getLevelType());

        vo.setDepartmentId(doctor.getDepartmentId());
        // 科室名称 dr_department 表的 name 字段
        vo.setDepartmentName(drDepartmentEntityMap.get(doctor.getDepartmentId()) == null ? "" : drDepartmentEntityMap.get(doctor.getDepartmentId()).getName());
        // 有可能为空，则直接取dr_department表的值
        if (StringUtils.isEmpty(vo.getDepartmentName()) && drDepartmentEntityMap.get(doctor.getDepartmentId()) != null) {
            vo.setDepartmentName(drDepartmentEntityMap.get(doctor.getDepartmentId()).getName());
        }
        vo.setAgencyId(relationsMap.get(doctor.getId()) == null ? 0 : relationsMap.get(doctor.getId()).getAgencyId());
        return vo;
    }

    @Override
    public Result checkRegisterTccc(String mobile, String smsCode) {
        //校验验证码
        VerifyContainer checkTCCC = new VerifyContainer();
        IBaseResult result = checkTCCC.addStrategy(new PhoneVerify(mobile))
                .addStrategy(new SmsCodeVerify(mobile, smsCode, SmsCacheConstants.PHONE_REGISTER_TCCC_KEY)).exec();
        if (!ResultStatus.isSuccess(result)) {
            return Result.failed(result);
        }

        //销售信息
        Long ucUserId = UserUtil.getUserId();
        BsUserInfoVO bsUserInfoVO = BeanUtil.toBean(bsUserInfoService.selectByUcUserId(ucUserId), BsUserInfoVO.class);

        if (Objects.isNull(bsUserInfoVO)){
            return Result.failed("用户不存在");
        }

        String userName = bsUserInfoVO.getUserName();
        String erpId = bsUserInfoVO.getErpId();
        Integer role = UserUtil.getRole();

        //注册TCCC
        RegisterSeatRequest request = new RegisterSeatRequest();
        request.setUcUserId(ucUserId);
        request.setErpId(erpId);
        request.setUserRole(role);
        request.setName(userName);
        request.setPhone(mobile);
        log.info("验证注册TCCC，parame：{}", request);
        return tcccServiceApi.registerAndSaveSeat(request);
    }

    @Override
    public UserVO getUserByIdAndType(Long id, Integer accountType) {
        UserVO userVO = new UserVO();
        if (AccountTypeEnum.isAssistant(accountType)) {
            BsUserInfoEntity bsUserInfoEntity = bsUserInfoService.selectById(id);
            userVO = new UserVO(accountType, bsUserInfoEntity.getId(), bsUserInfoEntity.getUcUserId(), bsUserInfoEntity.getErpId(), bsUserInfoEntity.getUserName(), bsUserInfoEntity.getPhone());
        }
        if (AccountTypeEnum.isPatient(accountType)) {
            PatientEntity patientEntity = patientService.getById(id);
            userVO = new UserVO(accountType, patientEntity.getId(), patientEntity.getUcUserId(), null, patientEntity.getName(), patientEntity.getPhone());
        }
        if (AccountTypeEnum.isDoctor(accountType)) {
            DoctorEntity doctorEntity = doctorService.getById(id);
            userVO = new UserVO(accountType, doctorEntity.getId(), doctorEntity.getUcUserId(), null, doctorEntity.getName(), doctorEntity.getPhone());
        }
        return userVO;
    }

    @Override
    public List<UcUserInfoVO> matchingByNames(MatchUserByNameDTO matchUserByNameDTO) {

        // 根据姓名查询
        List<UcUserInfoVO> vos = new ArrayList<>();
        List<UcUserEntity> list = new ArrayList<>();
        if (matchUserByNameDTO.isFuzzyMatch()) {
            list = ucUserService.list(Wrappers.<UcUserEntity>lambdaQuery().like(UcUserEntity::getRealName, matchUserByNameDTO.getMatchName()));
        } else {
            list = ucUserService.list(Wrappers.<UcUserEntity>lambdaQuery().eq(UcUserEntity::getRealName, matchUserByNameDTO.getMatchName()));
        }
        if (CollectionUtil.isEmpty(list)) {
            return vos;
        }
        if (CollectionUtil.isNotEmpty(matchUserByNameDTO.getAccountType())) {
            Set<Long> userIdSet = list.stream().map(UcUserEntity::getId).collect(Collectors.toSet());
            List<UcUserRoleEntity> roleList = ucUserRoleService.list(Wrappers.<UcUserRoleEntity>lambdaQuery()
                    .in(UcUserRoleEntity::getUserId, userIdSet)
                    .in(UcUserRoleEntity::getRoleId, matchUserByNameDTO.getAccountType()));
            if (CollectionUtil.isEmpty(roleList)) {
                return vos;
            }
            Map<Long, List<UcUserRoleEntity>> roleMap = roleList.stream().collect(Collectors.groupingBy(UcUserRoleEntity::getUserId));
            Set<Long> finalUserIds = roleList.stream().map(UcUserRoleEntity::getUserId).collect(Collectors.toSet());
            List<UcUserEntity> userEntities = list.stream().filter(ucUserEntity -> finalUserIds.contains(ucUserEntity.getId())).collect(Collectors.toList());
            for (UcUserEntity userEntity : userEntities) {
                UcUserInfoVO vo = BeanMapper.map(userEntity, UcUserInfoVO.class);
                List<Integer> accountTypes = roleMap.get(userEntity.getId()).stream().map(i -> i.getRoleId().intValue()).collect(Collectors.toList());
                vo.setAccountType(accountTypes);
                vo.setUcUserId(userEntity.getId());
                vos.add(vo);
            }
        }
        return vos;
    }

    @Override
    public String getUserNameByAccountTypeAndUcUserId(Long ucUserId, Integer accountType) {
        String name = "";
        if (AccountTypeEnum.isAssistant(accountType)) {
            BsUserInfoEntity bsUserInfoEntity = bsUserInfoService.selectByUcUserId(ucUserId);
            name = bsUserInfoEntity.getUserName();
        }
        if (AccountTypeEnum.isPatient(accountType)) {
            List<PatientEntity> patientEntityList = patientService.selectByUcUserId(ucUserId);
            PatientEntity patient = patientEntityList.stream().filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst().orElse(patientEntityList.get(0));
            name = StrUtil.isBlank(patient.getName()) ? patient.getNickName() : patient.getName();
        }
        if (AccountTypeEnum.isDoctor(accountType)) {
            DoctorEntity doctor = doctorService.getDoctorByUcUserId(ucUserId);
            name = doctor.getName();
        }
        if (AccountTypeEnum.isDoctorAssistant(accountType)) {
            DaDoctorAssistantEntity daDoctorAssistant = daDoctorAssistantService.selectByUcUserId(ucUserId);
            name = daDoctorAssistant.getRealName();
        }
        return name;
    }

    @Override
    public SimpleUcUserVO getSimpleUcUserInfoByEprId(@RequestParam("erpId") String erpId) {
        Wrapper<UcUserEntity> queryWrapper = Wrappers.<UcUserEntity>lambdaQuery().eq(UcUserEntity::getErpId, erpId).orderByDesc(UcUserEntity::getId);
        List<UcUserEntity> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        SimpleUcUserVO simpleUcUserVO = BeanMapper.map(list.get(0), SimpleUcUserVO.class);
        simpleUcUserVO.setId(list.get(0).getId());
        return simpleUcUserVO;
    }

    @Override
    public List<SimpleUcUserVO> getSimpleUcUserInfoByEprIds(List<String> erpIds) {
        if (CollectionUtil.isEmpty(erpIds)) {
            return new ArrayList<>();
        }
        Wrapper<UcUserEntity> queryWrapper = Wrappers.<UcUserEntity>lambdaQuery().in(UcUserEntity::getErpId, erpIds).orderByDesc(UcUserEntity::getId);
        List<UcUserEntity> list = this.list(queryWrapper);

        List<SimpleUcUserVO> patientVOList = BeanMapper.mapList(list, UcUserEntity.class, SimpleUcUserVO.class);
        return patientVOList;
    }

    @Override
    public UserVO getUserPhoneById(Long id) {
        UcUserEntity ucUserEntity = baseMapper.selectById(id);
        if (ucUserEntity == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        userVO.setPhone(ucUserEntity.getMobile());
        userVO.setId(ucUserEntity.getId());
        userVO.setUcUserId(ucUserEntity.getId());
        userVO.setName(ucUserEntity.getRealName());
        userVO.setErpId(ucUserEntity.getErpId());
        return userVO;
    }

}