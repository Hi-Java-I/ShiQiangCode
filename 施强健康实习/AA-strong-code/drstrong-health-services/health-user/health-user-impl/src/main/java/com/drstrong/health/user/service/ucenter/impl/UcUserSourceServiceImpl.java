package com.drstrong.health.user.service.ucenter.impl;

import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ConsultFeeConfigServiceTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.utils.StringPool;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.cache.UcUserSourceCacheManager;
import com.drstrong.health.user.dao.UcUserSourceDao;
import com.drstrong.health.user.domain.source.UcUserSourceInfo;
import com.drstrong.health.user.dto.BindUserSourceInfo;
import com.drstrong.health.user.dto.UcUserSourceInfoDTO;
import com.drstrong.health.user.dto.request.UserSearchPageRequest;
import com.drstrong.health.user.dto.request.UserSearchRequest;
import com.drstrong.health.user.dto.request.UserSourceRequest;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.ActivityUserBindSourceEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.feign.IPatientFeignClient;
import com.drstrong.health.user.handler.CommonBdAccompanyDealHandler;
import com.drstrong.health.user.remote.CureRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IPatientPersonalDoctorService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.ucenter.IUcScanRecordService;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.service.ucenter.IUcUserSourceService;
import com.drstrong.health.user.service.wexin.WxApiService;
import com.drstrong.health.user.utils.ABCUtil;
import com.drstrong.health.user.vo.ABCVO;
import com.drstrong.health.user.vo.UcUserSourceVO;
import com.drstrong.health.user.vo.UserScanResponse;
import com.drstrong.health.user.vo.doctor.BindPatientInfoVO;
import com.drstrong.health.user.vo.patient.BindDoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@Slf4j
public class UcUserSourceServiceImpl extends ServiceImpl<UcUserSourceDao, UcUserSourceEntity> implements IUcUserSourceService {
    @Resource
    private WxApiService wxApiService;

    @Resource
    private IPatientFeignClient patientFeignClient;

    @Resource
    private IUcScanRecordService ucScanRecordService;

    @Resource
    private UcUserSourceCacheManager ucUserSourceCacheManager;

    @Resource
    private IUcUserService ucUserService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IPatientPersonalDoctorService patientPersonalDoctorService;

    @Resource
    private IPatientService patientService;

    @Resource
    private CureRemotePlus cureRemotePlus;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private CommonBdAccompanyDealHandler commonBdAccompanyDealHandler;

    @Value("#{'${is.scan.callback.flag.source:21,22}'.split(',')}")
    private List<Integer> isScanCallbackFlagSource = new ArrayList<>();

    @Value("${query.patient.max.batch:1000}")
    private Integer patientMaxBatch;

    @Override
    public void process(UcUserSourceInfo ucUserSourceInfo) {
        // 1.如果没获取到有效的unionId认为非法用户不做记录
        if (CharSequenceUtil.isBlank(getUnionIdAndFillUcUserSourceInfo(ucUserSourceInfo))) {
            log.info("[用户来源记录]获取不到unionId，doctorId:{}, source:{}", ucUserSourceInfo.getInviterId(), UcUserSourceEnum.getDescriptionByValue(ucUserSourceInfo.getSource()));
            return;
        }
        if (UcUserSourceEnum.WORKING_WOMEN_SOURCE.getValue().equals(ucUserSourceInfo.getSource())) {
            ucUserSourceInfo.setRemarks(ActivityEnum.WORK_WOMEN.getCode());
        }
        // 2.扫码记录入库
        recordScan(ucUserSourceInfo);

        // 3.记录用户信息
        recordSourceInfo(ucUserSourceInfo);

        // 4.设置医患关系缓存
        recordBindInfo(ucUserSourceInfo.getInviteeUnionId(), ucUserSourceInfo.getUcDoctorId(), ucUserSourceInfo.getUnBound(), ucUserSourceInfo.getSource(), ucUserSourceInfo.getRemarks());

        //活动扫码绑定
        activityBindDeal(ucUserSourceInfo);

        //陪诊/用药建议逻辑处理
        accompanyDeal(ucUserSourceInfo);

    }


