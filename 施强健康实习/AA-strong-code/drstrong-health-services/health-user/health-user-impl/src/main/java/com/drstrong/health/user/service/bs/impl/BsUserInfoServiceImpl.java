package com.drstrong.health.user.service.bs.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.user.client.StrongAccountClient;
import com.drstrong.health.user.dao.BsUserInfoDao;
import com.drstrong.health.user.dto.ErpIdRegisterDTO;
import com.drstrong.health.user.dto.MobileRegisterDTO;
import com.drstrong.health.user.entity.BsUserDoctorEntity;
import com.drstrong.health.user.entity.BsUserInfoEntity;
import com.drstrong.health.user.entity.DoctorEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.service.bs.IBsUserDoctorSerivce;
import com.drstrong.health.user.service.bs.IBsUserInfoService;
import com.drstrong.health.user.service.erp.IErpService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctotIdInfoVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service("bsUserInfoService")
@Slf4j
public class BsUserInfoServiceImpl extends ServiceImpl<BsUserInfoDao, BsUserInfoEntity> implements IBsUserInfoService {

    @Autowired
    IUcUserService userService;

    @Autowired
    private IUcUserService ucUserService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IBsUserDoctorSerivce bsUserDoctorSerivce;

    @Override
    public void syncBsUserInfoDataToUser(Integer size, boolean isBatch) {
        log.info("start syncBsUserInfoDataToUser, size={}, isBatch ={}", size, isBatch);
        QueryWrapper<BsUserInfoEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda().eq(BsUserInfoEntity::getUcUserId, GlobalConstant.DEFAULT);
        List<BsUserInfoEntity> pageRecords = this.list(queryWrapper);

        if (CollectionUtils.isEmpty(pageRecords)) {
            log.info("syncBsUserInfoDataToUser没有待处理的记录");
            return;
        }

        // 通过电话号码是否有效分为两组
        Map<Boolean, List<BsUserInfoEntity>> bsUserInfoMap = pageRecords.stream().collect(Collectors.partitioningBy(p -> StringUtils.isEmpty(p.getPhone()) || !MobileUtil.isMobileNum(p.getPhone())));
        if (isBatch) {
            // 通过电话号码批量处理医助数据
            batchProcessBsUserInfoByPhone(size, bsUserInfoMap.get(Boolean.FALSE));

            // 通过erpId批量处理医助数据
            batchProcessBsUserInfoByErpId(size, bsUserInfoMap.get(Boolean.TRUE));
        } else {
            // 通过电话号码处理
            processBsUserInfoByPhone(bsUserInfoMap.get(Boolean.FALSE));

            // 通过erpId处理
            processBsUserInfoByErpId(bsUserInfoMap.get(Boolean.TRUE));
        }


        log.info("end syncBsUserInfoDataToUser, size={}, isBatch ={}", size, isBatch);
    }

