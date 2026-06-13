package com.drstrong.health.user.service.patient.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.dto.patient.PatientProfileCommonDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BdPatientInfoMqMsg;
import com.drstrong.health.common.mq.UpdatePatientScaleResultMqMsg;
import com.drstrong.health.common.request.ClimactericScaleBannerRequest;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.redis.annotation.NoRepeatSubmit;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.constants.PatientConstant;
import com.drstrong.health.user.constants.SmsCacheConstants;
import com.drstrong.health.user.constants.SurveyConstant;
import com.drstrong.health.user.constants.WxApiConstant;
import com.drstrong.health.user.controller.api.HuaweiCloudApi;
import com.drstrong.health.user.dao.*;
import com.drstrong.health.user.dto.PatientBaseInfoDTO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.request.OldOrNewPatientRequest;
import com.drstrong.health.user.dto.request.PatientBaseParam;
import com.drstrong.health.user.dto.request.QueryPatientReq;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.request.activity.DoctorTeamPatientInfoListRequest;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.dto.request.patient.LastUseDoctorRequest;
import com.drstrong.health.user.dto.response.DoctorStudioVO;
import com.drstrong.health.user.dto.response.FindDoctorTitleVO;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.dto.response.SkipFlagInfoVO;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.enums.*;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.handler.PatientBacklogHandler;
import com.drstrong.health.user.handler.PatientProfileHandler;
import com.drstrong.health.user.mapper.PatientMapper;
import com.drstrong.health.user.mapper.SimplePatientMapper;
import com.drstrong.health.user.properties.activity.ActivityProperties;
import com.drstrong.health.user.remote.*;
import com.drstrong.health.user.service.ICmsRecordAgencyService;
import com.drstrong.health.user.service.activity.IActivityProjectManageService;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.activity.IActivityProjectRecordService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IPatientPersonalDoctorService;
import com.drstrong.health.user.service.doctor.IProjectPatientInfoService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.source.IUserInformationCommonService;
import com.drstrong.health.user.service.ucenter.IUcScanRecordService;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.service.ucenter.IUcWeixinOpenidService;
import com.drstrong.health.user.service.wexin.WxApiService;
import com.drstrong.health.user.utils.DateUtils;
import com.drstrong.health.user.utils.IdCardUtils;
import com.drstrong.health.user.vo.OldOrNewPatientVO;
import com.drstrong.health.user.vo.ShippingInfoVO;
import com.drstrong.health.user.vo.patient.*;
import com.drstrong.health.user.vo.source.ScanQrPayloadResponse;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service("patientService")
@Slf4j
public class PatientServiceImpl extends ServiceImpl<PatientDao, PatientEntity> implements IPatientService {

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private SimplePatientMapper simplePatientMapper;

    @Autowired
    private WxApiService wxApiService;

    @Autowired
    private PatientDao patientDao;

    @Autowired
    private HuaweiCloudApi huaweiCloudApi;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private UcUserDao ucUserDao;

    @Autowired
    private UcWeixinInfoDao ucWeixinInfoDao;

    @Autowired
    private IUcWeixinOpenidService ucWeixinOpenidService;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private IUcUserService ucUserService;

    @Autowired
    private ICmsRecordAgencyService cmsRecordAgencyService;

    @Autowired
    private IPatientPersonalDoctorService patientPersonalDoctorService;

    @Autowired
    private PatientPersonalDoctorDao patientPersonalDoctorDao;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IUserInformationCommonService userInformationCommonService;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private ActivityProperties activityProperties;

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @Resource
    private MqMessageHandler mqMessageHandler;
    @Resource
    private IPatientService patientService;
    @Resource
    private ActivityProjectPatientDao activityProjectPatientDao;
    @Resource
    private IActivityProjectManageService activityProjectManageService;
    @Resource
    private IProjectPatientInfoService projectPatientInfoService;

    @Resource
    private PatientRemotePlus patientRemotePlus;

    @Value("${climacteric.scaleBannerExpire.time:604800}")
    private Integer scaleBannerExpireTime;

    @Resource
    private B2cRemotePlus b2cRemotePlus;

    @Resource
    private OrderRemotePlus orderRemotePlus;

    // 线程池大小
    private final Integer FIX_POOL_SIZE = 8;

    // 数据页码
    private AtomicInteger page;

    // 记录插入的文档总数
    private AtomicLong countTotal;

    // 线程池Count
    private CountDownLatch countDownLatch;

    @Resource
    private DoctorRemotePlus doctorRemotePlus;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Resource
    private PatientProfileHandler patientProfileHandler;

    @Value("${user.patient.update.gnq.scale.result.msg.topic:topId_patient_update_gnq_result_msg}")
    private String updatePatientGnqScaleResultTopic;

    @Value("${user.patient.bd.update.info.topic:topId_bd_update_patient_info_msg}")
    private String bdPatientInfoTopic;

    @Value("#{'${uc.user.find.doctor.banner:ACT_GNQ,ACT_ZYNX,ACT_ZYNX_REACH}'.split(',')}")
    private List<String> findDoctorBannerList;

    @Value("#{'${uc.user.first.banner.women.join.list:ACT_ZYNX,ACT_ZYNX_REACH}'.split(',')}")
    private List<String> firstBannerWomenJoinList;

    @Value("#{${project.source.map}}")
    private Map<Long, Integer> projectSourceMap;

    @Resource
    @Lazy
    private IUcScanRecordService ucScanRecordService;

    @Override
    public IPage<PatientEntity> queryPage(Page<PatientEntity> page, QueryWrapper<PatientEntity> queryWrapper) {
        return this.page(page, queryWrapper);
    }

    @NoRepeatSubmit(expireSeconds = 7200)
    @Override
    public void batchSaveUnionId2(Integer agencyId, Integer size, Integer cancel) throws InterruptedException {
        if (!AgencyEnum.HAINAN.getCode().equals(agencyId) && !AgencyEnum.TONGLU.getCode().equals(agencyId)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }

        /**
         * 微信开放文档 用户管理 -> 获取用户基本信息（UnionID机制） -> 批量获取用户基本信息
         * 文档链接：https://developers.weixin.qq.com/doc/offiaccount/User_Management/Get_users_basic_information_UnionID.html#UinonId
         * 注意：开发者可通过该接口来批量获取用户基本信息。最多支持一次拉取100条。
         */
        if (Objects.isNull(size)) {
            size = 100;
        } else if (size > 100) {
            log.error("batchSaveUnionId2 size={}不合法", size);
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }

        List<PatientEntity> patientList = getAllPatientsByAgencyId(agencyId, cancel);
        List<List<PatientEntity>> partitionPatients = Lists.partition(patientList, size);
        if (partitionPatients.size() < FIX_POOL_SIZE) {
            partitionPatients.forEach(patientEntities -> updateWxUntionIdByPartition(agencyId, patientEntities));
        } else {
            processByMulti(agencyId, partitionPatients);
        }
    }

    private void processByMulti(Integer agencyId, List<List<PatientEntity>> partitionPatients) throws InterruptedException {
        initParams();

        final long startTime = System.currentTimeMillis();

        final long endPage = partitionPatients.size() - 1;
        final ExecutorService pool = Executors.newFixedThreadPool(FIX_POOL_SIZE);
        for (int i = 0; i < FIX_POOL_SIZE; i++) {
            pool.execute(() -> {
                runTask(agencyId, partitionPatients, endPage);
            });
        }
        countDownLatch.await();

        log.info("agencyId={}更新记录数：{}，共消耗时间：{} ms", agencyId, countTotal, System.currentTimeMillis() - startTime);
        pool.shutdownNow();
    }

    private List<PatientEntity> getAllPatientsByAgencyId(Integer agencyId, Integer cancel) {
        QueryWrapper<PatientEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda()
                .eq(PatientEntity::getAgencyId, agencyId)
                .eq(PatientEntity::getWxUnionId, GlobalConstant.EMPTY_STRING)
//                .notIn(PatientEntity::getFlag, Arrays.asList(3, 4))
                .ne(PatientEntity::getFlag, 4)
                .select(PatientEntity::getId, PatientEntity::getOpenId, PatientEntity::getWxUnionId);
        if (Objects.nonNull(cancel)) {
            queryWrapper.lambda().eq(PatientEntity::getCancel, cancel);
        }

        return this.list(queryWrapper);
    }

    private void runTask(Integer agencyId, List<List<PatientEntity>> partitionPatients, long endPage) {
        try {
            while (true) {
                int currentPage = setPage();
                if (currentPage > endPage) {
                    break;
                }

                log.info("runTask currentPage={}", currentPage);

                List<PatientEntity> patientEntities = partitionPatients.get(currentPage);
                if (!CollectionUtils.isEmpty(patientEntities)) {
                    updateWxUntionIdByPartition(agencyId, patientEntities);
                }
            }
        } finally {
            countDownLatch.countDown();
        }
    }

    private int setPage() {
        return page.addAndGet(1);
    }

    private void updateWxUntionIdByPartition(Integer agencyId, List<PatientEntity> partitionPatient) {
        Map<String, PatientEntity> patientMap = partitionPatient.stream()
                .filter(p -> StringUtils.isNotEmpty(p.getOpenId()) && StringUtils.isEmpty(p.getWxUnionId()))
                .collect(Collectors.toMap(PatientEntity::getOpenId, Function.identity()));
        if (patientMap.isEmpty()) {
            log.info("此次无需更新");
            return;
        }

        List<JSONObject> paramList = patientMap.keySet().stream().map(openId -> {
            JSONObject paramJ = new JSONObject();
            paramJ.put("openid", openId);
            paramJ.put("lang", "zh_CN");
            return paramJ;
        }).collect(Collectors.toList());

        JSONObject wxParamJ = new JSONObject();
        wxParamJ.put("user_list", paramList);
        String paramStr = wxParamJ.toJSONString();

        JSONObject wxResultJ = getWxResult(agencyId, paramStr);

        if (ObjectUtils.isEmpty(wxResultJ)) {
            log.error("获取微信信息失败, paramStr={}, agencyId={}", paramStr, agencyId);
        } else {
            JSONArray userInfoList = wxResultJ.getJSONArray("user_info_list");
            List<PatientEntity> updatePatientEntities = Lists.newArrayList();
            if (CollectionUtils.isEmpty(userInfoList)) {
                log.error("获取unionId失败, wxParamJ={}, wxResultJ={}", paramStr, wxResultJ);
                if (partitionPatient.size() == 1 && "40003".equals(wxResultJ.getString("errcode"))) {
                    PatientEntity patientEntity = partitionPatient.get(0);
                    Long patientId = patientEntity.getId();
                    patientEntity = new PatientEntity();
                    patientEntity.setId(patientId);
                    patientEntity.setFlag(4); // 微信返回openid无效
                    patientEntity.setChangedAt(new Date());
                    this.updateById(patientEntity);
                }
                return;
            }

            for (Object userInfoObj : userInfoList) {
                JSONObject userInfoJ = (JSONObject) userInfoObj;
                String openid = userInfoJ.getString("openid");
                String unionid = userInfoJ.getString("unionid");
                if (StringUtils.isNotEmpty(openid) && StringUtils.isNotEmpty(unionid)) {
                    PatientEntity patientEntity = patientMap.get(openid);
                    Long patientId = patientEntity.getId();
                    patientEntity = new PatientEntity();
                    patientEntity.setId(patientId);
                    patientEntity.setWxUnionId(unionid);
                    patientEntity.setChangedAt(new Date());
                    updatePatientEntities.add(patientEntity);
                } else {
                    if ("0".equals(userInfoJ.getString("subscribe"))) { // 该用户未关注该公众号
                        PatientEntity patientEntity = patientMap.get(openid);
                        Long patientId = patientEntity.getId();
                        patientEntity = new PatientEntity();
                        patientEntity.setId(patientId);
                        patientEntity.setFlag(3); // 微信返回未关注,且获取不到unionid
                        patientEntity.setChangedAt(new Date());
                        updatePatientEntities.add(patientEntity);
                        log.info("用户未关注该公众号, userInfoJ={}", userInfoJ);
                    } else {
                        log.error("获取不到unionId, userInfoJ={}", userInfoJ);
                    }
                }
            }

            if (!CollectionUtils.isEmpty(updatePatientEntities)) {
                log.info("开始更新wx_union_id，size={}", updatePatientEntities.size());
                if (this.updateBatchById(updatePatientEntities)) {
                    countTotal.addAndGet(updatePatientEntities.size());
                }
            }
        }
    }