    private void accompanyDeal(UcUserSourceInfo ucUserSourceInfo) {
        try {
            if (Objects.nonNull(ucUserSourceInfo) &&
                    (Objects.equals(ucUserSourceInfo.getSource(), UcUserSourceEnum.WECHAT_BD_ACCOMPANY_DOCTOR_CODE.getValue()) ||
                            Objects.equals(ucUserSourceInfo.getSource(), UcUserSourceEnum.WECHAT_BD_PAYMENT_DOCTOR_CODE.getValue()) ||
                            Objects.equals(ucUserSourceInfo.getSource(), UcUserSourceEnum.BD_SMS_REGISTER_LINK.getValue()) ||
                            Objects.equals(ucUserSourceInfo.getSource(), UcUserSourceEnum.BD_PAYMENT_LINK.getValue()) ||
                            Objects.equals(ucUserSourceInfo.getSource(), UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue()) ||
                            Objects.equals(ucUserSourceInfo.getSource(), UcUserSourceEnum.WECHAT_PATIENT_DOCTOR_CODE.getValue())
                            || ObjectUtil.equals(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_DETAIL_CODE.getValue(), ucUserSourceInfo.getSource())
                            || ObjectUtil.equals(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK.getValue(), ucUserSourceInfo.getSource())
                            || ObjectUtil.equals(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE.getValue(), ucUserSourceInfo.getSource()))) {
                UcUserEntity ucUserEntity = ucUserService.selectByUnionId(ucUserSourceInfo.getInviteeUnionId());
                log.info("[用户来源记录]bd陪诊/用药建议来源 患者信息:{}", JSONObject.toJSONString(ucUserEntity));
                if (Objects.nonNull(ucUserEntity)) {
                    //bd陪诊来源 已注册用户 公共处理
                    PatientCommonHandleReq req = new PatientCommonHandleReq();
                    req.setPhone(ucUserEntity.getMobile());
                    req.setPatientUcUserId(ucUserEntity.getId());
                    req.setScanTime(new Date());
                    req.setSource(ucUserSourceInfo.getSource());
                    req.setDoctorUcId(ucUserSourceInfo.getInviterId());
                    req.setPrescriptionSn(ucUserSourceInfo.getPrescriptionSn());
                    commonBdAccompanyDealHandler.patientCommonHandle(req);
                }

            }
        } catch (Exception e) {
            log.error("[用户来源记录]accompanyDeal异常", e);
        }
    }

    private void activityBindDeal(UcUserSourceInfo ucUserSourceInfo) {
        try {
            BindUserSourceInfo bindUserSourceInfo = new BindUserSourceInfo();
            bindUserSourceInfo.setProjectId(ucUserSourceInfo.getProjectId());
            bindUserSourceInfo.setOrgId(ucUserSourceInfo.getOrgId());
            bindUserSourceInfo.setUnionId(ucUserSourceInfo.getInviteeUnionId());
            bindUserSourceInfo.setSource(ucUserSourceInfo.getSource());
            bindUserSourceInfo.setBindType(ActivityUserBindSourceEnum.MINI_APP_SCAN.getCode());
            bindUserSourceInfo.setUserType(AccountTypeEnum.PATIENT.getValue());
            activityProjectPatientService.handleBindUser(bindUserSourceInfo);
        } catch (Exception e) {
            log.error("[用户来源记录绑定]activityProjectPatientService.handleBindUser异常", e);
        }
    }

    @Override
    public void saveUserSourceInfo(UcUserSourceInfoDTO userSourceInfo) {
        UcUserSourceEntity ucUserSourceEntity = new UcUserSourceEntity();
        ucUserSourceEntity.setUserSource(userSourceInfo.getSource());
        ucUserSourceEntity.setInviteeId(userSourceInfo.getInviteeId());
        ucUserSourceEntity.setInviterId(userSourceInfo.getInviterId());
        ucUserSourceEntity.setInviteeAccountType(userSourceInfo.getInviteeAccountType());
        ucUserSourceEntity.setInviterAccountType(userSourceInfo.getInviterAccountType());
        ucUserSourceEntity.setRemarks(userSourceInfo.getRemarks());
        this.baseMapper.insert(ucUserSourceEntity);
    }