    private void batchProcessBsUserInfoByErpId(Integer size, List<BsUserInfoEntity> erpIdPatientList) {
        List<BsUserInfoEntity> uniqueErpIdList = erpIdPatientList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(BsUserInfoEntity::getErpId))), ArrayList::new));
        if (!CollectionUtils.isEmpty(uniqueErpIdList)) {
            List<List<BsUserInfoEntity>> uniqueErpIdBatchList = Lists.partition(uniqueErpIdList, size);
            uniqueErpIdBatchList.forEach(bsUserInfoEntities -> batchGetSaveUcUserByBsUserInfoErpId(bsUserInfoEntities));
        }
    }

    private void batchGetSaveUcUserByBsUserInfoErpId(List<BsUserInfoEntity> bsUserInfoEntities) {
        // 构建向用户中台服务的批量注册接口的请求参数
        List<ErpIdRegisterDTO> erpIdRegisterList = bsUserInfoEntities.stream().map(this::buildErpIdRegisterDTO)
                .collect(Collectors.toList());
        // 返回批量注册接口结果
        Map<String, Long> erpIdRegisterMap = this.batchGetUserIdByRegisterErpId(erpIdRegisterList);
        if (CollectionUtils.isEmpty(erpIdRegisterMap)) {
            return;
        }

        // 构建erpId为key，value为对应医助的Map
        Map<String, BsUserInfoEntity> erpIdPatientMap = bsUserInfoEntities.stream().collect(Collectors.toMap(BsUserInfoEntity::getErpId, Function.identity()));

        List<BsUserInfoEntity> savedBsUserInfoEntities = Lists.newArrayList();

        erpIdRegisterMap.forEach((erpId, userId) -> {
            BsUserInfoEntity bsUserInfoEntity = erpIdPatientMap.get(erpId);
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(userId)
                    .realName(bsUserInfoEntity.getUserName())
                    .mobile(bsUserInfoEntity.getPhone())
                    .erpId(bsUserInfoEntity.getErpId())
                    .createdBy(GlobalConstant.INIT.intValue())
                    .changedBy(GlobalConstant.INIT.intValue())
                    .build();
            if (userService.saveOrUpdate(ucUserEntity)) {
                BsUserInfoEntity updateBsUserInfoEntity = getUpdateBsUserInfoEntity(ucUserEntity.getId(), bsUserInfoEntity);
                savedBsUserInfoEntities.add(updateBsUserInfoEntity);
            }
        });

        if (!CollectionUtils.isEmpty(savedBsUserInfoEntities)) {
            batchUpdateBsUserInfoData(savedBsUserInfoEntities);
        }
    }

    private Map<String, Long> batchGetUserIdByRegisterErpId(List<ErpIdRegisterDTO> dtoList) {
        long start = System.currentTimeMillis();
        JSONObject responseJ = StrongAccountClient.batchRegisterUserInfoByErpId(dtoList);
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

    private ErpIdRegisterDTO buildErpIdRegisterDTO(BsUserInfoEntity bsUserInfoEntity) {
        return ErpIdRegisterDTO.builder()
                .erpId(bsUserInfoEntity.getErpId())
                .name(bsUserInfoEntity.getUserName())
                .build();
    }

    private void batchProcessBsUserInfoByPhone(Integer size, List<BsUserInfoEntity> phoneBsUserInfoList) {
        List<BsUserInfoEntity> uniquePhoneList = phoneBsUserInfoList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(BsUserInfoEntity::getPhone))), ArrayList::new));
        if (!CollectionUtils.isEmpty(uniquePhoneList)) {
            List<List<BsUserInfoEntity>> uniquePhoneBatchList = Lists.partition(uniquePhoneList, size);
            uniquePhoneBatchList.forEach(bsUserInfoEntities -> batchGetSaveUcUserByBsUserInfoMobile(bsUserInfoEntities));
        }
    }

    private void batchGetSaveUcUserByBsUserInfoMobile(List<BsUserInfoEntity> bsUserInfoEntities) {
        // 构建向用户中台服务的批量注册接口的请求参数
        List<MobileRegisterDTO> mobileRegisterList = bsUserInfoEntities.stream().map(this::buildMobileRegisterDTO)
                .collect(Collectors.toList());
        // 返回批量注册接口结果
        Map<String, Long> mobileRegisterMap = ucUserService.batchGetUserIdByRegisterMobile(mobileRegisterList);
        if (CollectionUtils.isEmpty(mobileRegisterMap)) {
            return;
        }

        // 构建电话号码为key，value为对应医助的Map
        Map<String, BsUserInfoEntity> mobileBsUserInfoMap = bsUserInfoEntities.stream().collect(Collectors.toMap(BsUserInfoEntity::getPhone, Function.identity()));

        List<BsUserInfoEntity> savedBsUserInfoEntities = Lists.newArrayList();

        mobileRegisterMap.forEach((mobile, userId) -> {
            BsUserInfoEntity bsUserInfoEntity = mobileBsUserInfoMap.get(mobile);
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(Long.valueOf(userId))
                    .realName(bsUserInfoEntity.getUserName())
                    .mobile(mobile)
                    .erpId(bsUserInfoEntity.getErpId())
                    .createdBy(GlobalConstant.INIT.intValue())
                    .changedBy(GlobalConstant.INIT.intValue())
                    .build();
            if (userService.saveOrUpdate(ucUserEntity)) {
                BsUserInfoEntity updateBsUserInfoEntity = getUpdateBsUserInfoEntity(ucUserEntity.getId(), bsUserInfoEntity);
                savedBsUserInfoEntities.add(updateBsUserInfoEntity);
            }
        });

        if (!CollectionUtils.isEmpty(savedBsUserInfoEntities)) {
            batchUpdateBsUserInfoData(savedBsUserInfoEntities);
        }
    }

    private void batchUpdateBsUserInfoData(List<BsUserInfoEntity> savedBsUserInfoEntities) {
        // 批量更新bs_user_info表中的uc_user_id
        this.updateBatchById(savedBsUserInfoEntities);
    }

    private MobileRegisterDTO buildMobileRegisterDTO(BsUserInfoEntity bsUserInfoEntity) {
        return MobileRegisterDTO.builder()
                .mobile(bsUserInfoEntity.getPhone())
                .name(bsUserInfoEntity.getUserName())
                .build();
    }

    private void processBsUserInfoByErpId(List<BsUserInfoEntity> erpIdBsUserInfoList) {
        if (!CollectionUtils.isEmpty(erpIdBsUserInfoList)) {
            // 通过电话号码去重
            List<BsUserInfoEntity> uniqueErpIdList = erpIdBsUserInfoList.stream()
                    .filter(b -> StringUtils.isNotEmpty(b.getErpId()))
                    .collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(BsUserInfoEntity::getErpId))), ArrayList::new));
            List<List<BsUserInfoEntity>> uniqueErpIdBatchList = Lists.partition(uniqueErpIdList, 100);

            for (List<BsUserInfoEntity> uniqueErpIdBatch : uniqueErpIdBatchList) {
                List<BsUserInfoEntity> savedBsUserInfoList = Lists.newArrayList();

                uniqueErpIdBatch.forEach(bsUserInfoEntity -> saveUcUserByErpId(savedBsUserInfoList, bsUserInfoEntity));

                if (!CollectionUtils.isEmpty(savedBsUserInfoList)) {
                    batchUpdateBsUserInfoData(savedBsUserInfoList);
                }
            }
        }
    }

    private void processBsUserInfoByPhone(List<BsUserInfoEntity> phoneBsUserInfoList) {
        if (!CollectionUtils.isEmpty(phoneBsUserInfoList)) {
            // 通过电话号码去重
            List<BsUserInfoEntity> uniquePhoneList = phoneBsUserInfoList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(BsUserInfoEntity::getPhone))), ArrayList::new));
            List<List<BsUserInfoEntity>> uniquePhoneBatchList = Lists.partition(uniquePhoneList, 100);

            for (List<BsUserInfoEntity> uniquePhoneBatch : uniquePhoneBatchList) {
                List<BsUserInfoEntity> updateBsUserInfoList = Lists.newArrayList();

                uniquePhoneBatch.forEach(bsUserInfoEntity -> saveUcUserByPhone(updateBsUserInfoList, bsUserInfoEntity));

                if (!CollectionUtils.isEmpty(updateBsUserInfoList)) {
                    batchUpdateBsUserInfoData(updateBsUserInfoList);
                }
            }
        }
    }

    private void saveUcUserByPhone(List<BsUserInfoEntity> updateBsUserInfoList, BsUserInfoEntity bsUserInfoEntity) {
        String mobile = bsUserInfoEntity.getPhone().trim();
        String name = bsUserInfoEntity.getUserName();

        // 根据患者的电话号码远程调用用户中台服务的获取用户信息接口
        String userId = userService.getUserIdByQueryMobile(mobile);
        if (ObjectUtils.isEmpty(userId)) {
            // 根据患者的电话号码远程调用用户中台服务的注册用户信息接口
            userId = userService.getUserIdByRegisterMobile(mobile, name);
        }

        if (ObjectUtils.isEmpty(userId)) {
            log.error("saveUcUserByPhone获取userId失败, mobile={}", mobile);
        } else {
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(Long.valueOf(userId))
                    .realName(name)
                    .mobile(mobile)
                    .erpId(bsUserInfoEntity.getErpId())
                    .createdBy(GlobalConstant.INIT.intValue())
                    .changedBy(GlobalConstant.INIT.intValue())
                    .build();
            if (userService.saveOrUpdate(ucUserEntity)) {
                BsUserInfoEntity updateBsUserInfoEntity = getUpdateBsUserInfoEntity(ucUserEntity.getId(), bsUserInfoEntity);
                updateBsUserInfoList.add(updateBsUserInfoEntity);
            }
        }
    }

    private BsUserInfoEntity getUpdateBsUserInfoEntity(Long userId, BsUserInfoEntity bsUserInfoEntity) {
        Long bsUserInfoId = bsUserInfoEntity.getId();
        bsUserInfoEntity = new BsUserInfoEntity();
        bsUserInfoEntity.setId(bsUserInfoId);
        bsUserInfoEntity.setUcUserId(userId);
        bsUserInfoEntity.setChangedBy(GlobalConstant.INIT + "");
        return bsUserInfoEntity;
    }

    private void saveUcUserByErpId(List<BsUserInfoEntity> savedBsUserInfoList, BsUserInfoEntity bsUserInfoEntity) {
        String erpId = bsUserInfoEntity.getErpId();
        String name = bsUserInfoEntity.getUserName();

        // 根据erpId远程调用用户中台服务的获取用户信息接口
        String userId = queryUserIdByQueryErpId(erpId);
        if (ObjectUtils.isEmpty(userId)) {
            // 根据erpId远程调用用户中台服务的注册用户信息接口
            userId = registerUserInfoByErpId(erpId, name);
        }

        if (ObjectUtils.isEmpty(userId)) {
            log.error("saveUcUserByErpId获取userId失败, erpId={}", erpId);
        } else {
            // 根据用户中台返回的userId构建用户实体，并保存到用户中心的用户表中
            UcUserEntity ucUserEntity = UcUserEntity.builder().id(Long.valueOf(userId))
                    .realName(name)
                    .erpId(erpId)
                    .createdBy(GlobalConstant.INIT.intValue())
                    .changedBy(GlobalConstant.INIT.intValue())
                    .build();
            if (userService.saveOrUpdate(ucUserEntity)) {
                BsUserInfoEntity updateBsUserInfoEntity = getUpdateBsUserInfoEntity(ucUserEntity.getId(), bsUserInfoEntity);
                savedBsUserInfoList.add(updateBsUserInfoEntity);
            }
        }
    }

    /**
     * @description: 通过erpId获取用户id（网络波动时重试3次）
     * @param: erpId
     * @author: Mars
     * @date: 2021/8/30 14:11
     */
    private String queryUserIdByQueryErpId(String erpId) {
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
            log.error("queryUserIdByQueryErpId重试三次后仍然出现网络超时，erpId={}", erpId);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        if (responseJ == null || !responseJ.containsKey("code")) {
            log.error("queryUserIdByQueryErpId查询失败，erpId={}, responseJ={}", erpId, responseJ);
            throw new BusinessException("查询失败");
        }

        JSONObject dataJ = responseJ.getJSONObject("data");
        if (dataJ == null || !dataJ.containsKey("userId")) {
            return null;
        }

        return dataJ.getString("userId");
    }

    /**
     * @description: 通过erpId注册用户，得到用户id（网络波动时重试3次）
     * @param: erpId
     * @param: name
     * @author: Mars
     * @date: 2021/8/30 14:11
     */
    private String registerUserInfoByErpId(String erpId, String name) {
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
                return userInfoJ.getString("userId");
            } catch (Exception e) {
                // 注册出现调用超时时调用查询用户信息接口，确认是否已完成注册
                String userId = this.queryUserIdByQueryErpId(erpId);
                if (userId != null) {
                    return userId;
                }
                count++;
            }
        } while (count <= 2);

        if (count > 2) {
            log.error("registerUserInfoByErpId重试两次后仍然出现网络超时，erpId={}", erpId);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

        return null;
    }

    @Override
    public Long getUcUserIdByBusinessId(Long businessId) {
        Ensure.that(businessId).isNotNull().orThrowParameterException("根据医药代表ID查询用户中心ID，医药代表ID不能为空！");
        return getBaseMapper().getUcUserIdByBusinessId(businessId);
    }

    @Override
    public void resetUcUserData() {
        baseMapper.resetUcUserData();
    }

    @Override
    public void updateAssistant(BsUserInfoEntity bsUserInfoEntity) {
        Ensure.that(bsUserInfoEntity).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(bsUserInfoEntity.getErpId()).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        LambdaUpdateWrapper<BsUserInfoEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(BsUserInfoEntity::getErpId, bsUserInfoEntity.getErpId());
        update(bsUserInfoEntity, wrapper);
    }

    @Override
    public BsUserInfoEntity selectByErpId(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectByErpId(erpId);
    }

    @Override
    public BsUserInfoEntity selectById(Long businessId) {
        Ensure.that(businessId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectById(businessId);
    }

    @Override
    public List<BsUserInfoEntity> selectByIds(List<Long> businessIdList) {
        Ensure.that(businessIdList).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectByIds(businessIdList);
    }

    @Override
    public BsUserInfoEntity selectByUcUserId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectByUcUserId(ucUserId);
    }


    @Override
    public List<BsUserInfoEntity> selectByUcUserIds(List<Long> ucUserIdList) {
        Ensure.that(ucUserIdList).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectByUcUserIds(ucUserIdList);
    }

    @Override
    public BsUserInfoEntity selectByPhone(String phone) {
        Ensure.that(phone).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectByPhone(phone);
    }

    @Override
    public BsUserInfoEntity selectBDByUcDoctorId(Long ucDoctorId) {
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectBDByUcDoctorId(ucDoctorId);
    }

    @Override
    public BsUserInfoEntity selectBDByOldDoctorId(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectBDByOldDoctorId(doctorId);
    }

    @Override
    public List<Integer> selectDoctorIdByBD(List<String> erpIdList) {
        if (CollUtil.isEmpty(erpIdList)) {
            return Lists.newArrayList();
        }
        return getBaseMapper().selectDoctorIdByBD(erpIdList);
    }

    @Override
    public List<DoctotIdInfoVO> selectDoctorUcIdByBD(List<String> erpIdList) {
        if (CollUtil.isEmpty(erpIdList)) {
            return Lists.newArrayList();
        }
        return getBaseMapper().selectDoctorUcIdByBD(erpIdList);
    }

    @Override
    public List<BsUserInfoVO> selectBDByBdName(String bdName) {
        if (StrUtil.isEmpty(bdName)) {
            return null;
        }
        return getBaseMapper().selectBDByBdName(bdName);
    }

    @Override
    public List<String> selectAllEffectiveBdErpId() {
        return getBaseMapper().selectAllEffectiveBdErpId();
    }

    @Override
    public List<Long> selectAllEffectiveBdUcId() {
        return getBaseMapper().selectAllEffectiveBdUcId();
    }

    @Override
    public List<BsUserInfoVO> selectBDByDoctorIds(List<Long> ucDoctorIds) {
        if (CollectionUtils.isEmpty(ucDoctorIds)) {
            return Lists.newArrayList();
        }
        return getBaseMapper().selectBDByUcDoctorIds(ucDoctorIds);
    }

    @Override
    public Long getBdUcUserIdByDoctorId(Long ucDoctorId) {
        Long bdUcUserId = -1L;
        if (Objects.isNull(ucDoctorId)) {
            return bdUcUserId;
        }
        DoctorEntity doctor = doctorService.getDoctorByUcUserId(ucDoctorId);
        if (Objects.isNull(doctor)) {
            return bdUcUserId;
        }
        BsUserDoctorEntity bsUserDoctorEntity = bsUserDoctorSerivce.selectByDoctorId(doctor.getId());
        if (Objects.isNull(bsUserDoctorEntity)) {
            return bdUcUserId;
        }
        BsUserInfoEntity bsUserInfoEntity = this.selectById(bsUserDoctorEntity.getBusinessId());
        return Objects.isNull(bsUserInfoEntity) ? bdUcUserId : bsUserInfoEntity.getUcUserId();
    }

    @Override
    public List<DoctotIdInfoVO> selectDoctorByUcBdIdList(List<Long> ucBdId) {
        if (CollectionUtils.isEmpty(ucBdId)) {
            return Lists.newArrayList();
        }
        return getBaseMapper().selectDoctorByUcBdId(ucBdId);
    }
}