    private JSONObject getWxResult(Integer agencyId, String paramStr) {
        JSONObject wxResultJ = null;
        while (true) {
            // 获取access_token
            String accessToken = wxApiService.getAccessToken(agencyId, false);

            String wxResult = HttpUtil.post(WxApiConstant.WX_TOKEN_URL_PREFIX + accessToken, paramStr);
            if (StringUtils.isEmpty(wxResult)) {
                continue;
            }

            wxResultJ = JSON.parseObject(wxResult);
            if ("40001".equals(wxResultJ.getString("errcode"))) {
                // 获取无效的accessToken后调用微信接口重新获取accessToken
                accessToken = wxApiService.getAccessToken(agencyId, true);

                wxResult = HttpUtil.post(WxApiConstant.WX_TOKEN_URL_PREFIX + accessToken, paramStr);
                if (StringUtils.isEmpty(wxResult)) {
                    continue;
                }

                wxResultJ = JSON.parseObject(wxResult);
                if ("40001".equals(wxResultJ.getString("errcode"))) {
                    break;
                }
            } else {
                break;
            }
        }
        return wxResultJ;
    }

    private void initParams() {
        page = new AtomicInteger(-1); // 赋初始值
        countTotal = new AtomicLong(0); // 赋初始值
        countDownLatch = new CountDownLatch(FIX_POOL_SIZE);
    }