    @Override
    public List<UcUserSourceVO> getUserSourceByRequest(UserSourceRequest userSourceRequest) {
        if (Objects.isNull(userSourceRequest)) {
            return new ArrayList<>();
        }
        try {
            LambdaQueryWrapper<UcUserSourceEntity> queryWrapper = new LambdaQueryWrapper<UcUserSourceEntity>()
                    .in(CollectionUtils.isNotEmpty(userSourceRequest.getInviteeIds()), UcUserSourceEntity::getInviteeId, userSourceRequest.getInviteeIds())
                    .in(CollectionUtils.isNotEmpty(userSourceRequest.getInviterIds()),UcUserSourceEntity::getInviterId,userSourceRequest.getInviterIds())
                    .eq(Objects.nonNull(userSourceRequest.getInviteeAccountType()), UcUserSourceEntity::getInviteeAccountType, userSourceRequest.getInviteeAccountType())
                    .eq(Objects.nonNull(userSourceRequest.getInviterAccountType()), UcUserSourceEntity::getInviterAccountType, userSourceRequest.getInviterAccountType())
                    .eq(Objects.nonNull(userSourceRequest.getUserSource()), UcUserSourceEntity::getUserSource, userSourceRequest.getUserSource())
                    .in(CollectionUtils.isNotEmpty(userSourceRequest.getRemark()),UcUserSourceEntity::getRemarks,userSourceRequest.getRemark())
                    .eq(UcUserSourceEntity::getDelFlag, DelFlagEnum.NO.getValue());
            List<UcUserSourceEntity> list = this.list(queryWrapper);
            if (CollectionUtils.isEmpty(list)) {
                return new ArrayList<>();
            }
            return BeanUtil.copyToList(list, UcUserSourceVO.class);
        } catch (Exception e) {
            log.error("获取用户来源表失败：{}", userSourceRequest, e);
            return new ArrayList<>();
        }
    }

    // 记录缓存同步做
    @Override
    public void recordSourceInfo(UcUserSourceInfo ucUserSourceInfo) {
        String inviteeUnionId = ucUserSourceInfo.getInviteeUnionId();
        // todo 如果用户不存在
        if (Boolean.FALSE.equals(ucUserService.existsByUnionIdAndAccountType(inviteeUnionId, ucUserSourceInfo.getInviteeAccountType()))) {
            // 设置缓存
            UcUserSourceInfo info = ucUserSourceCacheManager.getInfo(ucUserSourceInfo.getInviteeUnionId());
            if (null != info && UcUserSourceEnum.isJieLuoXuan(info.getSource())) {
                return;
            }
            if (null != info && UcUserSourceEnum.isDoctorGongZhongHao(info.getSource())) {
                return;
            }
            if (null != info && UcUserSourceEnum.isInvite(info.getSource())) {
                return;
            }
            if (null != info && info.getSource().equals(UcUserSourceEnum.WECHAT_DOCTOR_HELPER_CODE.getValue())) {
                return;
            }
            if (null != info && UcUserSourceEnum.isWechatDoctorTeamCode(info.getSource())) {
                return;
            }

            ucUserSourceCacheManager.setInfo(ucUserSourceInfo);
        }
    }

    @Override
    @Async("asyncServiceExecutor")
    public void asyncSaveSourceInfo(UcUserEntity ucUser, Integer inviteeAccountType, UcUserSourceEnum ucUserSource) {
        Optional<UcUserEntity> optional = Optional.ofNullable(ucUser);
        String unionId = optional.map(UcUserEntity::getUnionId).orElse(CharSequenceUtil.EMPTY);
        Long ucUserId = optional.map(UcUserEntity::getId).orElse(0L);
        UcUserSourceInfo ucUserSourceInfo = ucUserSourceCacheManager.getInfo(unionId);
        boolean existFlag = ucUserSourceInfo != null;
        if (null == ucUserSourceInfo) {
            log.info("[用户来源记录]查询不到缓存的用户信息，unionId:{}, inviteeId:{}", unionId, ucUserId);
            if (null != ucUser) {
                ucUserSourceInfo = buildDefaultUcUserSourceInfo(ucUser, inviteeAccountType);
            } else {
                return;
            }
        }
        // 如果是支付宝类型  需要设置来源为支付宝
        if (ucUserSource != null) {
            ucUserSourceInfo.setSource(ucUserSource.getValue());
        }

        UcUserSourceEntity sourceEntity = getBaseMapper().selectByInviteeIdAndInviteeAccountType(ucUserId, inviteeAccountType);

        if (null == sourceEntity) {
            save(buildUcUserSourceEntity(ucUserSourceInfo, ucUserId));
        }

        // 保存成功删除缓存
        if (existFlag) {
            ucUserSourceCacheManager.delInfo(ucUserSourceInfo.getInviteeUnionId());
        }
    }

