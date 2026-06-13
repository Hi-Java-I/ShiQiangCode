package com.drstrong.health.user.service.scale.center.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.ConvertDiagnosisDataVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.scaleCenter.*;
import com.drstrong.health.user.config.CustomFormConfig;
import com.drstrong.health.user.constants.ScaleCenterConstant;
import com.drstrong.health.user.dao.ScaleCenterMapper;
import com.drstrong.health.user.dto.PatientDoctorInfoDTO;
import com.drstrong.health.user.dto.UpdateScaleResultProfileDTO;
import com.drstrong.health.user.dto.request.scale.ScaleCenterBaseParam;
import com.drstrong.health.user.dto.request.scale.ScaleCenterResultPageRequest;
import com.drstrong.health.user.entity.DoctorEntity;
import com.drstrong.health.user.entity.PatientEntity;
import com.drstrong.health.user.entity.scale.*;
import com.drstrong.health.user.enums.ScaleCategoryCodeEnum;
import com.drstrong.health.user.enums.ScaleCenterStatusEnum;
import com.drstrong.health.user.enums.ScaleCenterTypeEnum;
import com.drstrong.health.user.enums.ScaleStatusEnum;
import com.drstrong.health.user.remote.CustomFormFillRemotePlus;
import com.drstrong.health.user.remote.PatientRemotePlus;
import com.drstrong.health.user.remote.RecomFeignPlus;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.scale.*;
import com.drstrong.health.user.service.scale.center.IScaleCenterBaseService;
import com.drstrong.health.user.service.scale.center.IScaleCenterService;
import com.drstrong.health.user.service.scale.center.IScaleCenterTreeService;
import com.drstrong.health.user.vo.scale.*;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/9/24 9:40
 * @ClassName: ScaleCenterBaseServiceImpl
 * @Description : 量表中心基础查询服务Impl（SQL相关操作）
 */
@Service
@Slf4j
public class ScaleCenterBaseServiceImpl extends ServiceImpl<ScaleCenterMapper, ScaleCenterEntity> implements IScaleCenterBaseService {

    @Resource
    private IScaleCenterCategoryDictService scaleCenterCategoryDictService;

    @Resource
    private IScaleCenterCategoryService scaleCenterCategoryService;

    @Resource
    private IScaleCenterTreeService scaleCenterTreeService;

    @Resource
    private IScaleCenterDepartmentService scaleCenterDepartmentService;

    @Resource
    private IScaleCenterSendService scaleCenterSendService;

    @Resource
    private IScaleCenterResultService scaleCenterResultService;

    @Resource
    private IScaleCenterTemplateService scaleCenterTemplateService;

    @Resource
    private IScaleCenterService scaleCenterService;

    @Resource
    private IScaleCenterPushDrugService scaleCenterPushDrugService;

    @Resource
    private IScaleCenterDrugSettingService scaleCenterDrugSettingService;

    @Resource
    private IPatientService patientService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private CustomFormFillRemotePlus customFormFillRemotePlus;

    @Resource
    private CustomFormConfig customFormConfig;

