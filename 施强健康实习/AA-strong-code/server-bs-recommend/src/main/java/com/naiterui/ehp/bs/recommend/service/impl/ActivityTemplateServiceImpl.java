package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.product.enums.ActivityStatusEnum;
import com.drstrong.health.product.model.dto.product.RecommendedPackageVO;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.product.model.request.product.ActivityPackageListReq;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductRemoteFacade;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.b2c.cms.ProductBO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.constants.ActivityTemplateConstant;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplateRelation;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecom;
import com.naiterui.ehp.bs.recommend.dto.ActivityInfoDTO;
import com.naiterui.ehp.bs.recommend.mapper.ActivityTemplateMapper;
import com.naiterui.ehp.bs.recommend.mapper.ActivityTemplateRelationMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecomDetailMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecomMapper;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.service.IActivityTemplateService;
import com.naiterui.ehp.bs.recommend.vo.activity.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ActivityTemplateServiceImpl  implements IActivityTemplateService {

    @Autowired
    private ProductRemoteFacade productRemoteFacade;

    @Autowired
    private ActivityTemplateRelationMapper activityTemplateRelationMapper;

    @Autowired
    private ActivityTemplateMapper activityTemplateMapper;

    @Autowired
    private PrescriptionRecomDetailMapper prescriptionRecomDetailMapper;

    @Autowired
    private PrescriptionRecomMapper prescriptionRecomMapper;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    private static final int ACTIVITY_EXIST = 1;

    private static final int ACTIVITY_NOT_EXIST = 0;
    //启用
    public static final Integer TEMPLATE_STATUS_ENABLE = 0;

    @Override
    public Map<Long, Integer> getActivityLabel(Set<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Maps.newHashMap();
        }
        List<Long> releationIds = activityTemplateRelationMapper.getUnderwayActivityReleationIds(null, ids);
        Map<Long, Integer> mapVO = new HashMap<>();
        ids.forEach(s -> {
            if (releationIds.contains(s)) {
                mapVO.put(s, ACTIVITY_EXIST);
            } else {
                mapVO.put(s, ACTIVITY_NOT_EXIST);
            }
        });
        return mapVO;
    }

    @Override
    public Long getActivityTemplateId(Long prescriptionId, Integer relationType,List<Long> diagnosisIds) {
        if(Objects.isNull(relationType)){
            relationType = 0;
        }
        Long activityTemplateId = activityTemplateRelationMapper.getActivityTemplateId(prescriptionId, relationType, diagnosisIds);
        if (activityTemplateId == null) {
            activityTemplateId = 0L;
        }
        return activityTemplateId;
    }

    @Override
    public ActivityTemplateBO getActivityTemplateInfoById(Long activityTemplateId) {
        ActivityTemplate template = activityTemplateRelationMapper.getById(activityTemplateId);
        return BeanMapper.map(template, ActivityTemplateBO.class);
    }

    @Override
    public List<ActivityTemplateBO> getValidActivityList(Integer activityType) {
        List<ActivityTemplate> activityTemplates = getActivityList(activityType);
        List<ActivityTemplateVO> vo = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(activityTemplates)) {
            activityTemplates.forEach(s -> {
                ActivityTemplateVO activityTemplateVO = new ActivityTemplateVO();
                BeanUtils.copyProperties(s, activityTemplateVO);
                vo.add(activityTemplateVO);
            });
        }
        return BeanMapper.mapList(vo, ActivityTemplateVO.class, ActivityTemplateBO.class);
    }

    private List<ActivityTemplate> getActivityList(Integer activityType){
        Date current = DateUtil.getCurrentDate();
        QueryWrapper<ActivityTemplate> wrapper = new QueryWrapper<>();
        wrapper.ge("end_time", current)
                .le("begin_time", current)
                .eq("activity_type", activityType)
                .eq("template_status", TEMPLATE_STATUS_ENABLE);
        return activityTemplateRelationMapper.selectList(wrapper);
    }

    @Override
    public boolean getCurrentIfExistValidActivity(Integer type) {
        List<ActivityTemplate> activityTemplates = getActivityList(type);
        if (CollectionUtils.isNotEmpty(activityTemplates) && activityTemplates.size() > 0) {
            return true;
        }
        return false;
    }

    @Override
    public ActivityTemplateRelation getActivityTemplateRelation(Long activityTemplateId) {
        return activityTemplateRelationMapper.selectOne(new LambdaQueryWrapper<ActivityTemplateRelation>().eq(ActivityTemplateRelation::getActivityTemplateId, activityTemplateId));
    }


    @Override
    public List<ActivityReleationVO> activityMedicationList(Long activityTemplateId) {
        List<ActivityTemplateRelation> activityTemplateRelations = activityTemplateRelationMapper.selectRelationList(activityTemplateId);
        List<ActivityReleationVO> vo = new ArrayList<>();
        Set<Long> ids = activityTemplateRelations.stream().map(ActivityTemplateRelation::getRelationId).collect(Collectors.toSet());
        ResultVO<List<ProductBO>> resultVO = productRemoteFacade.getProductListByIds(ids) ;
        if (resultVO.isSuccess()){
            List<ProductBO> productBOList = resultVO.getData();
            productBOList.forEach(s -> {
                ActivityReleationVO activityReleationVO = new ActivityReleationVO();
                activityReleationVO.setRelationName(s.getName());
                activityReleationVO.setRelationId(s.getId());
                activityReleationVO.setActivityType(activityTemplateRelations.get(0).getActivityType());
                vo.add(activityReleationVO);
            });
        }
        return vo;
    }

    @Override
    public List<ActivityRecordDetailInfoVO> getActivityTemplateDetail(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Integer agencyId = doctorFeignClient.getDoctorAgencyId(doctorId);
        Date now = new Date();
        LambdaQueryWrapper<ActivityTemplate> activityTemplateLambdaQueryWrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                .eq(ActivityTemplate::getTemplateStatus, ActivityTemplateConstant.COMMON_TEMPLATE_STATUS)
                .le(ActivityTemplate::getBeginTime, now)
                .ge(ActivityTemplate::getEndTime, now)
                .eq(ActivityTemplate::getAgencyId, agencyId)
                .orderByDesc(ActivityTemplate::getBeginTime);
        List<ActivityTemplate> list = activityTemplateMapper.selectList(activityTemplateLambdaQueryWrapper);
        log.info("正在进行中的活动:{}", list);
        List<ActivityRecordDetailInfoVO> activityRecordDetailInfoVOList = new ArrayList<>();
        if (CollUtil.isEmpty(list)) {
            return activityRecordDetailInfoVOList;
        }
        activityRecordDetailInfoVOList = BeanUtil.copyToList(list, ActivityRecordDetailInfoVO.class);

        //活动关联处方模板
        List<Long> activityTemplateIdList = activityRecordDetailInfoVOList.stream().map(ActivityRecordDetailInfoVO::getId).collect(Collectors.toList());
        List<PrescriptionRecomInfoVO> prescriptionRecomInfoVOList = activityTemplateRelationMapper.getPrescriptionRecomByActivityTemplateId(activityTemplateIdList);
        log.info("活动关联处方：{}", prescriptionRecomInfoVOList);
        Map<Long, List<PrescriptionRecomInfoVO>> prescriptionRecomInfoVoMap = prescriptionRecomInfoVOList.stream().collect(Collectors.groupingBy(PrescriptionRecomInfoVO::getActivityTemplateId));
        for (ActivityRecordDetailInfoVO activityRecordDetailInfoVO : activityRecordDetailInfoVOList) {
            List<PrescriptionRecomInfoVO> prescriptionRecomInfoVoResult = Optional.ofNullable(prescriptionRecomInfoVoMap.get(activityRecordDetailInfoVO.getId())).orElse(new ArrayList<>());
            activityRecordDetailInfoVO.setPrescriptionRecomInfoVOList(prescriptionRecomInfoVoResult);
        }
        //药品列表
        if (CollUtil.isEmpty(prescriptionRecomInfoVOList)) {
            return activityRecordDetailInfoVOList;
        }
        List<Long> prescriptionRecomIdList = prescriptionRecomInfoVOList.stream().filter(s -> s.getRelationType() == 0).map(PrescriptionRecomInfoVO::getRelationId).collect(Collectors.toList());
        List<Long> packageIdList = prescriptionRecomInfoVOList.stream().filter(s -> s.getRelationType() == 1).map(PrescriptionRecomInfoVO::getRelationId).collect(Collectors.toList());
        Map<Long, List<PrescriptionRecomDetailInfoVO>> prescriptionRecomDetailInfoVoMap = Maps.newHashMap();
        Map<Long, PrescriptionRecom> prescriptionRecomMap =Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(prescriptionRecomIdList)) {
            List<PrescriptionRecom> prescriptionRecoms = prescriptionRecomMapper.selectList(new LambdaQueryWrapper<PrescriptionRecom>().in(PrescriptionRecom::getId, prescriptionRecomIdList).eq(PrescriptionRecom::getEffective, 1).eq(PrescriptionRecom::getInvalid, 0));
            prescriptionRecomMap.putAll(Optional.ofNullable(prescriptionRecoms).orElse(Lists.newArrayList()).stream().collect(Collectors.toMap(PrescriptionRecom::getId, Function.identity())));
            if (CollectionUtils.isNotEmpty(prescriptionRecoms)) {
                prescriptionRecomIdList = prescriptionRecoms.stream().map(PrescriptionRecom::getId).collect(Collectors.toList());
                List<PrescriptionRecomDetailInfoVO> prescriptionRecomDetailInfoVOList = prescriptionRecomDetailMapper.getPrescriptionRecomDetailInfoVoByPrescriptionRecomIdList(prescriptionRecomIdList);
                prescriptionRecomDetailInfoVoMap.putAll(prescriptionRecomDetailInfoVOList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetailInfoVO::getPrescriptionRecomId)));
            }
        }
        Map<Long, RecommendedPackageVO> recommendedPackageVOMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(packageIdList)) {
            ActivityPackageListReq req = new ActivityPackageListReq();
            req.setPackageIds(packageIdList);
            List<RecommendedPackageVO> recommendedPackageVOList = productBussinessRemoteApi.getActivityPackageList(req).getData();
            recommendedPackageVOMap.putAll(Optional.ofNullable(recommendedPackageVOList).orElse(Lists.newArrayList()).stream().collect(Collectors.toMap(RecommendedPackageVO::getId, Function.identity())));
        }
        for (PrescriptionRecomInfoVO prescriptionRecomInfoVO : prescriptionRecomInfoVOList) {
            if (prescriptionRecomInfoVO.getRelationType() == 0) {
                List<PrescriptionRecomDetailInfoVO> prescriptionRecomDetailInfoVoResult = Optional.ofNullable(prescriptionRecomDetailInfoVoMap.get(prescriptionRecomInfoVO.getRelationId())).orElse(new ArrayList<>());
                prescriptionRecomInfoVO.setName(Optional.ofNullable(prescriptionRecomMap.get(prescriptionRecomInfoVO.getRelationId())).map(PrescriptionRecom::getName).orElse(CharSequenceUtil.EMPTY));
                prescriptionRecomInfoVO.setPrescriptionRecomDetailInfoVoList(prescriptionRecomDetailInfoVoResult);
            } else if (prescriptionRecomInfoVO.getRelationType() == 1) {
                RecommendedPackageVO recommendedPackageVO = recommendedPackageVOMap.get(prescriptionRecomInfoVO.getRelationId());
                if (Objects.nonNull(recommendedPackageVO) && ActivityStatusEnum.UNDER_WAY.getCode().equals(recommendedPackageVO.getActivityStatus()) && CollectionUtils.isNotEmpty(recommendedPackageVO.getSkuInfoVOList())) {
                    List<PrescriptionRecomDetailInfoVO> prescriptionRecomDetailInfoVoList = Lists.newArrayList();
                    prescriptionRecomInfoVO.setName(recommendedPackageVO.getPackageName());
                    PrescriptionRecomDetailInfoVO prescriptionRecomDetailInfoVO = new PrescriptionRecomDetailInfoVO();
                    RecommendedPackageVO.PackageSkuInfoVO skuInfoVO = recommendedPackageVO.getSkuInfoVOList().iterator().next();
                    prescriptionRecomDetailInfoVO.setSpuId(skuInfoVO.getSkuId());
                    prescriptionRecomDetailInfoVO.setMedicineId(skuInfoVO.getSkuId());
                    prescriptionRecomDetailInfoVO.setMedicineCode(skuInfoVO.getSkuCode());
                    prescriptionRecomDetailInfoVO.setMedicineName(skuInfoVO.getSkuName());
                    prescriptionRecomDetailInfoVO.setMedicineNum(skuInfoVO.getAmount());
                    prescriptionRecomDetailInfoVoList.add(prescriptionRecomDetailInfoVO);
                    prescriptionRecomInfoVO.setPrescriptionRecomDetailInfoVoList(prescriptionRecomDetailInfoVoList);
                }
            }
        }
        return activityRecordDetailInfoVOList;
    }

    @Override
    public Boolean checkActivityIsCommon(Long activityId) {
        LambdaQueryWrapper<ActivityTemplate> queryWrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                .eq(ActivityTemplate::getId, activityId);
        ActivityTemplate entity = activityTemplateMapper.selectOne(queryWrapper);
        if (null != entity) {
            return Objects.equals(entity.getTemplateStatus(), ActivityTemplateConstant.COMMON_TEMPLATE_STATUS) ? Boolean.TRUE : Boolean.FALSE;
        } else {
            return Boolean.FALSE;
        }
    }

    @Override
    public Long getActivityIdBySerialNumber(String serialNumber) {
        List<Long> activityIds = activityTemplateRelationMapper.getActivityIdBySerialNumber(serialNumber);
        if (CollectionUtil.isEmpty(activityIds)) {
            return null;
        }
        if (activityIds.size() > 1) {
            log.error("getActivityIdBySerialNumber 数据异常, select one find many.activityIds={}", activityIds);
        }
        return activityIds.get(0);
    }

    @Override
    public Map<String, Integer> listActivityIdBySerialNumber(Set<String> serialNumberList) {
        if (CollUtil.isEmpty(serialNumberList)) {
            return Maps.newHashMap();
        }
        return activityTemplateRelationMapper.listActivityIdBySerialNumber(serialNumberList).stream()
                .collect(Collectors.toMap(ActivityInfoDTO::getSerialNumber, ActivityInfoDTO::getActivityFlag, (v1, v2) -> v1));
    }

    @Override
    public Boolean checkHasUnderwayActivity(Long doctorUcId) {
        Integer agencyId = doctorFeignClient.getDoctorAgencyIdByUcDoctorId(Objects.nonNull(doctorUcId) ? doctorUcId : UserUtil.getUserId());
        LambdaQueryWrapper<ActivityTemplate> lambdaQueryWrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                .eq(ActivityTemplate::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(ActivityTemplate::getTemplateStatus, 0)
                .eq(Objects.nonNull(agencyId), ActivityTemplate::getAgencyId, agencyId)
                .gt(ActivityTemplate::getEndTime, new Date())
                .lt(ActivityTemplate::getBeginTime, new Date());
        List<ActivityTemplate> activityTemplates = activityTemplateMapper.selectList(lambdaQueryWrapper);
        return CollectionUtils.isNotEmpty(activityTemplates);
    }

}