    private UcUserSourceInfo buildDefaultUcUserSourceInfo(UcUserEntity ucUser, Integer inviteeAccountType) {
        Optional<UcUserEntity> optional = Optional.ofNullable(ucUser);
        UcUserSourceInfo ucUserSource = new UcUserSourceInfo();
        ucUserSource.setInviteeUnionId(optional.map(UcUserEntity::getUnionId).orElse(CharSequenceUtil.EMPTY));
        ucUserSource.setInviteeAccountType(inviteeAccountType);
        ucUserSource.setSource(UcUserSourceEnum.UNKNOWN.getValue());
        ucUserSource.setInviterId(0L);
        ucUserSource.setInviterAccountType(0);
        ucUserSource.setInviteeOpenId(CharSequenceUtil.EMPTY);
        ucUserSource.setInviteeUnionId(optional.map(UcUserEntity::getUnionId).orElse(CharSequenceUtil.EMPTY));
        return ucUserSource;
    }

    private UcUserSourceEntity buildUcUserSourceEntity(UcUserSourceInfo ucUserSourceInfo, Long inviteeId) {
        Optional<UcUserSourceInfo> optional = Optional.ofNullable(ucUserSourceInfo);
        UcUserSourceEntity ucUserSource = new UcUserSourceEntity();
        ucUserSource.setInviteeId(inviteeId);
        ucUserSource.setInviterId(optional.map(UcUserSourceInfo::getInviterId).orElse(0L));
        ucUserSource.setInviteeAccountType(optional.map(UcUserSourceInfo::getInviteeAccountType).orElse(0));
        ucUserSource.setInviterAccountType(optional.map(UcUserSourceInfo::getInviterAccountType).orElse(0));
        ucUserSource.setUserSource(optional.map(UcUserSourceInfo::getSource).orElse(UcUserSourceEnum.UNKNOWN.getValue()));
        ucUserSource.setWechatScene(optional.map(UcUserSourceInfo::getWechatScene).orElse(CharSequenceUtil.EMPTY));
        ucUserSource.setRemarks(optional.map(UcUserSourceInfo::getRemarks).orElse(CharSequenceUtil.EMPTY));
        ucUserSource.setChangedBy(GlobalConstant.ADMIN);
        ucUserSource.setCreatedBy(GlobalConstant.ADMIN);
        ucUserSource.setDelFlag(YesNoEnum.NO.getValue());
        return ucUserSource;
    }

    /**
     * 获取unionId，填充用户来源信息
     *
     * @param ucUserSourceInfo
     * @return
     */
    private String getUnionIdAndFillUcUserSourceInfo(UcUserSourceInfo ucUserSourceInfo) {
        if (null == ucUserSourceInfo) {
            return CharSequenceUtil.EMPTY;
        }

        if (CharSequenceUtil.isBlank(ucUserSourceInfo.getInviteeUnionId())) {
            if (CharSequenceUtil.isBlank(ucUserSourceInfo.getCode())) {
                return CharSequenceUtil.EMPTY;
            } else {
                WxMaJscode2SessionResult code2Session = wxApiService.getWxUnionId(ucUserSourceInfo.getCode());
                ucUserSourceInfo.setInviteeUnionId(Optional.ofNullable(code2Session).map(WxMaJscode2SessionResult::getUnionid).orElse(CharSequenceUtil.EMPTY));
                ucUserSourceInfo.setInviteeOpenId(Optional.ofNullable(code2Session).map(WxMaJscode2SessionResult::getOpenid).orElse(CharSequenceUtil.EMPTY));
            }
        }
        return ucUserSourceInfo.getInviteeUnionId();
    }

    private void recordScan(UcUserSourceInfo ucUserSourceInfo) {
        // 1.只记录解螺旋机构的扫码记录
        ucScanRecordService.recordScan(ucUserSourceInfo);
    }