    @Override
    public Result getPatientBaseInfo() {
        Long userId = UserUtil.getUserId();

        PatientEntity patientEntity = getPatientEntity(userId);
        if (patientEntity == null) {
            log.error("患者不存在, userId:{}", userId);
            return Result.failed(PatientErrorCodeEnum.PATIENT_NOT_EXIT);
        }
        if (patientEntity.getAccountStatus() != 0) {
            log.error("患者账号被禁用, userId:{}", userId);
            return Result.failed(PatientErrorCodeEnum.PATIENT_ACCOUNT_DISABLE);
        }
        PatientVO patientVO = patientMapper.map(patientEntity);
        patientVO.setInformationStatus(patientEntity.getInformationStatus());
        //是否绑定微信
        QueryWrapper<UcWeixinInfoEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda().eq(UcWeixinInfoEntity::getUserId, userId);
        UcWeixinInfoEntity ucWeixinInfoEntity = ucWeixinInfoDao.selectOne(queryWrapper);
        patientVO.setSubscribe(SubscribeEnum.NO.getCode());
        if (ucWeixinInfoEntity != null) {
            if (SubscribeEnum.YES.getCode().equals(ucWeixinInfoEntity.getSubscribe())) {
                patientVO.setSubscribe(SubscribeEnum.YES.getCode());
            }
        }
        //小程序openId
        String openId = ucWeixinOpenidService.selectOpenId(userId, AccountTypeEnum.PATIENT.getValue(), PlatformTypeEnum.WECHAT_APPLET.getValue());
        patientVO.setMiniOpenId(openId);

        //手机
        patientVO.setPhone(ucUserService.selectMobileById(userId).getData());
        Integer bindDoctorCount = patientPersonalDoctorDao.getPatientBindDoctorCount(userId);
        patientVO.setBindDoctor(bindDoctorCount == 0 ? 0 : 1);

        //患者年龄计算:根据生日获取年龄
        if (Objects.nonNull(patientVO.getBirthday())) {
            patientVO.setAge(DateUtil.ageOfNow(patientVO.getBirthday()));
        }
        try {
            //补偿活动项目关联
            activityProjectPatientService.compensatePatientAssociatedProject(userId);
            //获取用户参与项目列表
            ActivityJoinRequest activityJoinRequest = new ActivityJoinRequest();
            activityJoinRequest.setUserType(AccountTypeEnum.PATIENT.getValue());
            activityJoinRequest.setUcUserId(userId);
            activityJoinRequest.setShowType(1);
            Result<List<ActivityJoinResponse>> activityInfosResult = activityProjectPatientService.joinProjectDoctorAndPatientInfo(activityJoinRequest);
            List<ActivityJoinResponse> activityInfos = Optional.ofNullable(activityInfosResult).map(Result::getData).orElse(Lists.newArrayList());
            activityInfos = activityInfos.stream().limit(1).collect(Collectors.toList());
            patientVO.setActivityInfos(activityInfos);
        } catch (Exception e) {
            log.error("获取用户参与项目列表异常", e);
        }
        return Result.success(patientVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result saveBaseInfo(PatientBaseParam baseParam) {
        Long userId = UserUtil.getUserId();
        PatientEntity patientEntity = getPatientEntity(userId);

        UcUserEntity ucUserEntity = new UcUserEntity();
        ucUserEntity.setId(userId);

        if (patientEntity == null) {
            log.error("患者不存在, userId:{}", userId);
            return Result.failed(PatientErrorCodeEnum.PATIENT_NOT_EXIT);
        }
        if (patientEntity.getAccountStatus() != 0) {
            log.error("患者账号被禁用, userId:{}", userId);
            return Result.failed(PatientErrorCodeEnum.PATIENT_ACCOUNT_DISABLE);
        }
        //头像
        if (StringUtils.isNotEmpty(baseParam.getPhoto())) {
            patientEntity.setHeadUrl(baseParam.getPhoto());
            ucUserEntity.setHeadUrl(baseParam.getPhoto());
        }
        //昵称
        if (StringUtils.isNotEmpty(baseParam.getNickName())) {
            patientEntity.setNickName(baseParam.getNickName());
            ucUserEntity.setNickname(baseParam.getNickName());
        }

        //手机号
        if (StringUtils.isNotEmpty(baseParam.getPhone())) {
            //校验验证码
            String code = baseParam.getCode();
            String cacheKey = SmsCacheConstants.getCacheKey(SmsCacheConstants.getActionTypeKey(SmsCacheConstants.ACTION_TYPE_CHANGE), baseParam.getPhone());
            String cacheKeyCode = (String) redisUtils.get(cacheKey);
            if (StringUtils.isEmpty(code)) {
                //验证码为空
                return Result.failed(PatientErrorCodeEnum.SMS_CODE_EMPTY);
            }
            if (cacheKeyCode == null) {
                // 验证码过期
                return Result.failed(PatientErrorCodeEnum.SMS_CODE_EXPIRED);

            } else if (!cacheKeyCode.equals(baseParam.getCode())) {
                //验证码错误
                return Result.failed(PatientErrorCodeEnum.SMS_CODE_ERROR);
            }
            patientEntity.setPhone(baseParam.getPhone());
            ucUserEntity.setMobile(baseParam.getPhone());
        }
        // 更新患者信息
        patientEntity.setChangedAt(new Date());
        this.patientDao.updateById(patientEntity);
        ucUserDao.updateById(ucUserEntity);
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result patientVerified(PatientBaseParam baseParam) {
        Long userId = UserUtil.getUserId();
        baseParam.setUcUserId(userId);
        //参数校验
        if (StringUtils.isEmpty(baseParam.getIdCard()) || StringUtils.isEmpty(baseParam.getName())) {
            log.error("saveBaseInfo Error ; patient name is empty : patientId {}", userId);
            return Result.failed(PatientErrorCodeEnum.VERIFIED_PARAM_ERROR);
        }

        PatientEntity patientEntity = getPatientEntity(userId);
        if (patientEntity == null) {
            log.error("患者不存在, userId:{}", userId);
            return Result.failed(PatientErrorCodeEnum.PATIENT_NOT_EXIT);
        }
        if (patientEntity.getAccountStatus() != 0) {
            log.error("患者账号被禁用, userId:{}", userId);
            return Result.failed(PatientErrorCodeEnum.PATIENT_ACCOUNT_DISABLE);
        }

        // 处理就诊人  列表 此处需要校验就诊人状态
        if (!patientProfileHandler.checkAndSetPatientProfileCommonVO(userId, baseParam)) {
            return Result.failed(PatientErrorCodeEnum.PATIENT_NOT_EXIT);
        }

        String idCard = baseParam.getIdCard();
        // 末尾为*的替换成X
        if (idCard.length() == 18 && idCard.toUpperCase().endsWith("*")) {
            idCard = idCard.substring(0, 17) + "X";
        }
        // 合法校验
        if (!IdCardUtils.validateCard(idCard)) {
            log.error("身份证不合法");
            return Result.failed(PatientErrorCodeEnum.ID_CARD_ERROR);
        }
        //校验姓名合法
        if (StringUtils.isNotBlank(baseParam.getName()) && !valRealName(baseParam.getName())) {
            log.error("姓名不合法");
            return Result.failed(PatientErrorCodeEnum.NAME_ERROR);
        }
        idCard = idCard.toUpperCase();
        Result result = huaweiCloudApi.idCardVerification(userId, idCard, baseParam.getName());

        //认证成功更新用户信息
        updateUserInfo(baseParam, userId, patientEntity, result);

        return result;
    }

    @Override
    @Transactional
    public void improveInformation(ImproveInformationRequest improveInformationRequest) {
        Ensure.that(improveInformationRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Long userId = improveInformationRequest.getUcPatientId();
        if (null == userId || 0L == userId) {
            userId = UserUtil.getUserId();
        }

        PatientEntity patientEntity = getPatientEntity(userId);


        if (patientEntity == null) {
            log.error("患者不存在, userId:{}", userId);
            throw new BusinessException(PatientErrorCodeEnum.PATIENT_NOT_EXIT);
        }
        if (patientEntity.getAccountStatus() != 0) {
            log.error("患者账号被禁用, userId:{}", userId);
            throw new BusinessException(PatientErrorCodeEnum.PATIENT_ACCOUNT_DISABLE);
        }

        if (YesNoEnum.isYes(patientEntity.getInformationStatus())) {
            return;
        }

        //校验姓名合法
        if (StringUtils.isNotBlank(improveInformationRequest.getName()) && !valRealName(improveInformationRequest.getName())) {
            log.error("姓名不合法");
            throw new BusinessException("姓名填写内容限中文或英文");
        }

        if (null == improveInformationRequest.getGender()) {
            throw new BusinessException("请选择性别");
        }

        if (DateUtil.date().isBefore(improveInformationRequest.getBirthday())) {
            throw new BusinessException("请选择正确的出生日期");
        }


        if (YesNoEnum.isYes(patientEntity.getStatus())) {
            log.warn("用户已认证，无需完善信息");
            throw new BusinessException(PatientErrorCodeEnum.ALREADY_VERIFIED);
        }

        fillInformation(improveInformationRequest, patientEntity);

        patientDao.updateById(patientEntity);

        //更新用户中心表
        UcUserEntity ucUserEntity = UcUserEntity.builder()
                .id(userId)
                .realName(patientEntity.getName())
                .age(patientEntity.getAge())
                .gender(PatientConstant.getUcGender(patientEntity.getGender())).build();
        ucUserDao.updateById(ucUserEntity);

        // 患者完善信息 同步更新本人就诊人
        patientRemotePlus.synPatientToProfileSelf(new PatientProfileCommonDTO().setUcPatientId(userId).setAge(ucUserEntity.getAge())
                .setGender(improveInformationRequest.getGender()).setPatientProfileName(ucUserEntity.getRealName()));

        //调用im更新用户信息
        EmUserDTO emUserDTO = new EmUserDTO();
        emUserDTO.setUserId(userId);
        emUserDTO.setUsername(patientEntity.getName());
        log.info("调用im更新用户信息： userId：{}， name：{}", emUserDTO.getUserId(), emUserDTO.getUsername());
        CommonResponse commonResponse = imServiceApi.updateEmUser(emUserDTO);
        log.info("调用im更新用户信息 resultCode:{}, msg:{}", commonResponse.getCode(), commonResponse.getMsg());

        //更新量表信息
        UpdatePatientScaleResultMqMsg updatePatientScaleResultMqMsg = new UpdatePatientScaleResultMqMsg();
        updatePatientScaleResultMqMsg.setUcPatientId(userId);
        mqMessageHandler.sendMsg(updatePatientGnqScaleResultTopic, null, updatePatientScaleResultMqMsg);

        // 更新BD陪诊患者信息
        bdUpdatePatientInfo(userId, patientEntity.getName(), patientEntity.getAge(), patientEntity.getGender());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void improveInformationNoBirthday(ImproveInformationRequest improveInformationRequest) {
        boolean isSelf = improveInformationRequest.getPatientProfileCommonVO().getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode());
        Long userId = improveInformationRequest.getUcPatientId();
        if (null == userId || 0L == userId) {
            userId = UserUtil.getUserId();
        }
        Ensure.that(improveInformationRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        PatientEntity patientEntity = getPatientEntity(userId);
        if (patientEntity == null) {
            log.error("患者不存在, userId:{}", userId);
            throw new BusinessException(PatientErrorCodeEnum.PATIENT_NOT_EXIT);
        }
        if (patientEntity.getAccountStatus() != 0) {
            log.error("患者账号被禁用, userId:{}", userId);
            throw new BusinessException(PatientErrorCodeEnum.PATIENT_ACCOUNT_DISABLE);
        }

        //校验姓名合法
        if (StringUtils.isNotBlank(improveInformationRequest.getName()) && !valRealName(improveInformationRequest.getName())) {
            log.error("姓名不合法");
            throw new BusinessException("姓名填写内容限中文或英文");
        }
        if (null == improveInformationRequest.getGender()) {
            throw new BusinessException("请选择性别");
        }

        // 患者完善信息 同步更新 就诊人
        patientRemotePlus.synPatientToProfileSelf(new PatientProfileCommonDTO().setPatientProfileId(improveInformationRequest.getPatientProfileCommonVO().getPatientProfileId())
                .setUcPatientId(userId).setAge(improveInformationRequest.getAge())
                .setGender(improveInformationRequest.getGender()).setPatientProfileName(improveInformationRequest.getName()));

        // 更新BD陪诊患者信息
        bdUpdatePatientInfo(userId, improveInformationRequest.getName(), improveInformationRequest.getAge(), improveInformationRequest.getGender());

        if (!isSelf) {
            log.info("非本人就诊人，不更新患者信息, improveInformationRequest={}", improveInformationRequest);
            return;
        }

        if (YesNoEnum.isYes(patientEntity.getInformationStatus())) {
            log.info("已完善信息，不可以再完善信息");
            return;
        }

        if (YesNoEnum.isYes(patientEntity.getStatus())) {
            log.warn("用户已认证，无需完善信息");
            throw new BusinessException(PatientErrorCodeEnum.ALREADY_VERIFIED);
        }

        // 更新其他相关的信息
        updateRelationBusinessInfo(improveInformationRequest, patientEntity, userId);

        // 更新BD陪诊患者信息
        // bdUpdatePatientInfo(userId, patientEntity.getName(), patientEntity.getAge(), patientEntity.getGender());
    }

    private void updateRelationBusinessInfo(ImproveInformationRequest improveInformationRequest, PatientEntity patientEntity, Long userId) {
        fillInformationNoBirthday(improveInformationRequest, patientEntity);
        patientDao.updateById(patientEntity);

        //更新用户中心表
        UcUserEntity ucUserEntity = UcUserEntity.builder()
                .id(userId)
                .realName(patientEntity.getName())
                .age(patientEntity.getAge())
                .gender(PatientConstant.getUcGender(patientEntity.getGender())).build();
        ucUserDao.updateById(ucUserEntity);
        //调用im更新用户信息
        EmUserDTO emUserDTO = new EmUserDTO();
        emUserDTO.setUserId(userId);
        emUserDTO.setUsername(patientEntity.getName());
        log.info("调用im更新用户信息： userId：{}， name：{}", emUserDTO.getUserId(), emUserDTO.getUsername());
        CommonResponse commonResponse = imServiceApi.updateEmUser(emUserDTO);
        log.info("调用im更新用户信息 resultCode:{}, msg:{}", commonResponse.getCode(), commonResponse.getMsg());

        //更新量表信息
        UpdatePatientScaleResultMqMsg updatePatientScaleResultMqMsg = new UpdatePatientScaleResultMqMsg();
        updatePatientScaleResultMqMsg.setUcPatientId(userId);
        mqMessageHandler.sendMsg(updatePatientGnqScaleResultTopic, null, updatePatientScaleResultMqMsg);
    }

    @Override
    public void improveInformationFromProfile(ImproveInformationRequest improveInformationRequest) {
        Long userId = improveInformationRequest.getUcPatientId();
        if (null == userId || 0L == userId) {
            userId = UserUtil.getUserId();
        }
        Ensure.that(improveInformationRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        PatientEntity patientEntity = getPatientEntity(userId);
        if (patientEntity == null) {
            log.error("患者不存在, userId:{}", userId);
            throw new BusinessException(PatientErrorCodeEnum.PATIENT_NOT_EXIT);
        }
        if (patientEntity.getAccountStatus() != 0) {
            log.error("患者账号被禁用, userId:{}", userId);
            throw new BusinessException(PatientErrorCodeEnum.PATIENT_ACCOUNT_DISABLE);
        }

        //校验姓名合法
        if (StringUtils.isNotBlank(improveInformationRequest.getName()) && !valRealName(improveInformationRequest.getName())) {
            log.error("姓名不合法");
            throw new BusinessException("姓名填写内容限中文或英文");
        }
        if (null == improveInformationRequest.getGender()) {
            throw new BusinessException("请选择性别");
        }

        // 更新BD陪诊患者信息
        bdUpdatePatientInfo(userId, patientEntity.getName(), patientEntity.getAge(), patientEntity.getGender());

        if (YesNoEnum.isYes(patientEntity.getInformationStatus())) {
            log.info("已完善信息，不可以再完善信息");
            return;
        }

        if (YesNoEnum.isYes(patientEntity.getStatus())) {
            log.warn("用户已认证，无需完善信息");
            return;
        }

        // 更新其他相关的信息
        updateRelationBusinessInfo(improveInformationRequest, patientEntity, userId);

    }

    public void fillInformation(ImproveInformationRequest improveInformationRequest, PatientEntity patientEntity) {
        // 如果是项目中的完善信息页面,需要根据项目配置,来确定传入的是名称还是姓氏
        if (StrUtil.isNotBlank(improveInformationRequest.getProjectCode())) {
            ActivityProjectCommonConfigEntity manageServiceCommonConfig = activityProjectManageService.getCommonConfigByCode(improveInformationRequest.getProjectCode());
            if (Objects.isNull(manageServiceCommonConfig) || Objects.isNull(manageServiceCommonConfig.getPatientNameType()) || Objects.equals(0, manageServiceCommonConfig.getPatientNameType())) {
                patientEntity.setName(improveInformationRequest.getName());
            } else {
                // 填写的是姓氏,需要再 name 后拼接女士/先生
                String callStr = Objects.equals(improveInformationRequest.getGender(), 0) ? "女士" : "先生";
                patientEntity.setName(improveInformationRequest.getName() + callStr);
            }
        } else {
            patientEntity.setName(improveInformationRequest.getName());
        }
        patientEntity.setFullNamePinyin(PinyinUtil.getPinyin(improveInformationRequest.getName()).replaceAll(" ", ""));
        patientEntity.setFirstNamePinyin(PinyinUtil.getFirstLetter(improveInformationRequest.getName(), "").toUpperCase());
        patientEntity.setGender(improveInformationRequest.getGender());
        patientEntity.setBirthday(improveInformationRequest.getBirthday());
        patientEntity.setInformationStatus(YesNoEnum.YES.getValue());
        int age = DateUtil.ageOfNow(improveInformationRequest.getBirthday());
        patientEntity.setAge(age);
        patientEntity.setChangedAt(new Date());
    }

    public void fillInformationNoBirthday(ImproveInformationRequest improveInformationRequest, PatientEntity patientEntity) {
        patientEntity.setChangedAt(new Date());
        patientEntity.setName(improveInformationRequest.getName());
        patientEntity.setFullNamePinyin(PinyinUtil.getPinyin(improveInformationRequest.getName()).replaceAll(" ", ""));
        patientEntity.setFirstNamePinyin(PinyinUtil.getFirstLetter(improveInformationRequest.getName(), "").toUpperCase());
        patientEntity.setGender(improveInformationRequest.getGender());
        if (improveInformationRequest.getBirthday() != null) {
            patientEntity.setBirthday(improveInformationRequest.getBirthday());
        }
        patientEntity.setInformationStatus(YesNoEnum.YES.getValue());
        patientEntity.setAge(improveInformationRequest.getAge());
        patientEntity.setChangedAt(new Date());
        if (StrUtil.isNotEmpty(improveInformationRequest.getIdCard())) {
            patientEntity.setIdCard(improveInformationRequest.getIdCard());
        }
    }

    @Override
    public Result<List<PatientVO>> selectByUcUserIds(List<Long> ucUserId) {
        if (CollUtil.isEmpty(ucUserId)) {
            return Result.success();
        }

        // 根据用户中心ID查询患者信息，如果有两个患者默认取桐庐患者信息
        List<PatientEntity> patientEntityList = getBaseMapper().selectByUcUserIds(ucUserId);
        Map<Long, PatientEntity> map = patientEntityList.stream().collect(Collectors.toMap(PatientEntity::getUcUserId
                , x -> x, (v1, v2) -> AgencyEnum.isTongLu(v1.getAgencyId()) ? v1 : v2));


        Map<Integer, String> agencyMap = cmsRecordAgencyService.list().stream().collect(Collectors.toMap(CmsRecordAgencyEntity::getId
                , CmsRecordAgencyEntity::getName, (v1, v2) -> v1));

        return Result.success(map.values().stream().map(x -> {
            PatientVO patientVO = BeanUtil.toBean(x, PatientVO.class);
            patientVO.setHospital(agencyMap.getOrDefault(patientVO.getAgencyId(), CharSequenceUtil.EMPTY));
            return patientVO;
        }).collect(Collectors.toList()));
    }


    /**
     * 通过patientId获取用户中心的患者用户id
     */
    @Override
    public Long getUcPatientIdByPatientId(Long patientId) {
        PatientEntity patientEntity = this.getById(patientId);
        return patientEntity == null ? null : patientEntity.getUcUserId();
    }

    @Override
    public List<Long> getPatientIdsByUcPatientIdAndAgencyId(Long ucPatientId, Integer agencyId) {
        QueryWrapper<PatientEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .eq(PatientEntity::getUcUserId, ucPatientId)
                .select(PatientEntity::getId);
        if (Objects.nonNull(agencyId)) {
            wrapper.lambda().eq(PatientEntity::getAgencyId, agencyId);
        }
        wrapper.orderByDesc("id");
        List<PatientEntity> patientEntities = baseMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(patientEntities)) {
            return Collections.emptyList();
        }
        return patientEntities.stream().map(PatientEntity::getId).collect(Collectors.toList());
    }

    @Override
    public List<SimplePatientVO> getPatientsByUcPatientId(Long ucPatientId) {
        QueryWrapper<PatientEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .eq(PatientEntity::getUcUserId, ucPatientId)
                .select(PatientEntity::getId, PatientEntity::getAgencyId, PatientEntity::getName, PatientEntity::getNickName, PatientEntity::getPhone);
        wrapper.orderByDesc("id");
        List<PatientEntity> patientEntities = baseMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(patientEntities)) {
            return Collections.emptyList();
        }

        return simplePatientMapper.mapList(patientEntities);
    }

    @Override
    public List<PatientEntity> selectByUcUserId(Long ucUserId) {
        return getBaseMapper().selectByUcUserId(ucUserId);
    }

    @Override
    public Map<Long, Long> getPatientIdAndUcPatientIdMap() {
        QueryWrapper<PatientEntity> wrapper = Wrappers.query();
        wrapper.lambda()
                .gt(PatientEntity::getUcUserId, GlobalConstant.DEFAULT)
                .select(PatientEntity::getId, PatientEntity::getUcUserId);
        List<PatientEntity> list = this.list(wrapper);

        return list.stream().collect(Collectors.toMap(PatientEntity::getId, PatientEntity::getUcUserId));
    }

    @Override
    public Result<List<PatientVO>> selectByPatientIds(List<Long> patientIds) {
        if (CollUtil.isEmpty(patientIds)) {
            return Result.success();
        }
        List<PatientEntity> patientEntityList = getBaseMapper().selectByPatientIds(patientIds);
        return Result.success(patientEntityList.stream().map(x -> BeanUtil.toBean(x, PatientVO.class)).collect(Collectors.toList()));
    }

    @Override
    public Result<List<PatientIdVO>> selectUcPatientIdsByPatientIds(List<Long> patientIds) {
        if (CollUtil.isEmpty(patientIds)) {
            return Result.success();
        }
        LambdaQueryWrapper<PatientEntity> wrapper = Wrappers.<PatientEntity>lambdaQuery()
                .in(PatientEntity::getId, patientIds)
                .select(PatientEntity::getId, PatientEntity::getUcUserId, PatientEntity::getAgencyId);
        List<PatientEntity> patientEntityList = this.list(wrapper);
        if (CollUtil.isEmpty(patientEntityList)) {
            return Result.success();
        }
        List<PatientIdVO> result = patientEntityList.stream().map(patientEntity -> {
            PatientIdVO patientIdVO = new PatientIdVO();
            patientIdVO.setPatientId(patientEntity.getId());
            patientIdVO.setUcPatientId(patientEntity.getUcUserId());
            patientIdVO.setAgencyId(patientEntity.getAgencyId());
            return patientIdVO;
        }).collect(Collectors.toList());
        return Result.success(result);
    }

    @Override
    public void resetUcUserData() {
        baseMapper.resetUcUserData();
    }

    @Override
    public void updateUcUserIdByUcUser() {
//        baseMapper.updateUcUserIdByUcUserMobile();
        baseMapper.updateUcUserIdByUcUserUnionId();
    }

    @Override
    public Map<String, Long> getWxUnionIdAndUcUserIdMap() {
        List<PatientEntity> wxUnionIdAndUcUserIdList = baseMapper.getWxUnionIdAndUcUserId();
        if (CollectionUtils.isEmpty(wxUnionIdAndUcUserIdList)) {
            return null;
        }
        return wxUnionIdAndUcUserIdList.stream().collect(Collectors.toMap(PatientEntity::getWxUnionId, PatientEntity::getUcUserId, (t1, t2) -> t1));
    }

    @Override
    public Long getPatientId(Long ucPatientId, Long doctorUcId) {
        // 查询结果，
        List<PatientEntity> list = this.list(Wrappers.<PatientEntity>lambdaQuery().eq(PatientEntity::getUcUserId, ucPatientId)
                .select(PatientEntity::getId, PatientEntity::getAgencyId));
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        // 如果查出有2个值，取桐庐的
        // 2.2.0 改完优先按医患绑定关系处理
        if (list.size() > 1) {
            if (doctorUcId != null) {
                // 当为医生查询时
                List<PatientPersonalDoctor> personalDoctors = patientPersonalDoctorService
                        .list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                                .eq(PatientPersonalDoctor::getUcDoctorId, doctorUcId)
                                .eq(PatientPersonalDoctor::getUcPatientId, ucPatientId));
                // 不为空  并且只有一个的绑定关系的时候 并且patientId能对上 取绑定关系的id
                if (!CollectionUtils.isEmpty(personalDoctors) && personalDoctors.size() == 1) {
                    Long patientId = personalDoctors.get(0).getPatientId();
                    if (list.stream().anyMatch(i -> i.getId().equals(patientId))) {
                        return patientId;
                    }
                }
            }

            Optional<PatientEntity> first = list.stream().filter(i -> i.getAgencyId().equals(AgencyEnum.TONGLU.getCode())).findFirst();
            if (first.isPresent()) {
                return first.get().getId();
            }
        }
        return list.get(0).getId();
    }

    @Override
    public Result<PatientVO> selectOneByUcUserId(Long ucUserId) {
        PatientEntity patientEntity = getBaseMapper().selectOneByUcUserId(ucUserId);
        PatientVO patientVO = BeanUtil.toBean(patientEntity, PatientVO.class);
        patientVO.setCard(patientEntity.getCard());
        return Result.success(patientVO);
    }

    @Override
    public Result<PatientIdCardVO> selectByUcUserIdUnEncrypt(Long ucUserId) {
        PatientEntity patientEntity = getBaseMapper().selectOneByUcUserId(ucUserId);
        return Result.success(BeanUtil.toBean(patientEntity, PatientIdCardVO.class));
    }

    @Override
    public Boolean isImprovedInformation(Long ucUserId) {
        PatientEntity patientEntity = getPatientEntity(ucUserId);
        if (null == patientEntity) {
            return Boolean.FALSE;
        }

        if (YesNoEnum.isYes(patientEntity.getStatus())) {
            return Boolean.TRUE;
        }

        return YesNoEnum.isYes(patientEntity.getInformationStatus());
    }

    @Override
    public void readFollowPage() {
        PatientEntity patientEntity = getBaseMapper().selectOneByUcUserId(UserUtil.getUserId());
        patientEntity.setReadFollowPage(YesNoEnum.YES.getValue());
        this.updateById(patientEntity);
    }

    @Override
    public Result<List<PatientVO>> selectByUnionIds(List<String> unionIdList) {
        if (CollUtil.isEmpty(unionIdList)) {
            return Result.success();
        }

        List<PatientEntity> patientEntityList = getBaseMapper().selectByUnionIds(unionIdList);
        return Result.success(patientEntityList.stream().map(x -> BeanUtil.toBean(x, PatientVO.class)).collect(Collectors.toList()));
    }

    @Override
    public Result<List<PatientVO>> selectPatientUnBindingDoctorByDate(LocalDateTime createTime) {
        if (Objects.isNull(createTime)) {
            return Result.success();
        }
        Date startDate = DateUtils.getLocalDateDayStartConvertToDate(createTime.toLocalDate());
        Date endDate = DateUtils.getLocalDateDayEndConvertToDate(createTime.toLocalDate());
        List<PatientEntity> unBindingPatientList = patientDao.selectPatientUnBindingDoctorByDate(startDate, endDate);
        if (CollectionUtils.isEmpty(unBindingPatientList)) {
            return Result.success();
        }
        return Result.success(unBindingPatientList.stream().map(x -> BeanUtil.toBean(x, PatientVO.class)).collect(Collectors.toList()));
    }

    @Override
    public Result<List<CureConsultPatientDateVO>> selectConsultUnRecommend(LocalDateTime createTime) {
        if (Objects.isNull(createTime)) {
            return Result.success();
        }
        Date startDate = DateUtils.getLocalDateDayStartConvertToDate(createTime.toLocalDate());
        Date endDate = DateUtils.getLocalDateDayEndConvertToDate(createTime.toLocalDate());
        List<CureConsultPatientDateVO> cureConsultPatientList = patientDao.selectConsultUnRecommend(startDate,endDate);
        //查询健康辅助方
        List<CureConsultPatientDateVO> cureConsultPatienthealthList = patientDao.selectConsultUnhealthPrescrip(startDate, endDate);
        //获取共同存在的数据
        List<CureConsultPatientDateVO> intersection = cureConsultPatientList.stream()
                .filter(recom -> cureConsultPatienthealthList.stream()
                        .anyMatch(health -> health.getUcDoctorId().equals(recom.getUcDoctorId())
                                        && health.getUcPatientId().equals(recom.getUcPatientId())
                                        && health.getId().equals(recom.getId())))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(intersection)){
            return Result.success();
        }
        return Result.success(intersection.stream().map(x -> BeanUtil.toBean(x, CureConsultPatientDateVO.class)).collect(Collectors.toList()));
    }

    @Override
    public PatientVO selectPatientById(Long id) {
        return getBaseMapper().selectPatientById(id);
    }

    @Override
    public Result patientRealVerified(PatientBaseParam baseParam) {
        //参数校验
        Long userId = baseParam.getUcUserId();
        if (StringUtils.isEmpty(baseParam.getIdCard()) || StringUtils.isEmpty(baseParam.getName())
                || Objects.isNull(userId)) {
            log.error("saveBaseInfo Error ; patient name is empty : patientId {}", userId);
            return Result.failed(PatientErrorCodeEnum.VERIFIED_PARAM_ERROR);
        }
        PatientEntity patientEntity = getPatientEntity(userId);
        if (patientEntity == null) {
            log.error("患者不存在, userId:{}", userId);
            return Result.failed(PatientErrorCodeEnum.PATIENT_NOT_EXIT);
        }
        if (patientEntity.getAccountStatus() != 0) {
            log.error("患者账号被禁用, userId:{}", userId);
            return Result.failed(PatientErrorCodeEnum.PATIENT_ACCOUNT_DISABLE);
        }

        // 处理就诊人  列表 此处需要校验就诊人状态
        if (!patientProfileHandler.checkAndSetPatientProfileCommonVO(userId, baseParam)) {
            return Result.failed(PatientErrorCodeEnum.PATIENT_NOT_EXIT);
        }

        String idCard = baseParam.getIdCard();
        // 末尾为*的替换成X
        if (idCard.length() == 18 && idCard.toUpperCase().endsWith("*")) {
            idCard = idCard.substring(0, 17) + "X";
        }
        // 合法校验
        if (!IdCardUtils.validateCard(idCard)) {
            log.error("身份证不合法");
            return Result.failed(PatientErrorCodeEnum.ID_CARD_ERROR);
        }
        //校验姓名合法
        if (StringUtils.isNotBlank(baseParam.getName()) && !valRealName(baseParam.getName())) {
            log.error("姓名不合法");
            return Result.failed(PatientErrorCodeEnum.NAME_ERROR);
        }
        idCard = idCard.toUpperCase();
        Result result = huaweiCloudApi.idCardVerification(userId, idCard, baseParam.getName());
        //认证成功更新用户信息
        updateUserInfo(baseParam, userId, patientEntity, result);
        return result;
    }

    @Override
    public Result<PatientActivityInfoVO> getPatientActivityInfo(Long ucUserId) {
        PatientActivityInfoVO vo = new PatientActivityInfoVO();
        vo.setUcPatientId(ucUserId);
        vo.setShowFindDoctor(Boolean.FALSE);
        vo.setShowScaleBanner(Boolean.FALSE);

        ActivityJoinRequest request = new ActivityJoinRequest();
        request.setUcUserId(ucUserId);
        request.setUserType(AccountTypeEnum.PATIENT.getValue());
        List<ActivityJoinResponse> joinResponses = activityProjectPatientDao.getJoinProjectDoctorOrPatient(request);
        if (CollUtil.isEmpty(joinResponses)) {
            return Result.success(vo);
        }
        ActivityJoinResponse joinResponse = getOrderJoinProjectByCodeList(joinResponses);
        if (Objects.isNull(joinResponse) || StringUtils.isBlank(joinResponse.getProjectCode())){
            return Result.success(vo);
        }
        vo.setProjectCode(joinResponse.getProjectCode());
        ActivityEnum activityEnum = ActivityEnum.getByCode(joinResponse.getProjectCode());
        switch (activityEnum) {
            // 更年期项目
            case CLIMACTERIC:
                climactericProject(ucUserId, vo, activityEnum.getCode());
                break;
            // 默认走老逻辑
            default:
                workWomenProject(ucUserId,vo);
        }

        return Result.success(vo);
    }

    @Override
    public Result<ActivityManageInfoResponse> getWomenProjectJoinInfo() {
        Long ucUserId = UserUtil.getUserId();
        ActivityJoinRequest request = new ActivityJoinRequest();
        request.setUcUserId(ucUserId);
        request.setUserType(AccountTypeEnum.PATIENT.getValue());
        request.setProjectCodes(firstBannerWomenJoinList);

        List<ActivityJoinResponse> joinResponses = activityProjectPatientDao.getJoinProjectDoctorOrPatient(request);
        if (CollUtil.isEmpty(joinResponses)) {
            return Result.success();
        }

        // 优先找 触达，如果没有，就取第一条
        ActivityJoinResponse target = joinResponses.stream()
                .filter(r -> ActivityEnum.WORKING_WOMEN_REACH.getCode().equals(r.getProjectCode()))
                .findFirst()
                .orElse(joinResponses.get(0));

        // 封装返回结果
        ActivityManageInfoResponse response = new ActivityManageInfoResponse();
        BeanUtil.copyProperties(target, response);

        return Result.success(response);
    }



    private void workWomenProject(Long ucUserId, PatientActivityInfoVO vo) {
        //更年期项目，兼容职业女性
        vo.setShowScaleBanner(Boolean.TRUE);
        List<PatientActivityInfoVO.ActivityInfo> participateInActivityInfos = new ArrayList<>();
        List<ActivityManageInfoResponse> activityInfos = activityProjectPatientService.findPatientActivityProjectList(ucUserId);

        activityInfos.stream().filter(a -> activityProperties.getDefaultShowDoctorList().contains(a.getProjectId())).findFirst().ifPresent(activityManageResp -> {
            if (NumberUtil.isGreater(NumberUtil.toBigDecimal(activityManageResp.getScaleNotFilledNum()), BigDecimal.ZERO)) {
                PatientActivityInfoVO.ActivityInfo activityInfo = PatientActivityInfoVO.ActivityInfo.builder().orgId(activityManageResp.getOrgId()).projectId(activityManageResp.getProjectId())
                        .tip(SurveyConstant.PARTICIPATE_IN_PROFESSIONAL_WOMEN_INVESTIGATE_TIP).build();

                if (activityProperties.getDefaultShowProjectList().contains(activityInfo.getProjectId())){
                    participateInActivityInfos.add(activityInfo);
                }
            }
            Integer patientBindDoctorCount = patientPersonalDoctorDao.getPatientBindDoctorCount(ucUserId);
            // 如果已绑定医生，直接返回
            if (patientBindDoctorCount > 0) {
                return;
            }
            // 判断是否没有导诊群
            PatientGroupChatIdDTO patientGroupChatIdDTO = imRemotePlus.getPatientGroupChatIdByGroupType(
                    ucUserId, null, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
            boolean hasNoGuideGroup = patientGroupChatIdDTO == null || patientGroupChatIdDTO.getGuideConsultGroupId() == null;

            if (!hasNoGuideGroup) {
                return;
            }
            Integer projectStatus = activityManageResp.getProjectStatus();
            // 进行中 && 已填写量表
            if (ObjectUtil.equals(projectStatus, ActivityProjectStatusEnum.IN_PROGRESS.getValue())
                    && NumberUtil.isLessOrEqual(
                    NumberUtil.toBigDecimal(activityManageResp.getScaleNotFilledNum()), BigDecimal.ZERO)) {
                vo.setShowFindDoctor(Boolean.TRUE);
                return;
            }
            // 已结束
            if (ObjectUtil.equals(projectStatus, ActivityProjectStatusEnum.ENDED.getValue())) {
                vo.setShowFindDoctor(Boolean.TRUE);
            }
        });
        vo.setParticipateInActivityInfos(participateInActivityInfos);
    }
    public void findPatientActivityProjectClimactericList(Long userId,PatientActivityInfoVO vo) {
        log.info("查询患者参与项目列表 userId:{}", userId);
        List<PatientActivityInfoVO.ActivityInfo> participateInActivityInfos = new ArrayList<>();
        List<ActivityManageInfoResponse> activityInfos = activityProjectPatientDao.findPatientActivityProjectList(userId);
        activityInfos.stream().filter(a -> ObjectUtil.equals(activityProperties.getClimactericProjectId(), a.getProjectId())).findFirst().ifPresent(activityManageResp -> {
            if (ObjectUtil.notEqual(activityManageResp.getProjectStatus(), ActivityProjectStatusEnum.IN_PROGRESS.getValue())) {
                return;
            }
            ClimactericScaleBannerRequest request = new ClimactericScaleBannerRequest();
            List<SimplePatientVO> patientList = patientService.getPatientsByUcPatientId(userId);
            Long patientId = patientList != null && !patientList.isEmpty() ? patientList.get(0).getPatientId() : null;
            request.setPatientId(patientId);
            request.setProjectId(activityManageResp.getProjectId());
            request.setOrgId(activityManageResp.getOrgId());
            List<ActivityRecordResponse> scaleRecordInfo = activityProjectRecordService.getScaleIdList(request);
          //  int notFilledCount = CollectionUtil.isEmpty(scaleRecordInfo) ? 0 : (int) scaleRecordInfo.stream().filter(info -> ObjectUtil.equals(info.getScaleStatus(), 0)).count();
            boolean allScaleStatusIsZero = CollectionUtil.isNotEmpty(scaleRecordInfo) && scaleRecordInfo.stream().allMatch(info -> ObjectUtil.equals(info.getScaleStatus(), 0));
            PatientActivityInfoVO.ActivityInfo activityInfo = PatientActivityInfoVO.ActivityInfo.builder().orgId(activityManageResp.getOrgId()).projectId(activityManageResp.getProjectId()).tip(SurveyConstant.PARTICIPATE_IN_Climacteric_INVESTIGATE_TIP).build();
            participateInActivityInfos.add(activityInfo);
            vo.setParticipateInActivityInfos(participateInActivityInfos);

            if (CollectionUtil.isEmpty(scaleRecordInfo)) {
                vo.setShowScaleBanner(Boolean.TRUE);
                return;
            }

            //判断是否过期
            Date createAt=scaleRecordInfo.get(0).getCreatedAt();
            Date sevenDaysAgo = DateUtil.offsetSecond(new Date(), -scaleBannerExpireTime);
            //是否量表都没填并且还没有过期
            if (allScaleStatusIsZero && sevenDaysAgo.before(createAt)) {
                vo.setShowScaleBanner(Boolean.TRUE);
            }
        });
    }
    private void climactericProject(Long ucUserId, PatientActivityInfoVO vo,String projectCode) {
        Integer patientBindDoctorCount = patientPersonalDoctorDao.getPatientBindDoctorCount(ucUserId);
        findPatientActivityProjectClimactericList(ucUserId,vo);
        // 如果已绑定医生，直接返回
        if (patientBindDoctorCount > 0) {
            return;
        }
        // 判断是否没有导诊群
        PatientGroupChatIdDTO patientGroupChatIdDTO = imRemotePlus.getPatientGroupChatIdByGroupType(
                ucUserId, null, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
        boolean hasNoGuideGroup = patientGroupChatIdDTO == null || patientGroupChatIdDTO.getGuideConsultGroupId() == null;

        if (!hasNoGuideGroup) {
            return;
        }
        ActivityManageInfoResponse byCode = activityProjectManageService.getByCode(projectCode);
        ProjectPatientInfoEntity lastInfo = projectPatientInfoService.getLastInfo(ucUserId, byCode.getProjectId());
        // 未结束
        if (ObjectUtil.equals(byCode.getProjectStatus(), ActivityProjectStatusEnum.IN_PROGRESS.getValue()) && Objects.isNull(lastInfo)) {
            vo.setShowFindDoctor(Boolean.TRUE);
        }

    }

    @Override
    public List<PatientVO> selectUcUserIdByLikeNameAndUcId(NameAndUcIdListResponse response) {
        if (Objects.isNull(response) || Objects.isNull(response.getName()) || cn.strong.common.utils.CollectionUtils.isEmpty(response.getUcIdList())) {
            return new ArrayList<>();
        }
        List<PatientEntity> patientEntities = patientDao.selectUcUserIdByLikeNameAndUcId(response.getName(), response.getUcIdList());
        return BeanUtil.copyToList(patientEntities, PatientVO.class);
    }

    @Override
    public FindDoctorTitleVO getFindDoctorBanner() {
        Long userId = UserUtil.getUserId();
        FindDoctorTitleVO vo = new FindDoctorTitleVO();
        vo.setTitleIsShow(false);
        DoctorTeamPatientInfoListRequest request = new DoctorTeamPatientInfoListRequest();
        request.setUcPatientId(userId);

        List<ActivityProjectManageEntity> projectList = activityProjectManageService.getByCodeList(findDoctorBannerList);
        if (CollectionUtils.isEmpty(projectList)){
            return vo;
        }

        List<Long> projectIds = projectList.stream().map(ActivityProjectManageEntity::getId).distinct().collect(Collectors.toList());
        Map<Long, ActivityProjectManageEntity> projectMap = projectList.stream().collect(Collectors.toMap(ActivityProjectManageEntity::getId, t -> t, (v1, v2) -> v1));
        List<ProjectPatientInfoEntity> infoVOs = projectPatientInfoService.getLastInfoByProjectList(userId, projectIds);
        //按项目优先级获取
        ProjectPatientInfoEntity infoVO = getOrderProjectByCodeList(infoVOs);
        // 为咨询或者绑定医生个人
        if (Objects.isNull(infoVO) || AccountTypeEnum.DOCTOR.getValue().equals(infoVO.getBindType())) {
            return vo;
        }
        List<DoctorTeamDetailResponse> doctorTeamDetailResponses = doctorRemotePlus.listTeamInfos(Lists.newArrayList(infoVO.getBindDoctorTeamId()));
        if (CollUtil.isEmpty(doctorTeamDetailResponses)) {
            return vo;
        }
        DoctorTeamDetailResponse doctorTeamDetailResponse = doctorTeamDetailResponses.get(0);
        if (ActivityBindStatusEnum.NOT_CONSULTED.getValue().equals(infoVO.getBindStatus())) {
            // 患者池失效 && 未绑定医生 显示横幅并且显示找医生按钮
            vo.setTitleIsShow(true);
            vo.setDoctorTeamPhoto(doctorTeamDetailResponse.getHeadImage());
            vo.setName(doctorTeamDetailResponse.getTeamLeaderName());
            vo.setFindDoctorIsShow(true);
        } else if (ActivityBindStatusEnum.BINDING_IN_PROGRESS.getValue().equals(infoVO.getBindStatus())) {
            // 患者池未失效 显示横幅
            vo.setTitleIsShow(true);
            vo.setDoctorTeamPhoto(doctorTeamDetailResponse.getHeadImage());
            vo.setName(doctorTeamDetailResponse.getTeamLeaderName());
            vo.setFindDoctorIsShow(false);
        }
        ActivityProjectManageEntity activityProjectManageEntity = projectMap.get(infoVO.getProjectId());
        if (Objects.nonNull(activityProjectManageEntity)){
            vo.setProjectCode(activityProjectManageEntity.getProjectCode());
        }

        return vo;
    }

    @Override
    public PatientVO selectPatientInfoById(Long id) {
        if (Objects.isNull(id)) {
            return new PatientVO();
        }
        PatientEntity patientEntity = this.getBaseMapper().selectById(id);
        if (Objects.isNull(patientEntity)) {
            return new PatientVO();
        }
        PatientVO patientVO = new PatientVO();
        if (Objects.nonNull(patientEntity.getStatus()) && PatientConstant.REAL_STATUS_SUCCESS == patientEntity.getStatus()) {
            // 根据身份证获取出生日期，性别，年龄
            getBirthAndGender(patientEntity);
        }
        BeanUtils.copyProperties(patientEntity, patientVO);
        if (StringUtils.isEmpty(patientEntity.getName())) {
            StringBuilder strName = new StringBuilder("用户");
            strName.append(StrPool.C_UNDERLINE).append(patientEntity.getUcUserId());
            String name = StringUtils.isNotEmpty(patientEntity.getNickName()) ? patientVO.getNickName() : strName.toString();
            patientVO.setName(name);
        }
        return patientVO;
    }

    @Override
    public Result<Void> saveLastUseDoctor(LastUseDoctorRequest request) {
        if (Objects.isNull(request.getPatientId()) || Objects.isNull(request.getUcDoctorId())) {
            return Result.success();
        }
        PatientEntity patientEntity = baseMapper.selectById(request.getPatientId());
        if (Objects.isNull(patientEntity)) {
            return Result.success();
        }
        DoctorEntity doctorEntity = doctorService.getDoctorByUcUserId(request.getUcDoctorId());
        if (Objects.isNull(doctorEntity)) {
            log.warn("医生不存在，ucDoctorId:{}", request.getUcDoctorId());
            return Result.success();
        }
        PatientEntity po = new PatientEntity();
        po.setId(patientEntity.getId());
        po.setLastUseDoctor(request.getUcDoctorId());
        baseMapper.updateById(po);
        return Result.success();
    }

    @Override
    public Result<DoctorStudioVO> getDoctorWork() {
        Long userId = UserUtil.getUserId();
        // 获取最近一次切换的医生工作室
        PatientEntity patientEntity = getBaseMapper().selectOneByUcUserId(userId);
        ScanQrPayloadResponse scanQrPayloadResponse = new ScanQrPayloadResponse();
        if (Objects.nonNull(patientEntity.getLastUseDoctor()) && patientEntity.getLastUseDoctor() != 0) {
            scanQrPayloadResponse = userInformationCommonService.getDoctorInformationByDoctorId(null, patientEntity.getLastUseDoctor());
            return Result.success(buildDoctorStudioVO(scanQrPayloadResponse));
        }
        // 问诊过>消息过>绑定时间
        Long ucDoctorId = userInformationCommonService.getDoctorInformationByPatientId(userId);
        if (Objects.isNull(ucDoctorId)) {
            return Result.success();
        }
        patientService.saveLastUseDoctor(new LastUseDoctorRequest(patientEntity.getId(), ucDoctorId));
        scanQrPayloadResponse = userInformationCommonService.getDoctorInformationByDoctorId(null, ucDoctorId);
        return Result.success(buildDoctorStudioVO(scanQrPayloadResponse));
    }

    @Override
    public Result<SkipFlagInfoVO> getSkipInfo(Long projectId) {
        Long ucPatientId = UserUtil.getUserId();
        log.info("查询跳转标识 getSkipInfo projectId:{}, ucPatientId={}", projectId, ucPatientId);
        SkipFlagInfoVO skipFlagInfoVO = activityProjectRecordService.commonHandleSkipByBindInfo(projectId, ucPatientId);
         return Result.success(skipFlagInfoVO);

//        // 初始化 结果
//        SkipFlagInfoVO vo = new SkipFlagInfoVO();
//        vo.setProjectId(projectId);
//        vo.setSkipFlag(0);
//
//        try {
//            if (UcUserSourceEnum.getProjectIdSourceMap(projectId) == null) {
////            if (projectSourceMap.get(projectId) == null) {
//                return Result.success(vo);
//            }
//
//            // 查询当前工作室医生信息
//            DoctorStudioVO data = getDoctorWork().getData();
//            log.info("查询当前工作室医生信息, data:{}", data);
//            if (Objects.isNull(data)) {
//                return Result.success(vo);
//            }
//
//            vo.setUcDoctorId(data.getDoctorUserId());
//            vo.setDoctorName(data.getName());
//
//            // 查询项目信息  判断是否更年期医生  如果不是(未查询到结果)  则跳转到列表
//            ActivityProjectManageEntity project = activityProjectManageService.getById(projectId);
//            ActivityJoinRequest activityJoinRequest = new ActivityJoinRequest();
//            activityJoinRequest.setUserType(AccountTypeEnum.DOCTOR.getValue());
//            activityJoinRequest.setUcUserId(data.getDoctorUserId());
//            activityJoinRequest.setProjectCode(project.getProjectCode());
//            Result<List<ActivityJoinResponse>> listResult = activityProjectPatientService.joinProjectDoctorAndPatientInfo(activityJoinRequest);
//            log.info("查询医生是否加入项目, projectCode:{}, ucDoctorId:{}, result:{}", project.getProjectCode(), data.getDoctorUserId(), listResult);
//            if (Objects.isNull(listResult) || !listResult.isSuccess() || CollectionUtil.isEmpty(listResult.getData()) || Objects.isNull(listResult.getData().get(0))) {
//                // 未查询到结果  跳转项目列表
//                log.info("医生未加入项目  跳转项目列表 ucDoctorId={}, ucPatientId={}", data.getDoctorUserId(), ucPatientId);
//                return Result.success(vo);
//            }
//
//            // 查询最新一条
//            JumpProjectOrDoctorInfo jumpProjectOrDoctorInfo = ucScanRecordService.JumpProjectOrDoctorInfo(data.getDoctorUserId(), UcUserSourceEnum.getProjectIdSourceMap(projectId));
//            log.info("医生加入了项目, 开始查询最新扫码记录 ucDoctorId={}, ucPatientId={}, projectId={}, jumpProjectOrDoctorInfo={}", data.getDoctorUserId(), ucPatientId, projectId, jumpProjectOrDoctorInfo);
//            vo.setSkipFlag(jumpProjectOrDoctorInfo.getJumpProjectFlag());
//            if (jumpProjectOrDoctorInfo.getJumpProjectFlag() == 1) {
//                log.info("跳转三方群, 查询补充群聊信息 ucDoctorId={}, ucPatientId={}", data.getDoctorUserId(), ucPatientId);
//                // 如果是跳转三方群 则需要查询群聊信息
//                CommonResponse<String> groupIdResult = imServiceApi.getGroupIdByOwnerAndPatientId(data.getDoctorUserId(), ucPatientId);
//                String groupId = Optional.ofNullable(groupIdResult).map(CommonResponse::getData).orElseThrow(() -> new BusinessException("获取群id失败"));
//                vo.setGroupId(groupId);
//                vo.setSkipFlag(1);
//            } else {
//                // 查询是否有绑定中的医生
//                List<ProjectPatientInfoEntity> bindingInfo = projectPatientInfoService.listBindingInfo(ucPatientId, projectId);
//                log.info("查询是否有绑定中的医生  跳转列表或者首页, ucDoctorId={}, ucPatientId={}, bindingInfo={}", data.getDoctorUserId(), ucPatientId, bindingInfo);
//                if (CollectionUtil.isNotEmpty(bindingInfo)) {
//                    vo.setSkipFlag(2);
//                }
//
//            }
//        } catch (Exception e) {
//            log.error("getSkipInfo 查询处理失败",  e);
//            return Result.success(vo);
//        }

//        return Result.success(vo);
    }

    private DoctorStudioVO buildDoctorStudioVO(ScanQrPayloadResponse scanQrPayloadResponse) {
        if (Objects.isNull(scanQrPayloadResponse)) {
            return null;
        }
        DoctorStudioVO doctorStudioVO = new DoctorStudioVO();
        doctorStudioVO.setDoctorUserId(scanQrPayloadResponse.getUcUserId());
        doctorStudioVO.setName(scanQrPayloadResponse.getName());
        doctorStudioVO.setHospital(scanQrPayloadResponse.getHospitalName());
        doctorStudioVO.setPhoto(scanQrPayloadResponse.getHeadUrl());
        doctorStudioVO.setTitle(scanQrPayloadResponse.getAcademicTitle());
        doctorStudioVO.setDepartment(scanQrPayloadResponse.getDepartmentName());
        doctorStudioVO.setHospitalDisplayType(scanQrPayloadResponse.getHospitalDisplayType());
        doctorStudioVO.setAgencyName(scanQrPayloadResponse.getAgencyName());
        doctorStudioVO.setDoctorId(scanQrPayloadResponse.getId());
        doctorStudioVO.setAgencyId(scanQrPayloadResponse.getAgencyId());
        return doctorStudioVO;
    }

    private void updateUserInfo(PatientBaseParam baseParam, Long userId, PatientEntity patientEntity, Result result) {
        if (Result.success().getCode().equals(result.getCode())) {
            if (baseParam.getPatientProfileCommonVO() != null) {
                // 处理更新就诊人信息  实名认证后同步就诊人信息
                patientRemotePlus.synPatientToProfileSelf(new PatientProfileCommonDTO().setUcPatientId(userId)
                        .setPatientProfileId(baseParam.getPatientProfileCommonVO().getPatientProfileId())
                        .setIdCard(baseParam.getIdCard()).setPatientProfileName(baseParam.getName())
                        .setAge(this.getAgeByIdCard(baseParam.getIdCard())).setGender(this.getGenderByIdCard(baseParam.getIdCard())));
                return;
            }

            // 处理更新患者信息  以及 同步就诊人信息
            patientEntity.setIdCard(baseParam.getIdCard());
            patientEntity.setName(baseParam.getName());
            patientEntity.setFullNamePinyin(PinyinUtil.getPinyin(baseParam.getName()).replaceAll(" ", ""));
            patientEntity.setFirstNamePinyin(PinyinUtil.getFirstLetter(baseParam.getName(), "").toUpperCase());
            // 身份证号、手机号都有值则认证通过
            patientEntity.setStatus(PatientConstant.REAL_STATUS_SUCCESS);
            patientEntity.setInformationStatus(YesNoEnum.YES.getValue());
            //根据证件号获取出生日期，性别，年龄
            this.getBirthAndGender(patientEntity);
            patientEntity.setChangedAt(new Date());
            patientDao.updateById(patientEntity);

            //更新用户中心表
            UcUserEntity ucUserEntity = UcUserEntity.builder()
                    .id(userId)
                    .idCard(baseParam.getIdCard())
                    .realName(patientEntity.getName())
                    .age(patientEntity.getAge())
                    .gender(PatientConstant.getUcGender(patientEntity.getGender())).build();
            ucUserDao.updateById(ucUserEntity);
            //调用im更新用户信息
            EmUserDTO emUserDTO = new EmUserDTO();
            emUserDTO.setUserId(userId);
            emUserDTO.setUsername(patientEntity.getName());
            log.info("调用im更新用户信息： userId：{}， name：{}", emUserDTO.getUserId(), emUserDTO.getUsername());
            CommonResponse commonResponse = imServiceApi.updateEmUser(emUserDTO);
            log.info("调用im更新用户信息 resultCode:{}, msg:{}", commonResponse.getCode(), commonResponse.getMsg());
            // 更新BD陪诊患者信息
            bdUpdatePatientInfo(userId, patientEntity.getName(), patientEntity.getAge(), patientEntity.getGender());
            // 完成【实名认证】患者待办
            patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.REAL_NAME_AUTHENTICATION.getValue(),
                    PatientBacklogOperationEnum.COMPLETE_REAL_NAME_AUTHENTICATION.getValue(), String.valueOf(userId));

            // 实名认证后同步就诊人信息
            patientRemotePlus.synPatientToProfileSelf(new PatientProfileCommonDTO().setUcPatientId(userId)
                    .setIdCard(baseParam.getIdCard()).setPatientProfileName(baseParam.getName())
                    .setAge(patientEntity.getAge()).setGender(patientEntity.getGender()));
            // patientRemotePlus.updatePatientProfile(new PatientProfileSaveOrUpdateMqMsg().setUcPatientId(userId));
        }
    }

    /**
     * 更新BD陪诊患者信息
     */
    private void bdUpdatePatientInfo(Long ucPatientId, String patientName, Integer patientAge, Integer patientGender) {
        BdPatientInfoMqMsg bdPatientInfoMqMsg = BdPatientInfoMqMsg.builder()
                .ucPatientId(ucPatientId)
                .patientName(patientName)
                .patientAge(patientAge)
                .patientGender(patientGender)
                .build();
        mqMessageHandler.sendMsg(bdPatientInfoTopic, null, bdPatientInfoMqMsg);
    }

    @Override
    public Result<PatientIdCardVO> selectByIdCardUnEncrypt(String idCard) {
        log.info("invoke selectByIdCardUnEncrypt() param:{}", idCard);
        if (StringUtils.isBlank(idCard)) {
            throw new BusinessException("参数不能为空");
        }
        PatientEntity patientEntity = getBaseMapper().selectOneByIdCard(idCard);
        return Result.success(BeanUtil.toBean(patientEntity, PatientIdCardVO.class));
    }

    @Override
    public Result<PatientVO> selectOneById(Long patientId) {
        PatientEntity patientEntity = getBaseMapper().selectOneById(patientId);
        return Result.success(BeanUtil.toBean(patientEntity, PatientVO.class));
    }

    @Override
    public List<Long> getUcPatientIdListByPatientIdAndName(Long patientId, String patientName) {
        final LambdaQueryWrapper<PatientEntity> queryWrapper = Wrappers.<PatientEntity>lambdaQuery()
                .eq(patientId != null, PatientEntity::getId, patientId)
                .and(x -> x.likeRight(CharSequenceUtil.isNotEmpty(patientName), PatientEntity::getName, patientName)
                        .or()
                        .likeRight(CharSequenceUtil.isNotEmpty(patientName), PatientEntity::getNickName, patientName))
                .select(PatientEntity::getUcUserId);
        List<PatientEntity> patientEntityList = this.baseMapper.selectList(queryWrapper);
        return patientEntityList.stream().map(PatientEntity::getUcUserId).collect(Collectors.toList());
    }

    /**
     * @param patient 患者信息
     * @description 根据证件号获取出生日期，性别
     **/
    private void getBirthAndGender(PatientEntity patient) {
        try {
            String birthStr = IdCardUtils.getBirthByIdCard(patient.getIdCard());
            Date birthday = DateUtils.parseStrToCustomPatternDate(birthStr, DateUtils.DAY_TIME_FORMAT);
            patient.setBirthday(birthday);
            String genderStr = IdCardUtils.getGenderByIdCard(patient.getIdCard());
            patient.setGender(PatientConstant.GENDER_MALE_M.equals(genderStr) ?
                    PatientConstant.GENDER_MALE : PatientConstant.GENDER_FEMALE);

            //根据生日获取年龄
            int age = DateUtil.ageOfNow(birthday);
            patient.setAge(age);
        } catch (Exception e) {
            log.error("根据证件号获取出生日期，性别异常，证件号：{}", patient.getIdCard(), e);
        }
    }

    private Integer getAgeByIdCard(String idCard) {
        try {
            //根据生日获取年龄
            String birthStr = IdCardUtils.getBirthByIdCard(idCard);
            return DateUtil.ageOfNow(birthStr);
        } catch (Exception e) {
            log.error("根据证件号获取年龄异常，证件号：{}", idCard, e);
            return null;
        }
    }

    private Integer getGenderByIdCard(String idCard) {
        try {
            //根据生日获取年龄
            String genderStr = IdCardUtils.getGenderByIdCard(idCard);
            return PatientConstant.GENDER_MALE_M.equals(genderStr) ?
                    PatientConstant.GENDER_MALE : PatientConstant.GENDER_FEMALE;
        } catch (Exception e) {
            log.error("根据证件号获取性别异常，证件号：{}", idCard, e);
            return null;
        }
    }

    /**
     * 验证真实姓名合法性[汉字，字母]
     **/
    private boolean valRealName(String name) {
        String regex = "^[\\u4E00-\\u9FA5A-Za-z•·]+$";
        return name.matches(regex);
    }


    private PatientEntity getPatientEntity(Long userId) {
        QueryWrapper<PatientEntity> queryWrapper = Wrappers.query();
        queryWrapper.eq("uc_user_id", userId);
        queryWrapper.orderByDesc("id");
        List<PatientEntity> patientEntities = patientDao.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(patientEntities)) {
            log.error("getPatientEntity is Empty", userId);
            return null;
        } else {
            if (patientEntities.size() == 1) {
                return patientEntities.get(0);
            }
            PatientEntity patientEntity = patientEntities.stream().filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst().orElse(
                    patientEntities.stream().filter(p -> AgencyEnum.HAINAN.getCode().equals(p.getAgencyId())).findFirst().orElse(null)
            );
            if (patientEntity == null) {
                log.error("get getPatientEntity error, patientEntities.size():{}, userId:{}", patientEntities.size(), userId);
            }
            return patientEntity;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updatePatientBaseInfo(PatientBaseInfoDTO baseInfoDTO) {
        PatientEntity patientEntity = new PatientEntity();
        BeanUtil.copyProperties(baseInfoDTO, patientEntity);
        this.updateById(patientEntity);
        return Result.success();
    }

    @Override
    public Result<List<PatientBaseInfoDTO>> getByDoctorIdAndName(Long doctorId, String patientName) {
        return Result.success(patientDao.getByDoctorIdAndName(doctorId, patientName));
    }

    @Override
    public Result<List<PatientBaseInfoDTO>> getDoctorNameByKey(Long doctorId, String key) {
        List<PatientBaseInfoDTO> patientBaseInfoDTOS = patientDao.getDoctorNameByKey(doctorId, key);
        if (CollectionUtil.isNotEmpty(patientBaseInfoDTOS)) {
            patientBaseInfoDTOS = patientBaseInfoDTOS.stream().limit(100).collect(Collectors.toList());
            patientBaseInfoDTOS.stream().filter(s -> StrUtil.isNotEmpty(s.getPhone())).forEach(s -> s.setHidePhone(PhoneUtil.hideBetween(s.getPhone()).toString()));
        }
        return Result.success(patientBaseInfoDTOS);
    }

    @Override
    public Result<List<Long>> selectUcUserIdByLikeName(String name) {
        if (StringUtils.isBlank(name)) {
            return Result.success(Collections.emptyList());
        }
        return Result.success(patientDao.selectUcUserIdByLikeName(name));
    }

    @Override
    public Map<String, OldOrNewPatientVO> matchOldOrNewPatientMapByPhoneList(OldOrNewPatientRequest request) {
        // 查询该手机号是否注册
        log.info("根据患者手机号匹配新老患者入参，request:{}", request);
        if (ObjectUtil.isNull(request) || CollectionUtil.isEmpty(request.getPhoneList())) {
            return Maps.newHashMap();
        }
        // 初始化每个phone对应的默认VO（未注册状态）
        List<String> phoneList = request.getPhoneList();
        Map<String, OldOrNewPatientVO> resultMap = phoneList.stream()
                .collect(Collectors.toMap(
                        phone -> phone,
                        phone -> OldOrNewPatientVO.builder().patientBindStatus(PatientBindEnum.UNREGISTERED.getValue()).build()
                ));
        List<PatientEntity> patientList = patientDao.selectPatientByPhoneList(phoneList);
        log.info("根据患者手机号查询患者信息, phoneSize:{}, patientSize:{}, patientList:{}", phoneList.size(), patientList.size(), patientList);
        if (CollectionUtil.isEmpty(patientList)) {
            return resultMap;
        }
        patientList.forEach(p -> {
            OldOrNewPatientVO oldOrNewPatientVO = resultMap.get(p.getPhone());
            if (ObjectUtil.isNotNull(oldOrNewPatientVO)) {
                oldOrNewPatientVO.setPatientId(p.getId());
                oldOrNewPatientVO.setUcPatientId(p.getUcUserId());
                oldOrNewPatientVO.setRealName(StrUtil.isBlank(p.getName()) ? p.getNickName() : p.getName());
                oldOrNewPatientVO.setGender(p.getGender());
                oldOrNewPatientVO.setAge(p.getAge());
                oldOrNewPatientVO.setIdCard(p.getIdCard());
                oldOrNewPatientVO.setHeadUrl(p.getHeadUrl());
                oldOrNewPatientVO.setPatientBindStatus(PatientBindEnum.UNBOUND_DOCTOR.getValue());
            }
        });
        List<Long> ucPatientIdList = patientList.stream().map(PatientEntity::getUcUserId).distinct().collect(Collectors.toList());
        // 判断绑定情况(通过患者ID查询对应的绑定表，有记录说明已绑定)
        Map<Long, List<PatientPersonalDoctorDTO>> patientPersonalDoctorMap = patientPersonalDoctorService.checkBindByUcPatientIds(ucPatientIdList);
        if (MapUtil.isNotEmpty(patientPersonalDoctorMap)) {
            patientList.forEach(p -> {
                List<PatientPersonalDoctorDTO> patientPersonalDoctorDTOList = patientPersonalDoctorMap.get(p.getUcUserId());
                if (ObjectUtil.isNotNull(request.getUcDoctorId()) && CollectionUtil.isNotEmpty(patientPersonalDoctorDTOList)) {
                    List<Long> ucDoctorIdList = patientPersonalDoctorDTOList.stream().map(PatientPersonalDoctorDTO::getUcDoctorId).distinct().collect(Collectors.toList());
                    // 有医生 + 有绑定关系
                    if (ucDoctorIdList.contains(request.getUcDoctorId())) {
                        resultMap.get(p.getPhone()).setPatientBindStatus(PatientBindEnum.DOCTOR_BOUND.getValue());
                    } else {
                        resultMap.get(p.getPhone()).setPatientBindStatus(PatientBindEnum.DOCTOR_BOUND_BUT_NOT_THIS_DOCTOR.getValue());
                    }
                } else if (CollectionUtil.isNotEmpty(patientPersonalDoctorDTOList)) {
                    resultMap.get(p.getPhone()).setPatientBindStatus(PatientBindEnum.DOCTOR_BOUND.getValue());
                }
            });
        }
        // 收货地址
        Map<Long, Long> lastShippingIdMap = orderRemotePlus.getLastShippingIdByUcPatientIdList(ucPatientIdList);
        Map<Long, List<ShippingInfoVO>> patientAddressMap = b2cRemotePlus.getPatientAddressMap(ucPatientIdList);
        if (MapUtil.isNotEmpty(patientAddressMap)) {
            patientList.forEach(p -> {
                // 该患者的收货地址
                List<ShippingInfoVO> shippingInfoVOList = patientAddressMap.get(p.getUcUserId());
                if (CollectionUtil.isEmpty(shippingInfoVOList)) {
                    return;
                }
                // 如果没有默认的，去找最近一次下单的收货地址
                boolean defaultAddrExistFlag = shippingInfoVOList.stream().anyMatch(s -> PatientConstant.DEFAULT_ADDR.equals(s.getDefaultAddr()));
                if (defaultAddrExistFlag) {
                    resultMap.get(p.getPhone()).setShippingInfoVOList(shippingInfoVOList);
                } else {
                    // 没有默认收货地址
                    Long lastUsedId = lastShippingIdMap.get(p.getUcUserId());
                    if (ObjectUtil.isNotNull(lastUsedId)) {
                        // 按是否匹配最近使用地址分区
                        Map<Boolean, List<ShippingInfoVO>> partitioned = shippingInfoVOList.stream()
                                .collect(Collectors.partitioningBy(
                                        addr -> lastUsedId.equals(addr.getShippingInfoId())
                                ));

                        // 合并排序：匹配项在前，非匹配项保持原顺序
                        List<ShippingInfoVO> sortedList = Stream.concat(
                                partitioned.get(true).stream(),
                                partitioned.get(false).stream()
                        ).collect(Collectors.toList());

                        resultMap.get(p.getPhone()).setShippingInfoVOList(sortedList);
                    } else {
                        // 没有最近使用记录时保持原顺序
                        resultMap.get(p.getPhone()).setShippingInfoVOList(shippingInfoVOList);
                    }
                }
            });
        }
        return resultMap;
    }

    @Override
    public List<PatientIdCardVO> getPatientInfoByPhones(List<String> phones) {
        log.info("getPatientInfoByPhones，phones：{}", phones);
        if (CollUtil.isEmpty(phones)){
            return Lists.newArrayList();
        }
        List<PatientEntity> patientEntities = patientDao.selectPatientByPhoneList(phones);
        return BeanUtil.copyToList(patientEntities, PatientIdCardVO.class);
    }

    @Override
    public PatientVO selectPatientInfoByPhone(String phone) {
        if (StrUtil.isEmpty(phone)){
            return null;
        }
        LambdaQueryWrapper<PatientEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PatientEntity::getPhone, phone);
        queryWrapper.eq(PatientEntity::getAgencyId, AgencyEnum.TONGLU.getCode());
        queryWrapper.eq(PatientEntity::getAccountStatus, 0);
        List<PatientEntity> patientEntityList = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(patientEntityList)) {
            return null;
        }
        PatientEntity patientEntity = patientEntityList.get(0);
        if (ObjectUtil.isEmpty(patientEntity)) {
            return null;
        }
        if (ObjectUtil.equals(PatientStatusEnum.NO.getValue(), patientEntity.getStatus()) && ObjectUtil.equals(PatientStatusEnum.NO.getValue(), patientEntity.getInformationStatus())) {
            patientEntity.setName(patientEntity.getNickName());
        }
        return BeanUtil.copyProperties(patientEntity, PatientVO.class);
    }

    /**
     * 按项目优先级获取患者信息
     *
     * @param infoVOs 患者项目信息列表
     * @return 符合优先级的患者信息，可能为 null
     */
    private ProjectPatientInfoEntity getOrderProjectByCodeList(List<ProjectPatientInfoEntity> infoVOs) {
        if (CollectionUtils.isEmpty(infoVOs)) {
            return null;
        }

        // 先转 Map，projectId -> ProjectPatientInfoEntity
        Map<Long, ProjectPatientInfoEntity> infoMap = infoVOs.stream()
                .collect(Collectors.toMap(ProjectPatientInfoEntity::getProjectId, t -> t, (v1, v2) -> v1));

        // 项目 ID 和 Code 的映射
        Map<Long, String> projectIdCodeMap = activityProjectManageService.getByCodeList(findDoctorBannerList)
                .stream()
                .collect(Collectors.toMap(ActivityProjectManageEntity::getId, ActivityProjectManageEntity::getProjectCode));

        // 按配置顺序依次取出匹配的
        for (String projectCode : findDoctorBannerList) {
            Long projectId = projectIdCodeMap.entrySet().stream()
                    .filter(e -> projectCode.equals(e.getValue()))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse(null);

            if (Objects.nonNull(projectId) && infoMap.containsKey(projectId)) {
                return infoMap.get(projectId);
            }
        }

        return null;
    }

    /**
     * 按项目优先级获取活动参与信息
     *
     * @param joinResponses 项目参与记录
     * @return 优先级最高的记录，可能为 null
     */
    private ActivityJoinResponse getOrderJoinProjectByCodeList(List<ActivityJoinResponse> joinResponses) {
        if (CollUtil.isEmpty(joinResponses)) {
            return null;
        }

        // 先转 Map，projectCode -> ActivityJoinResponse
        Map<String, ActivityJoinResponse> infoMap = joinResponses.stream()
                .filter(r -> StringUtils.isNotBlank(r.getProjectCode()))
                .collect(Collectors.toMap(ActivityJoinResponse::getProjectCode, r -> r, (v1, v2) -> v1));

        // 按配置优先级返回第一个
        for (String projectCode : findDoctorBannerList) {
            if (infoMap.containsKey(projectCode)) {
                return infoMap.get(projectCode);
            }
        }
        return null;
    }



    @Override
    public List<PatientVO> queryPatientByParame(QueryPatientReq queryPatientReq) {
        List<PatientEntity> patientEntities = this.baseMapper.selectList(new LambdaQueryWrapper<PatientEntity>()
                .eq(Objects.nonNull(queryPatientReq.getUserId()), PatientEntity::getId, queryPatientReq.getUserId())
                .eq(StrUtil.isNotEmpty(queryPatientReq.getName()), PatientEntity::getName, queryPatientReq.getName())
                .eq(StrUtil.isNotEmpty(queryPatientReq.getPhone()), PatientEntity::getPhone, queryPatientReq.getPhone())
                .last("limit 100"));
        return BeanUtil.copyToList(patientEntities, PatientVO.class);
    }

    @Override
    public PatientEntity getPatientByUcUserId(Long ucPatientId) {
        return getBaseMapper().selectOneByUcUserId(ucPatientId);
    }
}