    @Resource
    private PatientRemotePlus patientRemotePlus;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Override
    public ScaleCenterEntity queryScaleSimpleInfoById(Long scaleCenterId) {
        if (ObjectUtil.isNull(scaleCenterId)) {
            return null;
        }
        LambdaQueryWrapper<ScaleCenterEntity> wrapper = Wrappers.<ScaleCenterEntity>lambdaQuery()
                .eq(ScaleCenterEntity::getId, scaleCenterId)
                .eq(ScaleCenterEntity::getScaleCenterStatus, ScaleCenterStatusEnum.ENABLE.getValue())
                .eq(ScaleCenterEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.getOne(wrapper);
    }

    @Override
    public List<ScaleCenterEntity> queryScaleSimpleInfoByIds(List<Long> scaleCenterIds, Integer scaleCenterStatus) {
        if (CollectionUtil.isEmpty(scaleCenterIds)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterEntity> wrapper = Wrappers.<ScaleCenterEntity>lambdaQuery()
                .in(ScaleCenterEntity::getId, scaleCenterIds)
                .eq(ObjectUtil.isNotNull(scaleCenterStatus), ScaleCenterEntity::getScaleCenterStatus, scaleCenterStatus)
                .eq(ScaleCenterEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public List<ScaleCenterEntity> queryAllScaleSimpleList(Integer scaleType) {
        if (ObjectUtil.isNull(scaleType)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterEntity> wrapper = Wrappers.<ScaleCenterEntity>lambdaQuery()
                .eq(ScaleCenterEntity::getScaleType, scaleType)
                .eq(ScaleCenterEntity::getScaleCenterStatus, ScaleCenterStatusEnum.ENABLE.getValue())
                .eq(ScaleCenterEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public List<ScaleCenterEntity> queryScaleCenterByNameAndPinyin(Integer roleId, String searchKey) {
        if (StrUtil.isEmpty(searchKey)) {
            return Lists.newArrayList();
        }

        // 将搜索关键词转为大写以匹配数据库存储格式
        String upperSearchKey = searchKey.toUpperCase();

        LambdaQueryWrapper<ScaleCenterEntity> wrapper = Wrappers.<ScaleCenterEntity>lambdaQuery()
                .eq(ScaleCenterEntity::getScaleCenterStatus, ScaleCenterStatusEnum.ENABLE.getValue())
                .eq(ScaleCenterEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .and(qw -> {
                    // 基础搜索条件
                    qw.like(ScaleCenterEntity::getScaleName, upperSearchKey)
                            .or().like(ScaleCenterEntity::getFirstScaleNamePinyin, upperSearchKey)
                            .or().like(ScaleCenterEntity::getFullScaleNamePinyin, upperSearchKey);

                    // 患者端额外条件
                    if (ObjectUtil.equals(AccountTypeEnum.PATIENT.getValue(), roleId)) {
                        qw.or().like(ScaleCenterEntity::getSelfDesignName, upperSearchKey);
                    }
                })
                .orderByDesc(ScaleCenterEntity::getScaleSort);
        return this.list(wrapper);
    }

    @Override
    public ScaleCenterVO queryScaleCenterDetailByScaleCenterId(Long scaleCenterId) {
        if (ObjectUtil.isNull(scaleCenterId)) {
            return null;
        }
        ScaleCenterEntity scaleCenterEntity = this.queryScaleSimpleInfoById(scaleCenterId);
        ScaleCenterVO scaleCenterVO = BeanUtil.copyProperties(scaleCenterEntity, ScaleCenterVO.class);
        if (ObjectUtil.isNull(scaleCenterVO)) {
            return null;
        }
        scaleCenterVO.setScaleUrl(String.format(customFormConfig.getScaleCenterApplicationCustomFormFillDetailUrl(), scaleCenterVO.getScaleId()));
        return scaleCenterVO;
    }

    @Override
    public List<ScaleSimpleVO> queryScaleCenterByCategoryCode(String categoryCode) {
        if (StrUtil.isEmpty(categoryCode)) {
            return Lists.newArrayList();
        }
        List<String> categoryCodeList = Arrays.asList(categoryCode);
        if (ObjectUtil.equals(ScaleCategoryCodeEnum.ALL_TOPIC.getCode(), categoryCode)) {
            // 查询所有的量表信息
            List<ScaleCenterEntity> scaleCenterEntityList = this.queryAllScaleSimpleList(ScaleCenterTypeEnum.NEW_MIDDLE_PLATFORM_SURVEY.getValue());
            if (CollectionUtil.isEmpty(scaleCenterEntityList)) {
                return Lists.newArrayList();
            }
            return scaleCenterTreeService.convertToScaleSimpleVOList(scaleCenterEntityList);
        }
        List<ScaleCategoryVO> scaleCategoryVOList = scaleCenterTreeService.queryScaleCategoryTreeByCategoryCodeList(categoryCodeList, Boolean.TRUE, Boolean.TRUE);
        if (CollectionUtil.isNotEmpty(scaleCategoryVOList)) {
            List<ScaleSimpleVO> scaleSimpleVOList = scaleCenterTreeService.extractAllScalesFromCategoryList(scaleCategoryVOList);
            return scaleSimpleVOList.stream().sorted(Comparator.comparingInt(ScaleSimpleVO::getScaleSort)).distinct().collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    @Override
    public List<ScaleSimpleVO> searchScaleCenterBySearchKey(Integer roleId, String searchKey) {
        if (StrUtil.isEmpty(searchKey)) {
            return Lists.newArrayList();
        }
        // 判断关键字是否匹配主题
        List<ScaleCenterCategoryDictEntity> scaleCenterCategoryDictEntityList = scaleCenterCategoryDictService.queryScaleCategoryDictByCategoryType(ScaleCenterConstant.TOPIC);
        if (CollectionUtil.isNotEmpty(scaleCenterCategoryDictEntityList)) {
            // 匹配主题，按照主题推送对应的量表
            Optional<ScaleCenterCategoryDictEntity> matchedTopicOpt = scaleCenterCategoryDictEntityList.stream()
                    .filter(e -> ObjectUtil.equals(e.getCategoryName(), searchKey))
                    .findFirst();
            if (matchedTopicOpt.isPresent()) {
                String categoryCode = matchedTopicOpt.get().getCategoryCode();
                // 根据主题code获取分类树
                List<ScaleCategoryVO> scaleCategoryVOList = scaleCenterTreeService.queryScaleCategoryTreeByCategoryCodeList(Arrays.asList(categoryCode), Boolean.TRUE, Boolean.TRUE);
                // 提取所有量表
                List<ScaleSimpleVO> scaleSimpleVOList = scaleCenterTreeService.extractAllScalesFromCategoryList(scaleCategoryVOList);
                return scaleSimpleVOList.stream().sorted(Comparator.comparingInt(ScaleSimpleVO::getScaleSort)).collect(Collectors.toList());
            }
        }
        // 不匹配主题，则按量表名称、拼音、首字母搜索
        List<ScaleCenterEntity> scaleCenterEntityList = this.queryScaleCenterByNameAndPinyin(roleId, searchKey);
        return scaleCenterTreeService.convertToScaleSimpleVOList(scaleCenterEntityList);
    }

    @Override
    public List<ScaleSimpleVO> searchScaleCenterByDepartmentId(Long departmentId) {
        if (ObjectUtil.isNull(departmentId)) {
            return Lists.newArrayList();
        }
        List<ScaleCenterDepartmentEntity> scaleCenterDepartmentEntityList = scaleCenterDepartmentService.queryScaleCenterDepartmentByAppTypeAndDepartmentId(AccountTypeEnum.DOCTOR.getValue(), departmentId);
        if (CollectionUtil.isEmpty(scaleCenterDepartmentEntityList)) {
            return Lists.newArrayList();
        }
        List<Long> scaleCenterIdList = scaleCenterDepartmentEntityList.stream().map(ScaleCenterDepartmentEntity::getScaleCenterId).distinct().collect(Collectors.toList());
        List<ScaleCenterEntity> scaleCenterEntityList = this.queryScaleSimpleInfoByIds(scaleCenterIdList, ScaleCenterStatusEnum.ENABLE.getValue());
        scaleCenterEntityList = scaleCenterEntityList.stream().sorted(Comparator.comparingInt(ScaleCenterEntity::getScaleSort)).collect(Collectors.toList());
        return scaleCenterTreeService.convertToScaleSimpleVOList(scaleCenterEntityList);
    }

    @Override
    public Map<Long, List<ScaleSimpleVO>> queryScaleSimpleVOMapByDepartmentIdList(List<Long> departmentIdList) {
        if (CollectionUtil.isEmpty(departmentIdList)) {
            return Maps.newHashMap();
        }
        List<ScaleCenterDepartmentEntity> scaleCenterDepartmentEntityList = scaleCenterDepartmentService.queryScaleCenterDepartmentByAppTypeAndDepartmentIdList(AccountTypeEnum.DOCTOR.getValue(), departmentIdList);
        if (CollectionUtil.isEmpty(scaleCenterDepartmentEntityList)) {
            return Maps.newHashMap();
        }
        // 获取量表中心ID
        List<Long> scaleCenterIdList = scaleCenterDepartmentEntityList.stream().map(ScaleCenterDepartmentEntity::getScaleCenterId).distinct().collect(Collectors.toList());
        // 排序
        List<ScaleCenterEntity> scaleCenterEntityList = this.queryScaleSimpleInfoByIds(scaleCenterIdList, ScaleCenterStatusEnum.ENABLE.getValue());
        scaleCenterEntityList = scaleCenterEntityList.stream().sorted(Comparator.comparingInt(ScaleCenterEntity::getScaleSort)).collect(Collectors.toList());
        // 查询详情
        List<ScaleSimpleVO> scaleSimpleVOList = scaleCenterTreeService.convertToScaleSimpleVOList(scaleCenterEntityList);
        // 创建量表中心ID到ScaleSimpleVO的映射，便于快速查找
        Map<Long, ScaleSimpleVO> scaleCenterIdToVOMap = scaleSimpleVOList.stream().collect(Collectors.toMap(ScaleSimpleVO::getScaleCenterId, Function.identity(), (v1, v2) -> v1));

        // 按部门ID分组构建结果映射
        Map<Long, List<ScaleSimpleVO>> resultMap = new HashMap<>();

        for (ScaleCenterDepartmentEntity scaleCenterDepartmentEntity : scaleCenterDepartmentEntityList) {
            Long departmentId = scaleCenterDepartmentEntity.getDepartmentId();
            Long scaleCenterId = scaleCenterDepartmentEntity.getScaleCenterId();

            ScaleSimpleVO scaleSimpleVO = scaleCenterIdToVOMap.get(scaleCenterId);
            if (ObjectUtil.isNotNull(scaleSimpleVO)) {
                resultMap.computeIfAbsent(departmentId, k -> new ArrayList<>()).add(scaleSimpleVO);
            }
        }

        // 对每个部门的量表列表按排序字段进行排序
        for (List<ScaleSimpleVO> scaleList : resultMap.values()) {
            scaleList.sort(Comparator.comparingInt(ScaleSimpleVO::getScaleSort));
        }

        return resultMap;
    }

    @Override
    public Map<Long, List<Long>> queryDepartmentIdByScaleCenterIds(List<Long> scaleCenterIdList) {
        if (CollectionUtil.isEmpty(scaleCenterIdList)) {
            return Maps.newHashMap();
        }
        List<ScaleCenterDepartmentEntity> scaleCenterDepartmentEntityList = scaleCenterDepartmentService.queryDepartmentByAppTypeAndScaleCenterIds(AccountTypeEnum.DOCTOR.getValue(), scaleCenterIdList);
        if (CollectionUtil.isEmpty(scaleCenterDepartmentEntityList)) {
            return Maps.newHashMap();
        }
        return scaleCenterDepartmentEntityList.stream()
                .collect(Collectors.groupingBy(
                        ScaleCenterDepartmentEntity::getScaleCenterId,
                        Collectors.mapping(
                                ScaleCenterDepartmentEntity::getDepartmentId,
                                Collectors.toList()
                        )
                ));
    }

    @Override
    public List<ScaleSimpleVO> queryScaleSimpleListByIds(List<Long> scaleCenterIdList, Integer scaleCenterStatus) {
        if (CollectionUtil.isEmpty(scaleCenterIdList)) {
            return Lists.newArrayList();
        }
        List<ScaleCenterEntity> scaleCenterEntityList = this.queryScaleSimpleInfoByIds(scaleCenterIdList, scaleCenterStatus);
        return scaleCenterTreeService.convertToScaleSimpleVOList(scaleCenterEntityList);
    }

    @Override
    public List<ScaleSimpleVO> queryScaleCenterSendListByUserTypeAndUcUserId(Integer appType, Long ucUserId) {
        if (ObjectUtil.isNull(ucUserId)) {
            return Lists.newArrayList();
        }
        // 按照发送人查询发送记录数据
        List<ScaleCenterSendEntity> scaleCenterSendEntityList = scaleCenterSendService.queryScaleCenterBySendUserTypeAndSendUserId(appType, ucUserId);
        if (CollectionUtil.isEmpty(scaleCenterSendEntityList)) {
            return Lists.newArrayList();
        }

        // 按scaleCenterId分组，统计每个分组的记录数量（发送次数）
        Map<Long, Long> countMap = scaleCenterSendEntityList.stream().collect(Collectors.groupingBy(ScaleCenterSendEntity::getScaleCenterId, Collectors.counting()));

        // 获取所有的scaleCenterId，不需要排序
        List<Long> scaleCenterIdList = new ArrayList<>(countMap.keySet());

        // 查询结果
        List<ScaleSimpleVO> result = this.queryScaleSimpleListByIds(scaleCenterIdList, ScaleCenterStatusEnum.ENABLE.getValue());

        // 为每个VO设置发送次数
        if (CollectionUtil.isNotEmpty(result)) {
            result.forEach(vo -> {
                Long sendCount = countMap.get(vo.getScaleCenterId());
                if (sendCount != null) {
                    // 赋值发送次数
                    vo.setSendCount(sendCount.intValue());
                }
            });
        }

        return result;
    }

    @Override
    public ScaleSimpleVO queryScaleSimpleByScaleTypeAndScaleId(Integer scaleType, Long scaleId) {
        if (ObjectUtil.isNull(scaleType) || ObjectUtil.isNull(scaleId)) {
            return null;
        }
        ScaleCenterEntity scaleCenterEntity = this.queryScaleCenterByScaleTypeAndScaleId(scaleType, scaleId);
        return scaleCenterTreeService.convertToScaleSimpleVO(scaleCenterEntity);
    }

    private ScaleCenterEntity queryScaleCenterByScaleTypeAndScaleId(Integer scaleType, Long scaleId) {
        return this.getOne(Wrappers.<ScaleCenterEntity>lambdaQuery()
                .eq(ScaleCenterEntity::getScaleType, scaleType)
                .eq(ScaleCenterEntity::getScaleId, scaleId)
                .eq(ScaleCenterEntity::getScaleCenterStatus, ScaleCenterStatusEnum.ENABLE.getValue())
                .eq(ScaleCenterEntity::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public List<ScaleCenterSendVO> queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(ScaleCenterBaseParam scaleCenterBaseParam) {
        if (ObjectUtil.isNull(scaleCenterBaseParam) || CollectionUtil.isEmpty(scaleCenterBaseParam.getScaleCenterIdList())) {
            return Lists.newArrayList();
        }
        if (ObjectUtil.isNotNull(scaleCenterBaseParam.getPatientId()) && ObjectUtil.isNull(scaleCenterBaseParam.getUcPatientId())) {
            // 查询患者用户中心ID
            Long patientId = scaleCenterBaseParam.getPatientId();
            PatientEntity patientEntity = patientService.getById(patientId);
            if (ObjectUtil.isNotNull(patientEntity)) {
                scaleCenterBaseParam.setUcPatientId(patientEntity.getUcUserId());
            }
        }
        if (ObjectUtil.isNotNull(scaleCenterBaseParam.getDoctorId()) && ObjectUtil.isNull(scaleCenterBaseParam.getUcDoctorId())) {
            // 查询医生用户中心ID
            Long doctorId = scaleCenterBaseParam.getDoctorId();
            DoctorEntity doctorEntity = doctorService.getById(doctorId);
            if (ObjectUtil.isNotNull(doctorEntity)) {
                scaleCenterBaseParam.setUcDoctorId(doctorEntity.getUcUserId());
            }
        }
        Long ucPatientId = scaleCenterBaseParam.getUcPatientId();
        Long ucDoctorId = scaleCenterBaseParam.getUcDoctorId();
        if (ObjectUtil.isNull(ucPatientId) || ObjectUtil.isNull(ucDoctorId)) {
            return Lists.newArrayList();
        }
        // 根据医患关系、量表中心ID查询量表发送记录
        List<ScaleCenterSendEntity> scaleCenterSendEntityList = scaleCenterSendService.queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(scaleCenterBaseParam.getScaleCenterIdList(), 
                AccountTypeEnum.DOCTOR.getValue(), ucDoctorId, AccountTypeEnum.PATIENT.getValue(), ucPatientId);
        Map<Long, List<ScaleCenterSendEntity>> scaleCenterSendMap = scaleCenterSendEntityList.stream().collect(Collectors.groupingBy(ScaleCenterSendEntity::getScaleCenterId));
        // 找出每个量表中心最近的一条记录并转换为VO
        if (MapUtil.isEmpty(scaleCenterSendMap)) {
            return Lists.newArrayList();
        }
        return scaleCenterSendMap.values().stream()
                .map(entityList -> {
                    // 按创建时间降序排序，取第一条（最近的一条）
                    return entityList.stream()
                            .max(Comparator.comparing(ScaleCenterSendEntity::getCreatedAt)
                                    // 如果时间相同，按ID排序
                                    .thenComparing(ScaleCenterSendEntity::getId))
                            .orElse(null);
                })
                .filter(ObjectUtil::isNotNull)
                .map(this::convertScaleCenterSendEntityToVO)
                .collect(Collectors.toList());
    }

    /**
     * 将实体转换为VO
     */
    private ScaleCenterSendVO convertScaleCenterSendEntityToVO(ScaleCenterSendEntity entity) {
        if (ObjectUtil.isNull(entity)) {
            return null;
        }
        ScaleCenterSendVO vo = new ScaleCenterSendVO();
        vo.setScaleCenterId(entity.getScaleCenterId());
        vo.setSendUserType(entity.getSendUserType());
        vo.setSendUserId(entity.getSendUserId());
        vo.setReceiveUserType(entity.getReceiveUserType());
        vo.setReceiveUserId(entity.getReceiveUserId());
        vo.setSendTime(entity.getCreatedAt());
        return vo;
    }

    @Override
    public ScaleCenterSendRecordVO pushScaleCenter(ScaleCenterSendVO scaleCenterSendVO) {
        log.info("推送量表中心量表入参 scaleCenterSendVO:{}", JSONObject.toJSONString(scaleCenterSendVO));
        if (ObjectUtil.isNull(scaleCenterSendVO) || ObjectUtil.isNull(scaleCenterSendVO.getScaleCenterId())) {
            return null;
        }
        // 查询对应的量表中心模板ID
        Long scaleCenterId = scaleCenterSendVO.getScaleCenterId();
        ScaleCenterVO scaleCenterVO = this.queryScaleCenterDetailByScaleCenterId(scaleCenterId);
        if (ObjectUtil.isNull(scaleCenterVO)) {
            log.error("查询量表中心详情error，scaleCenterId:{}", scaleCenterId);
            return null;
        }
        // 校验赋值ucId
        if (ObjectUtil.isNotNull(scaleCenterSendVO.getDoctorId()) && ObjectUtil.isNull(scaleCenterSendVO.getUcDoctorId())) {
            DoctorEntity doctorEntity = doctorService.getById(scaleCenterSendVO.getDoctorId());
            if (ObjectUtil.isNotNull(doctorEntity)) {
                scaleCenterSendVO.setUcDoctorId(doctorEntity.getUcUserId());
            }
        }
        if (ObjectUtil.isNotNull(scaleCenterSendVO.getPatientId()) && ObjectUtil.isNull(scaleCenterSendVO.getUcPatientId())) {
            PatientEntity patientEntity = patientService.getById(scaleCenterSendVO.getPatientId());
            if (ObjectUtil.isNotNull(patientEntity)) {
                scaleCenterSendVO.setUcPatientId(patientEntity.getUcUserId());
            }
        }
        //初始化一份空的表单内容
        FormFillAddRequest formFillAddRequest = new FormFillAddRequest()
                .setFormId(scaleCenterVO.getScaleId())
                .setFormVersion(scaleCenterSendVO.getScaleCenterVersion());
        formFillAddRequest.setFillJson("{}");
        FormFillResponse response = customFormFillRemotePlus.saveFormFill(formFillAddRequest);
        // 保存推送记录
        ScaleCenterSendEntity scaleCenterSendEntity = new ScaleCenterSendEntity()
                .setScaleCenterId(scaleCenterSendVO.getScaleCenterId())
                .setSendUserType(scaleCenterSendVO.getSendUserType())
                .setSendUserId(scaleCenterSendVO.getSendUserId())
                .setReceiveUserType(scaleCenterSendVO.getReceiveUserType())
                .setReceiveUserId(scaleCenterSendVO.getReceiveUserId())
                .setScaleResultId(response.getId())
                .setUcDoctorId(scaleCenterSendVO.getUcDoctorId())
                .setUcPatientId(scaleCenterSendVO.getUcPatientId())
                .setCreatedBy(scaleCenterSendVO.getSendUserId())
                .setCreatedAt(new Date());
        scaleCenterSendService.save(scaleCenterSendEntity);

        // 初始化结果记录（未填写）
        PatientDoctorInfoDTO patientDoctorInfoDTO = getPatientDoctorInfo(scaleCenterSendVO.getDoctorId(), scaleCenterSendVO.getPatientId());

        ScaleCenterResultEntity scaleCenterResultEntity = new ScaleCenterResultEntity()
                .setScaleCenterId(scaleCenterSendVO.getScaleCenterId())
                .setScaleResultId(response.getId())
                .setWritingUserType(scaleCenterSendVO.getReceiveUserType())
                .setWritingUserId(scaleCenterSendVO.getReceiveUserId())
                .setWritingProfileId(patientDoctorInfoDTO.getPatientProfileId())
                .setWritingName(patientDoctorInfoDTO.getPatientProfileName())
                .setWritingFirstNamePinyin(patientDoctorInfoDTO.getPatientProfileFirstNamePinyin())
                .setUcDoctorId(scaleCenterSendVO.getUcDoctorId())
                .setUcPatientId(scaleCenterSendVO.getUcPatientId())
                .setCreatedBy(scaleCenterSendVO.getSendUserId());
        if (ObjectUtil.isNotNull(scaleCenterSendVO.getAdPlanId())) {
            scaleCenterResultEntity.setExtraInfo(ScaleCenterResultEntity.ExtraInfo.builder()
                    .adPlanId(scaleCenterSendVO.getAdPlanId())
                    .build());
        }
        scaleCenterResultService.save(scaleCenterResultEntity);

        ScaleCenterSendRecordVO scaleCenterSendRecordVO = BeanUtil.copyProperties(scaleCenterSendEntity, ScaleCenterSendRecordVO.class);
        scaleCenterSendRecordVO.setScaleId(scaleCenterVO.getScaleId());
        return scaleCenterSendRecordVO;
    }

    private PatientDoctorInfoDTO getPatientDoctorInfo(Long doctorId, Long patientId) {
        doctorId = ObjectUtil.defaultIfNull(doctorId, 0L);

        if (ObjectUtil.isNull(patientId)) {
            log.info("患者信息为空, 填写失败, doctorId:{}, patientId:{}", doctorId, patientId);
            throw new BusinessException("患者信息为空，填写失败");
        }

        // 获取患者信息
        PatientEntity patientEntity = patientService.getById(patientId);
        if (ObjectUtil.isNull(patientEntity)) {
            log.error("患者信息查询不到, doctorId:{}, patientId:{}", doctorId, patientId);
            throw new BusinessException("患者信息查询不到");
        }

        // 获取医生信息
        DoctorEntity doctorEntity = doctorService.getById(doctorId);
        Long ucDoctorId = ObjectUtil.isNull(doctorEntity) || ObjectUtil.isNull(doctorEntity.getUcUserId()) ? 0L : doctorEntity.getUcUserId();
        Long ucPatientId = patientEntity.getUcUserId();

        // 获取就诊人信息
        PatientProfileBusinessDTO profileBusinessDTO = new PatientProfileBusinessDTO();
        profileBusinessDTO.setUcDoctorId(ucDoctorId);
        profileBusinessDTO.setUcPatientId(ucPatientId);
        profileBusinessDTO.setSortType(PatientProfileBusinessDTO.SORT_TYPE_DEFAULT);

        PatientProfileCommonVO patientProfileInfo = patientRemotePlus.getBusinessPatientProfileInfo(profileBusinessDTO);
        if (ObjectUtil.isNull(patientProfileInfo)) {
            log.error("查询不到就诊人信息, doctorId:{}, patientId:{}", doctorId, patientId);
            throw new BusinessException("查询不到就诊人信息");
        }

        return PatientDoctorInfoDTO.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .patientProfileId(patientProfileInfo.getPatientProfileId())
                .patientProfileName(patientProfileInfo.getPatientProfileName())
                .patientProfileFirstNamePinyin(PinyinUtil.getFirstLetter(patientProfileInfo.getPatientProfileName(), "").toUpperCase())
                .build();
    }

    @Override
    public ScaleCenterSendRecordVO queryScaleCenterSendById(Long id) {
        ScaleCenterSendEntity scaleCenterSendEntity = scaleCenterSendService.getById(id);
        return BeanUtil.copyProperties(scaleCenterSendEntity, ScaleCenterSendRecordVO.class);
    }

    @Override
    public List<ScaleCenterResultVO> queryScaleCenterResultByResultIds(List<Long> resultIdList) {
        if (CollectionUtil.isEmpty(resultIdList)) {
            return Lists.newArrayList();
        }
        List<ScaleCenterResultEntity> scaleCenterResultEntityList = scaleCenterResultService.queryScaleResultByScaleResultIdList(resultIdList);
        if (CollectionUtil.isEmpty(scaleCenterResultEntityList)) {
            return Lists.newArrayList();
        }
        List<Long> scaleCenterIdList = scaleCenterResultEntityList.stream().map(ScaleCenterResultEntity::getScaleCenterId).distinct().collect(Collectors.toList());
        // 通过量表中心查询详情
        List<ScaleSimpleVO> scaleSimpleVOList = this.queryScaleSimpleListByIds(scaleCenterIdList, null);
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            return Lists.newArrayList();
        }
        Map<Long, ScaleSimpleVO> scaleSimpleMap = scaleSimpleVOList.stream().collect(Collectors.toMap(ScaleSimpleVO::getScaleCenterId, dto -> dto, (v1, v2) -> v1));
        if (MapUtil.isEmpty(scaleSimpleMap)) {
            return Lists.newArrayList();
        }
        // 处理新量表中心结构
        List<ScaleCenterResultVO> newResultVOList = new ArrayList<>();
        scaleCenterResultEntityList.forEach(scaleCenterResultEntity -> {
            ScaleCenterResultVO scaleCenterResultVO = BeanUtil.copyProperties(scaleCenterResultEntity, ScaleCenterResultVO.class);

            // 赋值量表基本信息
            ScaleSimpleVO scaleSimpleVO = scaleSimpleMap.get(scaleCenterResultEntity.getScaleCenterId());
            scaleCenterResultVO.setScaleId(scaleSimpleVO.getScaleId());
            scaleCenterResultVO.setScaleType(scaleSimpleVO.getScaleType());
            scaleCenterResultVO.setScaleName(scaleSimpleVO.getScaleName());
            scaleCenterResultVO.setSelfDesignName(scaleSimpleVO.getSelfDesignName());

            newResultVOList.add(scaleCenterResultVO);
        });
        return newResultVOList;
    }

    @Override
    public List<ScaleCenterResultVO> queryScaleCenterResultByNameAndFirstPinyin(String keyStr) {
        if (StrUtil.isEmpty(keyStr)) {
            return Lists.newArrayList();
        }
        List<ScaleCenterResultEntity> scaleCenterResultEntityList = scaleCenterResultService.queryScaleResultByWritingNameAndFirstPinyin(keyStr);
        return BeanUtil.copyToList(scaleCenterResultEntityList, ScaleCenterResultVO.class);
    }

    @Override
    public List<ScaleSimpleVO> queryScaleCenterByScaleTypeAndScaleIdList(ScaleCenterBaseParam scaleCenterBaseParam) {
        if (ObjectUtil.isNull(scaleCenterBaseParam) || CollectionUtil.isEmpty(scaleCenterBaseParam.getScaleIdList())
                || ObjectUtil.isNull(scaleCenterBaseParam.getScaleType())) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterEntity> wrapper = Wrappers.<ScaleCenterEntity>lambdaQuery()
                .eq(ScaleCenterEntity::getScaleType, scaleCenterBaseParam.getScaleType())
                .in(ScaleCenterEntity::getScaleId, scaleCenterBaseParam.getScaleIdList())
                .eq(ScaleCenterEntity::getScaleCenterStatus, ScaleCenterStatusEnum.ENABLE.getValue())
                .eq(ScaleCenterEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<ScaleCenterEntity> scaleCenterEntityList = this.list(wrapper);
        if (CollectionUtil.isEmpty(scaleCenterEntityList)) {
            return Lists.newArrayList();
        }
        return scaleCenterTreeService.convertToScaleSimpleVOList(scaleCenterEntityList);
    }

    @Override
    public PageResult<ScaleCenterResultVO> queryScaleCenterResultPageByUcPatientIdAndUcDoctorId(ScaleCenterResultPageRequest request) {
        if (ObjectUtil.isNull(request) || ObjectUtil.isNull(request.getUcPatientId())) {
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
        }
        LambdaQueryWrapper<ScaleCenterResultEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ScaleCenterResultEntity::getUcPatientId, request.getUcPatientId())
                .eq(ObjectUtil.isNotNull(request.getUcDoctorId()), ScaleCenterResultEntity::getUcDoctorId, request.getUcDoctorId())
                // 就诊人查询
                .in(CollectionUtil.isNotEmpty(request.getPatientProfileIdList()), ScaleCenterResultEntity::getWritingProfileId, request.getPatientProfileIdList())
                .in(CollectionUtil.isNotEmpty(request.getStatusList()), ScaleCenterResultEntity::getScaleStatus, request.getStatusList())
                .eq(ScaleCenterResultEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ScaleCenterResultEntity::getCreatedAt);

        // 执行分页查询
        Page<ScaleCenterResultEntity> page = new Page<>(request.getPageNo(), request.getPageSize());
        Page<ScaleCenterResultEntity> resultPage = scaleCenterResultService.getBaseMapper().selectPage(page, queryWrapper);

        if (CollectionUtil.isEmpty(resultPage.getRecords())) {
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
        }
        List<Long> scaleCenterIdList = resultPage.getRecords().stream().map(ScaleCenterResultEntity::getScaleCenterId).distinct().collect(Collectors.toList());
        // 通过量表中心查询详情
        List<ScaleSimpleVO> scaleSimpleVOList = this.queryScaleSimpleListByIds(scaleCenterIdList, null);
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
        }
        Map<Long, ScaleSimpleVO> scaleSimpleMap = scaleSimpleVOList.stream().collect(Collectors.toMap(ScaleSimpleVO::getScaleCenterId, dto -> dto, (v1, v2) -> v1));
        if (MapUtil.isEmpty(scaleSimpleMap)) {
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
        }
        // 查询发送详情（通过结果ID）
        List<Long> scaleResultIdList = resultPage.getRecords().stream().map(ScaleCenterResultEntity::getScaleResultId).distinct().collect(Collectors.toList());
        List<ScaleCenterSendEntity> scaleCenterSendEntityList = scaleCenterSendService.queryScaleCenterSendListByScaleResultIds(scaleResultIdList);
        if (CollectionUtil.isEmpty(scaleCenterSendEntityList)) {
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
        }
        Map<Long, ScaleCenterSendEntity> scaleCenterSendMap = scaleCenterSendEntityList.stream().collect(Collectors.toMap(ScaleCenterSendEntity::getScaleResultId, dto -> dto, (v1, v2) -> v1));
        if (MapUtil.isEmpty(scaleCenterSendMap)) {
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
        }
        // 处理新量表中心结构
        List<ScaleCenterResultVO> newResultVOList = new ArrayList<>();
        resultPage.getRecords().forEach(scaleCenterResultEntity -> {
            ScaleCenterResultVO scaleCenterResultVO = BeanUtil.copyProperties(scaleCenterResultEntity, ScaleCenterResultVO.class);

            if (ObjectUtil.equals(ScaleStatusEnum.WRITE.getValue(), scaleCenterResultEntity.getScaleStatus())) {
                // 已填写的情况下，赋值对应的填写时间
                scaleCenterResultVO.setWritingAt(scaleCenterResultEntity.getChangedAt());
            }

            // 赋值量表基本信息
            ScaleSimpleVO scaleSimpleVO = scaleSimpleMap.get(scaleCenterResultEntity.getScaleCenterId());
            scaleCenterResultVO.setScaleId(scaleSimpleVO.getScaleId());
            scaleCenterResultVO.setScaleType(scaleSimpleVO.getScaleType());
            scaleCenterResultVO.setScaleName(scaleSimpleVO.getScaleName());
            scaleCenterResultVO.setSelfDesignName(scaleSimpleVO.getSelfDesignName());

            // 赋值量表发送信息
            ScaleCenterSendEntity scaleCenterSendEntity = scaleCenterSendMap.get(scaleCenterResultEntity.getScaleResultId());
            if (ObjectUtil.isNotNull(scaleCenterSendEntity)) {
                scaleCenterResultVO.setSendUserType(scaleCenterSendEntity.getSendUserType());
                scaleCenterResultVO.setSendUserId(scaleCenterSendEntity.getSendUserId());
                scaleCenterResultVO.setSendAt(scaleCenterSendEntity.getCreatedAt());
            } else {
                return;
            }

            newResultVOList.add(scaleCenterResultVO);
        });

        return new PageResult<>(newResultVOList, (int) resultPage.getTotal(), request.getPageNo(), request.getPageSize());
    }

    @Override
    public void updateScaleCenterResultProfileInfo(UpdateScaleResultProfileDTO updateScaleResultProfileDTO) {
        log.info("回填修改量表结果就诊人信息，入参 dto:{}", JSONObject.toJSONString(updateScaleResultProfileDTO));
        if (ObjectUtil.isNull(updateScaleResultProfileDTO) || ObjectUtil.isNull(updateScaleResultProfileDTO.getScaleResultId())
                || ObjectUtil.isNull(updateScaleResultProfileDTO.getPatientProfileId())) {
            return;
        }
        // 查询填写记录（提交后是已填写状态）
        ScaleCenterResultEntity scaleCenterResultEntity = scaleCenterResultService.queryScaleResultByScaleResultIdAndStatus(updateScaleResultProfileDTO.getScaleResultId(), ScaleStatusEnum.WRITE.getValue());
        if (ObjectUtil.isNull(scaleCenterResultEntity)) {
            log.error("查询不到患者提交的量表结果数据, scaleResultId:{}", updateScaleResultProfileDTO.getScaleResultId());
            return;
        }
        // 查询购买就诊人信息
        List<PatientProfileCommonVO> patientProfileCommonVOList = patientRemotePlus.listPatientProfileInfo(Collections.singletonList(updateScaleResultProfileDTO.getPatientProfileId()));
        if (CollectionUtil.isEmpty(patientProfileCommonVOList)) {
            log.error("查询不到购买人（就诊人）信息, patientProfileId:{}", updateScaleResultProfileDTO.getPatientProfileId());
            return;
        }
        PatientProfileCommonVO patientProfileCommonVO = patientProfileCommonVOList.get(0);
        scaleCenterResultEntity.setWritingProfileId(patientProfileCommonVO.getPatientProfileId());
        scaleCenterResultEntity.setWritingName(patientProfileCommonVO.getPatientProfileName());
        scaleCenterResultEntity.setWritingFirstNamePinyin(PinyinUtil.getFirstLetter(patientProfileCommonVO.getPatientProfileName(), "").toUpperCase());
        scaleCenterResultService.updateById(scaleCenterResultEntity);
    }

    @Override
    public void importScaleCenterTemplateExcel(List<ImportScaleCenterTemplateVO> importScaleCenterTemplateVOList) {
        log.info("批量导入量表模板，入参:{}", JSONObject.toJSONString(importScaleCenterTemplateVOList));
        if (CollectionUtil.isEmpty(importScaleCenterTemplateVOList)) {
            return;
        }
        List<ScaleCenterTemplateEntity> scaleCenterTemplateEntityList = new ArrayList<>();
        for (ImportScaleCenterTemplateVO importScaleCenterTemplateVO : importScaleCenterTemplateVOList) {
            ScaleCenterTemplateEntity scaleCenterTemplateEntity = new ScaleCenterTemplateEntity();
            if (ObjectUtil.isNotNull(importScaleCenterTemplateVO.getId())) {
                scaleCenterTemplateEntity.setId(importScaleCenterTemplateVO.getId());
            }
            scaleCenterTemplateEntity.setTemplateId(importScaleCenterTemplateVO.getTemplateId());
            scaleCenterTemplateEntity.setTemplateName(importScaleCenterTemplateVO.getTemplateName());
            scaleCenterTemplateEntity.setTemplateUrl(importScaleCenterTemplateVO.getTemplateUrl());
            scaleCenterTemplateEntity.setTemplateDescription(importScaleCenterTemplateVO.getTemplateDesc());
            scaleCenterTemplateEntityList.add(scaleCenterTemplateEntity);
        }
        scaleCenterTemplateService.saveOrUpdateBatch(scaleCenterTemplateEntityList);
    }

    @Override
    public void importScaleCenterExcel(List<ImportScaleCenterVO> importScaleCenterVOList) {
        log.info("批量导入量表数据，入参:{}", JSONObject.toJSONString(importScaleCenterVOList));
        if (CollectionUtil.isEmpty(importScaleCenterVOList)) {
            return;
        }
        List<ScaleCenterEntity> scaleCenterEntityList = new ArrayList<>();
        for (ImportScaleCenterVO importScaleCenterVO : importScaleCenterVOList) {
            ScaleCenterEntity scaleCenterEntity = new ScaleCenterEntity();
            if (ObjectUtil.isNotNull(importScaleCenterVO.getId())) {
                scaleCenterEntity.setId(importScaleCenterVO.getId());
            }
            scaleCenterEntity.setScaleType(importScaleCenterVO.getScaleType());
            scaleCenterEntity.setScaleId(importScaleCenterVO.getScaleId());
            scaleCenterEntity.setScaleName(importScaleCenterVO.getScaleName());
            scaleCenterEntity.setScaleIntroduction(importScaleCenterVO.getScaleIntroduction());
            scaleCenterEntity.setScaleSubtitle(importScaleCenterVO.getScaleSubTitle());
            scaleCenterEntity.setScaleCoverImg(importScaleCenterVO.getScaleCoverUrl());
            scaleCenterEntity.setScaleSort(importScaleCenterVO.getScaleSort());
            scaleCenterEntity.setSelfDesignName(importScaleCenterVO.getScaleSelfDesignName());
            scaleCenterEntity.setScaleUsageCount(importScaleCenterVO.getScaleUsageCount());
            scaleCenterEntity.setScaleQuestionNum(importScaleCenterVO.getScaleQuestionNum());
            scaleCenterEntity.setFirstScaleNamePinyin(PinyinUtil.getFirstLetter(importScaleCenterVO.getScaleName(), "").toUpperCase());
            scaleCenterEntity.setFullScaleNamePinyin(PinyinUtil.getPinyin(importScaleCenterVO.getScaleName(), "").toUpperCase());
            scaleCenterEntityList.add(scaleCenterEntity);
        }
        scaleCenterService.saveOrUpdateBatch(scaleCenterEntityList);
    }

    @Override
    public void importScaleCenterCategoryExcel(List<ImportScaleCenterCategoryVO> importScaleCenterCategoryVOList) {
        log.info("批量导入量表分类数据，入参:{}", JSONObject.toJSONString(importScaleCenterCategoryVOList));
        if (CollectionUtil.isEmpty(importScaleCenterCategoryVOList)) {
            return;
        }
        List<ScaleCenterCategoryEntity> scaleCenterCategoryEntityList = new ArrayList<>();

        // 查询所有的分类
        List<ScaleCenterCategoryDictEntity> scaleCenterCategoryDictEntityList = scaleCenterCategoryDictService.queryAllScaleCenterCategoryList();
        if (CollectionUtil.isEmpty(scaleCenterCategoryDictEntityList)) {
            log.info("查询不到分类字典数据");
            return;
        }
        Map<String, ScaleCenterCategoryDictEntity> scaleCenterCategoryDictEntityMap = scaleCenterCategoryDictEntityList.stream().collect(Collectors.toMap(ScaleCenterCategoryDictEntity::getCategoryName, v -> v));

        // 查询所有量表
        List<ScaleCenterEntity> scaleCenterEntityList = scaleCenterService.queryAllScaleCenterList();
        if (CollectionUtil.isEmpty(scaleCenterEntityList)) {
            log.info("查询不到量表数据");
            return;
        }
        Map<String, ScaleCenterEntity> scaleCenterEntityMap = scaleCenterEntityList.stream().collect(Collectors.toMap(ScaleCenterEntity::getScaleName, v -> v));

        for (ImportScaleCenterCategoryVO importScaleCenterCategoryVO : importScaleCenterCategoryVOList) {
            ScaleCenterCategoryEntity scaleCenterCategoryEntity = new ScaleCenterCategoryEntity();
            ScaleCenterCategoryDictEntity scaleCenterCategoryDictEntity = scaleCenterCategoryDictEntityMap.get(importScaleCenterCategoryVO.getCategoryName());
            if (ObjectUtil.isNull(scaleCenterCategoryDictEntity)) {
                log.info("查询不到分类字典数据");
                continue;
            }
            ScaleCenterEntity scaleCenterEntity = scaleCenterEntityMap.get(importScaleCenterCategoryVO.getScaleCenterName());
            if (ObjectUtil.isNull(scaleCenterEntity)) {
                log.info("查询不到量表数据");
                continue;
            }
            if (ObjectUtil.isNotNull(importScaleCenterCategoryVO.getId())) {
                scaleCenterCategoryEntity.setId(importScaleCenterCategoryVO.getId());
            }
            scaleCenterCategoryEntity.setCategoryId(scaleCenterCategoryDictEntity.getId());
            scaleCenterCategoryEntity.setScaleCenterId(scaleCenterEntity.getId());
            scaleCenterCategoryEntityList.add(scaleCenterCategoryEntity);
        }
        scaleCenterCategoryService.saveOrUpdateBatch(scaleCenterCategoryEntityList);
    }

    @Override
    public void importScaleCenterDepartmentExcel(List<ImportScaleCenterDepartmentVO> importScaleCenterDepartmentVOList) {
        log.info("批量导入量表科室数据，入参:{}", JSONObject.toJSONString(importScaleCenterDepartmentVOList));
        if (CollectionUtil.isEmpty(importScaleCenterDepartmentVOList)) {
            return;
        }
        List<ScaleCenterDepartmentEntity> scaleCenterDepartmentEntityList = new ArrayList<>();
        for (ImportScaleCenterDepartmentVO importScaleCenterDepartmentVO : importScaleCenterDepartmentVOList) {
            ScaleCenterDepartmentEntity scaleCenterDepartmentEntity = new ScaleCenterDepartmentEntity();
            if (ObjectUtil.isNotNull(importScaleCenterDepartmentVO.getId())) {
                scaleCenterDepartmentEntity.setId(importScaleCenterDepartmentVO.getId());
            }
            scaleCenterDepartmentEntity.setAppType(importScaleCenterDepartmentVO.getAppType());
            scaleCenterDepartmentEntity.setDepartmentId(importScaleCenterDepartmentVO.getDepartmentId());
            scaleCenterDepartmentEntity.setScaleCenterId(importScaleCenterDepartmentVO.getScaleCenterId());
            scaleCenterDepartmentEntityList.add(scaleCenterDepartmentEntity);
        }
        scaleCenterDepartmentService.saveOrUpdateBatch(scaleCenterDepartmentEntityList);
    }

    @Override
    public void importScaleCenterPushDrugExcel(List<ImportScaleCenterPushDrugVO> importScaleCenterPushDrugVOList) {
        log.info("批量导入量表推送药品数据，入参:{}", JSONObject.toJSONString(importScaleCenterPushDrugVOList));
        if (CollectionUtil.isEmpty(importScaleCenterPushDrugVOList)) {
            return;
        }

        // 用于收集所有的诊断信息
        StringBuilder allDiagnosisInfoBuilder = new StringBuilder();
        StringBuilder allChineseDiagnosisInfoBuilder = new StringBuilder();

        for (ImportScaleCenterPushDrugVO importScaleCenterPushDrugVO : importScaleCenterPushDrugVOList) {
            // 收集诊断信息到总字符串中
            if (StrUtil.isNotEmpty(importScaleCenterPushDrugVO.getDiagnosisInfo())) {
                if (allDiagnosisInfoBuilder.length() > 0) {
                    allDiagnosisInfoBuilder.append("//");
                }
                allDiagnosisInfoBuilder.append(importScaleCenterPushDrugVO.getDiagnosisInfo());
            }

            if (StrUtil.isNotEmpty(importScaleCenterPushDrugVO.getChineseDiagnosisInfo())) {
                if (allChineseDiagnosisInfoBuilder.length() > 0) {
                    allChineseDiagnosisInfoBuilder.append("//");
                }
                allChineseDiagnosisInfoBuilder.append(importScaleCenterPushDrugVO.getChineseDiagnosisInfo());
            }
        }

        // 批量获取诊断信息
        ConvertDiagnosisDataVO convertDiagnosisDataVO = ConvertDiagnosisDataVO.builder().diagnosisInfo(allDiagnosisInfoBuilder.toString()).chineseDiagnosisInfo(allChineseDiagnosisInfoBuilder.toString()).build();
        Map<String, DiagnosisVO> diagnosisMap = recomFeignPlus.convertDiagnosisData(convertDiagnosisDataVO);

        if (MapUtil.isEmpty(diagnosisMap)) {
            log.error("查询诊断 / 证型信息失败");
            return;
        }

        List<ScaleCenterPushDrugEntity> scaleCenterPushDrugEntityList = new ArrayList<>();
        for (ImportScaleCenterPushDrugVO importScaleCenterPushDrugVO : importScaleCenterPushDrugVOList) {
            ScaleCenterPushDrugEntity scaleCenterPushDrugEntity = new ScaleCenterPushDrugEntity();
            if (ObjectUtil.isNotNull(importScaleCenterPushDrugVO.getId())) {
                scaleCenterPushDrugEntity.setId(importScaleCenterPushDrugVO.getId());
            }
            scaleCenterPushDrugEntity.setScaleCenterId(importScaleCenterPushDrugVO.getScaleCenterId());
            scaleCenterPushDrugEntity.setPushDrugTitle(importScaleCenterPushDrugVO.getPushDrugTitle());

            // 处理诊断信息列表
            List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
            if (StrUtil.isNotEmpty(importScaleCenterPushDrugVO.getDiagnosisInfo())) {
                String[] diagnosisArray = importScaleCenterPushDrugVO.getDiagnosisInfo().split("//");
                for (String diagnosisName : diagnosisArray) {
                    if (diagnosisMap.containsKey(diagnosisName + "_" + DiagnosisVO.DIAGNOSIS)) {
                        diagnosisVOList.add(diagnosisMap.get(diagnosisName + "_" + DiagnosisVO.DIAGNOSIS));
                    }
                }
            }
            scaleCenterPushDrugEntity.setDiagnosisInfo(diagnosisVOList);

            // 处理中医证型信息列表
            List<DiagnosisVO> chineseDiagnosisVOList = new ArrayList<>();
            if (StrUtil.isNotEmpty(importScaleCenterPushDrugVO.getChineseDiagnosisInfo())) {
                String[] chineseDiagnosisArray = importScaleCenterPushDrugVO.getChineseDiagnosisInfo().split("//");
                for (String chineseDiagnosisName : chineseDiagnosisArray) {
                    if (diagnosisMap.containsKey(chineseDiagnosisName + "_" + DiagnosisVO.CHINESE_DIAGNOSIS)) {
                        chineseDiagnosisVOList.add(diagnosisMap.get(chineseDiagnosisName + "_" + DiagnosisVO.CHINESE_DIAGNOSIS));
                    }
                }
            }
            scaleCenterPushDrugEntity.setChineseDiagnosisInfo(chineseDiagnosisVOList);

            scaleCenterPushDrugEntityList.add(scaleCenterPushDrugEntity);
        }
        scaleCenterPushDrugService.saveOrUpdateBatch(scaleCenterPushDrugEntityList);
    }

    @Override
    public void importScaleCenterDrugSettingExcel(List<ImportScaleCenterDrugSettingVO> importScaleCenterDrugSettingVOList) {
        log.info("批量导入量表推送药品设置数据，入参:{}", JSONObject.toJSONString(importScaleCenterDrugSettingVOList));
        if (CollectionUtil.isEmpty(importScaleCenterDrugSettingVOList)) {
            return;
        }
        List<ScaleCenterDrugSettingEntity> scaleCenterDrugSettingEntityList = new ArrayList<>();
        for (ImportScaleCenterDrugSettingVO importScaleCenterDrugSettingVO : importScaleCenterDrugSettingVOList) {
            ScaleCenterDrugSettingEntity scaleCenterDrugSettingEntity = new ScaleCenterDrugSettingEntity();
            if (ObjectUtil.isNotNull(importScaleCenterDrugSettingVO.getId())) {
                scaleCenterDrugSettingEntity.setId(importScaleCenterDrugSettingVO.getId());
            }
            scaleCenterDrugSettingEntity.setScaleCenterId(importScaleCenterDrugSettingVO.getScaleCenterId());
            scaleCenterDrugSettingEntity.setCombinationId(importScaleCenterDrugSettingVO.getCombinationId());
            scaleCenterDrugSettingEntity.setBusinessType(importScaleCenterDrugSettingVO.getBusinessType());
            scaleCenterDrugSettingEntity.setBusinessCode(importScaleCenterDrugSettingVO.getBusinessCode());
            scaleCenterDrugSettingEntity.setBusinessName(importScaleCenterDrugSettingVO.getBusinessName());
            scaleCenterDrugSettingEntity.setBusinessDesc(importScaleCenterDrugSettingVO.getBusinessDesc());
            scaleCenterDrugSettingEntity.setBusinessImg(importScaleCenterDrugSettingVO.getBusinessImg());
            scaleCenterDrugSettingEntityList.add(scaleCenterDrugSettingEntity);
        }
        scaleCenterDrugSettingService.saveOrUpdateBatch(scaleCenterDrugSettingEntityList);
    }
}