    // 判断是否存在医生ID
    public void recordBindInfo(String unionId, Long doctorId, Boolean unBound, Integer source, String remarks) {
        if (unBound) {
            log.info("[用户来源记录]新用户不绑定医生，unionId：{}， doctorId:{}", unionId, doctorId);
            return;
        }
        if (null != doctorId && 0L != doctorId && CharSequenceUtil.isNotEmpty(unionId)) {
            UcUserEntity ucUser = ucUserService.selectByUnionId(unionId);
            Long oldDoctorId = doctorService.getDoctorIdByUcDoctorId(doctorId);
            //部分渠道doctorId为老id，若查不到直接取本身
            oldDoctorId = Objects.nonNull(oldDoctorId) ? oldDoctorId : doctorId;

            if (null != oldDoctorId && 0 != oldDoctorId) {
                if (Boolean.FALSE.equals(existsPatient(ucUser))) {
                    log.info("[用户来源记录]新用户添加绑定医生的信息缓存， unionId：{}， doctorId:{}， source:{}", unionId, doctorId, source);
                    //记录来源、remark
//                    patientFeignClient.addCache(unionId, oldDoctorId, source);
                    patientFeignClient.recordCash(BindDoctorVO.builder().unionId(unionId).doctorId(oldDoctorId).bindSource(source).build());

                    try {
                        // 新患者扫码设置缓存
                        patientFeignClient.recordEffectiveScanCash(unionId);
                        log.info("新用户ucUserId设置扫码缓存:{}", unionId);
                    } catch (Exception e) {
                        log.error("新用户ucUserId设置扫码缓存失败, e", e);
                    }


                } else {

                    if (Objects.nonNull(source)){
                        //记录医患绑定来源【正常走医患绑定取参数中的source，但是患者先付款后绑定情况需要从缓存中取】
                        log.info("[记录用户绑定来源] userId：{}， doctorId:{}, source:{}", ucUser.getId(), oldDoctorId, source);
                        //记录来源、remark
//                        patientFeignClient.addBindSourceCache(ucUser.getId(), oldDoctorId, source);
                        patientFeignClient.recordBindSourceCache(BindDoctorVO.builder().ucUserId(ucUser.getId()).doctorId(oldDoctorId).bindSource(source).build());
                    }

                    log.info("[用户来源记录]老用户调用绑定医生的接口， unionId：{}， doctorId:{}, source:{}", unionId, doctorId, source);
                    String remark = StringUtils.isBlank(remarks) ? StringUtils.EMPTY : remarks.trim();

                    boolean isScanCallbackFlag = isScanCallbackFlagSource.contains(source);
                    patientFeignClient.bindDoctor(BindDoctorVO.builder().ucUserId(ucUser.getId()).doctorId(oldDoctorId).bindSource(source).remarks(remark).isScanCallbackFlag(isScanCallbackFlag).build());
                }
            }
        }
    }

    private boolean existsPatient(UcUserEntity ucUser) {
        if (null == ucUser) {
            return false;
        }

        if (CollUtil.isNotEmpty(ucUser.getUcRoleList())) {
            List<Long> roleIdList = ucUser.getUcRoleList().stream().map(UcRoleEntity::getId).collect(Collectors.toList());
            return roleIdList.contains(AccountTypeEnum.PATIENT.getLongValue());
        } else {
            return false;
        }
    }

    @Override
    public Integer getUserSourceByInviteeIdAndInviteeAccountType(Long inviteeId, Integer accountType) {
        UcUserSourceEntity sourceEntity = getBaseMapper().selectByInviteeIdAndInviteeAccountType(inviteeId, accountType);
        if(null != sourceEntity && null != sourceEntity.getUserSource()){
            return sourceEntity.getUserSource();
        }
        return 0;
    }

    @Override
    public Map<Long, Integer> getScanCount(UserSearchRequest userSearchRequest) {
        List<UcScanRecordEntity> ucUserSourceEntities = queryScanList(userSearchRequest);

        return ucUserSourceEntities.stream().collect(Collectors.groupingBy(UcScanRecordEntity::getInviterId,
                // 然后对每个分组内的元素进行去重，并计算数量
                Collectors.mapping(UcScanRecordEntity::getInviteeUnionId, Collectors.toSet())))
                // 最后统计每个 InviterId 分组内的元素数量
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> (Integer) entry.getValue().size()));
    }

    @Override
    public PageResult<UserScanResponse> getScanList(UserSearchPageRequest userSearchPageRequest) {
        Page<UcScanRecordEntity> scanRecordEntityPage = ucScanRecordService.page(new Page<>(userSearchPageRequest.getCurrPage(), userSearchPageRequest.getPageSize()),
                Wrappers.<UcScanRecordEntity>lambdaQuery().eq(UcScanRecordEntity::getInviterAccountType, userSearchPageRequest.getInviterAccountType())
                        .eq(userSearchPageRequest.getUserSource() != null, UcScanRecordEntity::getUserSource, userSearchPageRequest.getUserSource())
                        .in(UcScanRecordEntity::getInviterId, userSearchPageRequest.getUcUserIds())
                        .between(UcScanRecordEntity::getCreatedAt, userSearchPageRequest.getStarTime(), userSearchPageRequest.getEndTime()));

        // 提取最近的对象
        List<UserScanResponse> result = scanRecordEntityPage.getRecords().stream().collect(Collectors.toMap(UcScanRecordEntity::getInviteeUnionId, Function.identity(), BinaryOperator.minBy(Comparator.comparing(UcScanRecordEntity::getCreatedAt))))
                // 获取结果 Map 的值部分，即最近的对象
                .values().stream().map(o -> BeanUtil.toBean(o, UserScanResponse.class)).collect(Collectors.toList());

        return new PageResult<UserScanResponse>(result, (int) scanRecordEntityPage.getTotal(), userSearchPageRequest.getPageSize(), userSearchPageRequest.getCurrPage());
    }

    @Override
    public List<UserScanResponse> getScanListByRequest(UserSearchRequest userSearchRequest) {
        LambdaQueryWrapper<UcScanRecordEntity> queryWrapper = Wrappers.<UcScanRecordEntity>lambdaQuery()
                .eq(userSearchRequest.getInviterAccountType() != null, UcScanRecordEntity::getInviterAccountType, userSearchRequest.getInviterAccountType())
                .in(CollUtil.isNotEmpty(userSearchRequest.getUserSourceList()), UcScanRecordEntity::getUserSource, userSearchRequest.getUserSourceList())
                .between(UcScanRecordEntity::getCreatedAt, userSearchRequest.getStarTime(), userSearchRequest.getEndTime());
        List<UcScanRecordEntity> entityList = ucScanRecordService.list(queryWrapper);
        if (CollUtil.isEmpty(entityList)) {
            return new ArrayList<>();
        }
        return entityList.stream().collect(Collectors.toMap(
                        e -> e.getInviteeUnionId() + StringPool.DASH + e.getInviterId(),
                        Function.identity(),
                        (existing, replacement) -> existing.getCreatedAt().before(replacement.getCreatedAt()) ? existing : replacement))
                // 获取结果 Map 的值部分，即最近的对象
                .values().stream().map(o -> BeanUtil.toBean(o, UserScanResponse.class)).collect(Collectors.toList());
    }

    @Override
    public List<ABCVO<BindPatientInfoVO>> getBindPatientInfoList(Long ucDoctorId, String patientName) {
        log.info("获取该医生下的绑定医患关系的患者档案信息：ucDoctorId: {}", ucDoctorId);
        List<BindPatientInfoVO> bindPatientInfoList = new ArrayList<>();
        // 通过ucDoctorId查询该医生绑定的所有患者信息
        List<PatientPersonalDoctor> patientPersonalDoctorList = patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                .eq(PatientPersonalDoctor::getUcDoctorId, ucDoctorId)
                .eq(PatientPersonalDoctor::getRelationFlag, YesNoEnum.NO.getValue()));
        if (CollectionUtils.isEmpty(patientPersonalDoctorList)) {
            return Collections.emptyList();
        }
        // 根据患者的ids去查找患者的信息（大医生分批查，不然不走索引导致速率慢）
        List<Long> patientIds = patientPersonalDoctorList.stream()
                .map(PatientPersonalDoctor::getPatientId)
                .distinct()
                .collect(Collectors.toList());
        // 使用并行流提升查询效率
        List<List<Long>> patientAllList = CollectionUtil.split(patientIds, patientMaxBatch);
        List<PatientEntity> patientEntities = new ArrayList<>();
        for (List<Long> patientIdList : patientAllList) {
            patientEntities.addAll(patientService.listByIds(patientIdList));
        }
        if (StrUtil.isNotBlank(patientName)) {
            // 如果有名称，那就模糊查询
            patientEntities = patientEntities.stream().filter(patientEntity ->
                    ObjectUtil.isEmpty(patientEntity.getName()) ? patientEntity.getNickName().contains(patientName) : patientEntity.getName().contains(patientName)).collect(Collectors.toList());
        }
        Set<Long> ucUserIds = patientEntities.stream()
                .map(PatientEntity::getUcUserId)
                .collect(Collectors.toSet());
        Map<Long, List<CureConsultFeeResponse>> chargeByUcPatientIdMap = Collections.emptyMap();
        Map<Long, Integer> chargeSetDefaultOrDoctorMap = Collections.emptyMap();
        CompletableFuture<Map<Long, List<CureConsultFeeResponse>>> chargeByUcPatientIdFuture =
                CompletableFuture.supplyAsync(() -> cureRemotePlus.getDoctorFeeListByUcIdNew(new CureChargeFeeRequest()
                        .setUcDoctorId(ucDoctorId).setUcPatientIds(ucUserIds).setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue())));
        CompletableFuture<Map<Long, Integer>> chargeSetDefaultOrDoctorFuture =
                CompletableFuture.supplyAsync(() -> cureRemotePlus.getChargeSetDefaultOrDoctor(ucDoctorId, ucUserIds));
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(chargeByUcPatientIdFuture, chargeSetDefaultOrDoctorFuture);
        allFutures.join(); // 等待所有任务完成
        try {
            chargeByUcPatientIdMap = chargeByUcPatientIdFuture.get();
            chargeSetDefaultOrDoctorMap = chargeSetDefaultOrDoctorFuture.get();
        } catch (Exception e) {
            log.error("e:{}", JSONObject.toJSONString(e));
        }
        for (PatientEntity patientEntity : patientEntities) {
            List<CureConsultFeeResponse> cureConsultFeeResponses = chargeByUcPatientIdMap.get(patientEntity.getUcUserId());
            BindPatientInfoVO bindPatientInfoVO = BindPatientInfoVO.builder()
                    .patientId(patientEntity.getId())
                    .ucPatientId(patientEntity.getUcUserId())
                    .patientName(ObjectUtil.isEmpty(patientEntity.getName()) ? patientEntity.getNickName() : patientEntity.getName())
                    .patientHeadUrl(patientEntity.getHeadUrl())
                    .age(patientEntity.getAge())
                    .gender(patientEntity.getGender())
                    .charge(CollectionUtils.isEmpty(cureConsultFeeResponses) ? 0 : cureConsultFeeResponses.get(0).getCharge().intValue())
                    .chargeString(getChargeString(cureConsultFeeResponses))
                    .chargeStatus(chargeSetDefaultOrDoctorMap.get(patientEntity.getUcUserId()))
                    .build();
            bindPatientInfoList.add(bindPatientInfoVO);
        }
        try {
            return ABCUtil.toABC(bindPatientInfoList, "patientName");
        } catch (Exception e) {
            log.error("获取该医生下的绑定医患关系的患者档案信息，转换成ABC格式报错: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    private String getChargeString(List<CureConsultFeeResponse> cureConsultFeeResponses) {
        try {
            if (CollectionUtils.isEmpty(cureConsultFeeResponses)) {
                return null;
            }
            CureConsultFeeResponse cureConsultFeeResponse = cureConsultFeeResponses.get(0);
            Long charge = cureConsultFeeResponse.getCharge();
            Double realPay;
            if (Objects.equals(0L, charge)) {
                realPay = 0.00d;
            } else {
                BigDecimal bigDecimal = new BigDecimal((float) charge / 100);
                realPay = bigDecimal.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
            }
            String originalTimes = cureConsultFeeResponse.getTimes() == -1L ?  "不限条数/" : cureConsultFeeResponse.getTimes().toString() + "条/";
            Long originalDuration = cureConsultFeeResponse.getDuration() / 60;
            String realPayStr = realPay == 0L ? "免费/" : realPay + "元/";
            return realPayStr + originalTimes + originalDuration + "小时";
        } catch (Exception e) {
            log.error("【user服务】getChargeString方法出现异常",e);
            return null;
        }
    }

    private List<UcScanRecordEntity> queryScanList(UserSearchRequest userSearchRequest) {
       return ucScanRecordService.list(Wrappers.<UcScanRecordEntity>lambdaQuery()
                .eq(UcScanRecordEntity::getInviterAccountType, userSearchRequest.getInviterAccountType())
                .eq(userSearchRequest.getUserSource() != null, UcScanRecordEntity::getUserSource, userSearchRequest.getUserSource())
                .in(UcScanRecordEntity::getInviterId, userSearchRequest.getUcUserIds())
                .between(UcScanRecordEntity::getCreatedAt, userSearchRequest.getStarTime(), userSearchRequest.getEndTime()));
    }
}
