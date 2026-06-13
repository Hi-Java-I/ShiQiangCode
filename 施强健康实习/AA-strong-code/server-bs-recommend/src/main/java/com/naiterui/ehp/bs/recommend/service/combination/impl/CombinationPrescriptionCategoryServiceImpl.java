package com.naiterui.ehp.bs.recommend.service.combination.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.CombinationPrescriptionCategoryEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.DoctorRecordStatusEnum;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionCategoryEntity;
import com.naiterui.ehp.bs.recommend.mapper.combination.CombinationPrescriptionCategoryMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.UcUserFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IDrDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionCategoryService;
import com.naiterui.ehp.bs.recommend.vo.combination.CombinationPrescriptionCategoryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Zan421
 * @description 针对表【combination_prescription_category(组合方关联分类表)】的数据库操作Service实现
 * @createDate 2025-05-08 15:58:11
 */
@Service
@Slf4j
public class CombinationPrescriptionCategoryServiceImpl extends ServiceImpl<CombinationPrescriptionCategoryMapper, CombinationPrescriptionCategoryEntity> implements ICombinationPrescriptionCategoryService {

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private IDrDiagnosisService drDiagnosisService;

    @Value("${bd.combination.category.banner.url}")
    private String combinationCategoryBannerUrl;

    @Value("${bd.combination.category.banner.jump.link}")
    private String combinationCategoryBannerJumpLink;

    @Value("${bd.combination.category.banner.jump.link.bd}")
    private String combinationCategoryBannerJumpLinkBd;

    @Override
    public List<CombinationPrescriptionCategoryVO> queryCombinationPrescriptionCategoryList(Long ucDoctorId) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            return Lists.newArrayList();
        }
        // 通过医生UcId查询用户信息
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNull(doctorVO)) {
            return Lists.newArrayList();
        }
        // 查询所有科室ID
        List<Long> allDeptIds = queryAllOrOneRelatedDeptIds(null, CombinationPrescriptionCategoryEnum.ALL_DEPARTMENT.getCode());
        // 查询所有科室对应的banner
        Map<Long, CombinationPrescriptionCategoryEntity> bannerMap = queryBannerMapInDeptIds(allDeptIds);
        // 批量获取科室详情
        Map<Long, String> deptDetailMap = ucUserFacadePlus.selectNameMapByIdList(allDeptIds);
        if (MapUtil.isEmpty(deptDetailMap)) {
            return Lists.newArrayList();
        }
        // 根据医生状态判断展示逻辑
        Integer currentDeptId = doctorVO.getDepartmentId();
        // 判断该医生是否备案，是否关联，是否要展示所有科室
        if (DoctorRecordStatusEnum.SUCCESS.getValue().equals(doctorVO.getRecordStatus()) && ObjectUtil.isNotNull(currentDeptId)) {
            // 备案通过且有关联科室 - 展示关联科室及其诊断
            return handleRecordSuccessCase(allDeptIds, Long.valueOf(currentDeptId), deptDetailMap, bannerMap);
        } else {
            // 其他情况 - 展示所有科室
            return handleNormalCase(allDeptIds, deptDetailMap, bannerMap);
        }
    }

    /**
     * 查询科室关联banner、jumpLink
     *
     * @param allDeptIds
     */
    private Map<Long, CombinationPrescriptionCategoryEntity> queryBannerMapInDeptIds(List<Long> allDeptIds) {
        if (CollectionUtil.isEmpty(allDeptIds)) {
            return Maps.newHashMap();
        }
        LambdaQueryWrapper<CombinationPrescriptionCategoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CombinationPrescriptionCategoryEntity::getClassificationType, CombinationPrescriptionCategoryEnum.ALL_DEPARTMENT.getCode());
        wrapper.in(CombinationPrescriptionCategoryEntity::getBusinessId, allDeptIds);
        wrapper.eq(CombinationPrescriptionCategoryEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return list(wrapper).stream().collect(Collectors.toMap(CombinationPrescriptionCategoryEntity::getBusinessId, dto -> dto, (v1, v2) -> v1));
    }

    /**
     * 查询所有/单个关联科室ID（包含主科室和关联科室）
     */
    private List<Long> queryAllOrOneRelatedDeptIds(Long deptId, Integer classificationType) {
        List<Long> allDeptIds = Lists.newArrayList();
        LambdaQueryWrapper<CombinationPrescriptionCategoryEntity> wrapper = Wrappers.<CombinationPrescriptionCategoryEntity>lambdaQuery()
                .eq(ObjectUtil.isNotNull(deptId), CombinationPrescriptionCategoryEntity::getBusinessId, deptId)
                .eq(ObjectUtil.isNotNull(classificationType), CombinationPrescriptionCategoryEntity::getClassificationType, classificationType)
                .eq(CombinationPrescriptionCategoryEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(CombinationPrescriptionCategoryEntity::getSort);
        List<CombinationPrescriptionCategoryEntity> combinationPrescriptionCategoryEntityList = this.list(wrapper);
        if (ObjectUtil.equals(CombinationPrescriptionCategoryEnum.ALL_DEPARTMENT.getCode(), classificationType)) {
            // 所有科室ID和所有常用诊断ID
            allDeptIds.addAll(combinationPrescriptionCategoryEntityList.stream().map(CombinationPrescriptionCategoryEntity::getBusinessId).distinct().collect(Collectors.toList()));
        } else if (ObjectUtil.equals(CombinationPrescriptionCategoryEnum.ALL_DIAGNOSIS.getCode(), classificationType)) {
            // 不同的科室有不同的全部常用诊断
            allDeptIds.addAll(combinationPrescriptionCategoryEntityList.stream().map(CombinationPrescriptionCategoryEntity::getAssociationId).distinct().collect(Collectors.toList()));
        } else if (ObjectUtil.isNull(deptId)) {
            // 查询全部，获取businessId
            allDeptIds.addAll(combinationPrescriptionCategoryEntityList.stream().map(CombinationPrescriptionCategoryEntity::getBusinessId).distinct().collect(Collectors.toList()));
        } else {
            // 查询关联的，获取associationId
            allDeptIds.addAll(combinationPrescriptionCategoryEntityList.stream().map(CombinationPrescriptionCategoryEntity::getAssociationId).distinct().collect(Collectors.toList()));
        }
        return allDeptIds;
    }

    /**
     * 处理备案通过 + 有科室的情况
     */
    private List<CombinationPrescriptionCategoryVO> handleRecordSuccessCase(List<Long> allDeptIds, Long currentDeptId, Map<Long, String> deptDetailMap, Map<Long, CombinationPrescriptionCategoryEntity> bannerMap) {
        // 获取关联科室ID集合（当前科室+关联科室）
        List<Long> relatedDeptIds = this.queryAllOrOneRelatedDeptIds(currentDeptId, CombinationPrescriptionCategoryEnum.DEPARTMENT_ASSOCIATED_OTHER_DEPARTMENT.getCode());
        if (relatedDeptIds.isEmpty()) {
            // 说明备案过了，但是没有入库，因此有个兜底的默认自己的科室
            relatedDeptIds.add(currentDeptId);
        }
        // 构建关联科室的顺序映射（用于排序）
        Map<Long, Integer> relatedDeptMap = new HashMap<>();
        for (int i = 0; i < relatedDeptIds.size(); i++) {
            relatedDeptMap.put(relatedDeptIds.get(i), i);
        }

        // 构建所有科室的原始顺序映射（用于保持非关联科室的顺序）
        Map<Long, Integer> allDeptMap = new HashMap<>();
        for (int i = 0; i < allDeptIds.size(); i++) {
            allDeptMap.put(allDeptIds.get(i), i);
        }
        // 获取所有科室的常用诊断
        Map<Long, List<Long>> diagnosisDeptMap = this.queryCommonDiagnosisMapByDeptId(allDeptIds, CombinationPrescriptionCategoryEnum.DEPARTMENT_ASSOCIATED_COMMON_DIAGNOSIS.getCode());
        // 批量获取诊断详情
        List<Long> allDiagnosisIds = diagnosisDeptMap.values().stream().flatMap(List::stream).distinct().collect(Collectors.toList());
        Map<Long, DiagnosisVO> diagnosisDetailMap = drDiagnosisService.queryDiagnosisMapByIdList(allDiagnosisIds);
        // 构建最终VO列表
        List<CombinationPrescriptionCategoryVO> originalList = allDeptIds.stream()
                .map(deptId -> {
                    boolean isRelated = relatedDeptIds.contains(deptId);
                    return buildCombinationPrescriptionCategoryVO(
                            deptId,
                            deptDetailMap,
                            diagnosisDeptMap,
                            diagnosisDetailMap,
                            bannerMap,
                            isRelated
                    );
                })
                .filter(Objects::nonNull)
                .sorted((vo1, vo2) -> {
                    // 1. 首先按 showFlag 降序（true 在前）
                    int showFlagCompare = Boolean.compare(vo2.getShowFlag(), vo1.getShowFlag());
                    if (showFlagCompare != 0) {
                        return showFlagCompare;
                    }

                    // 2. 仅在 showFlag 为 true 的组内进一步排序
                    if (vo1.getShowFlag() && vo2.getShowFlag()) {
                        Long deptId1 = vo1.getDepartmentId();
                        Long deptId2 = vo2.getDepartmentId();
                        boolean isRelated1 = relatedDeptMap.containsKey(deptId1);
                        boolean isRelated2 = relatedDeptMap.containsKey(deptId2);

                        if (isRelated1 && isRelated2) {
                            // 两个科室都在关联列表中，按关联顺序排序
                            return Integer.compare(relatedDeptMap.get(deptId1), relatedDeptMap.get(deptId2));
                        } else if (isRelated1) {
                            // 仅 vo1 是关联科室，排在前面
                            return -1;
                        } else if (isRelated2) {
                            // 仅 vo2 是关联科室，排在后面
                            return 1;
                        } else {
                            // 两个科室都不是关联科室，按原始顺序排序
                            return Integer.compare(allDeptMap.get(deptId1), allDeptMap.get(deptId2));
                        }
                    } else {
                        // showFlag 为 false 的组内，保持原顺序
                        return Integer.compare(allDeptMap.get(vo1.getDepartmentId()), allDeptMap.get(vo2.getDepartmentId()));
                    }
                })
                .collect(Collectors.toList());
        // 如果所有科室都隐藏，则强制展示全部
        if (isAllHidden(originalList)) {
            originalList.forEach(vo -> vo.setShowFlag(true));
        }
        return originalList;
    }

    /**
     * 判断是否所有科室都隐藏
     */
    private boolean isAllHidden(List<CombinationPrescriptionCategoryVO> list) {
        if (CollectionUtil.isEmpty(list)) {
            return false;
        }
        // 有一个为true，说明就不是隐藏，就返回false（没有一个为true，返回true）
        return list.stream().noneMatch(CombinationPrescriptionCategoryVO::getShowFlag);
    }

    /**
     * 处理普通情况（展示所有科室）
     */
    private List<CombinationPrescriptionCategoryVO> handleNormalCase(List<Long> allDeptIds, Map<Long, String> deptDetailMap, Map<Long, CombinationPrescriptionCategoryEntity> bannerMap) {
        // 获取所有科室的常用诊断
        Map<Long, List<Long>> diagnosisDeptMap = this.queryCommonDiagnosisMapByDeptId(allDeptIds, CombinationPrescriptionCategoryEnum.DEPARTMENT_ASSOCIATED_COMMON_DIAGNOSIS.getCode());
        // 批量获取诊断详情
        List<Long> allDiagnosisIds = diagnosisDeptMap.values().stream().flatMap(List::stream).distinct().collect(Collectors.toList());
        Map<Long, DiagnosisVO> diagnosisDetailMap = drDiagnosisService.queryDiagnosisMapByIdList(allDiagnosisIds);
        // 构建VO列表（全部不隐藏）
        return allDeptIds.stream()
                .map(deptId -> buildCombinationPrescriptionCategoryVO(deptId, deptDetailMap, diagnosisDeptMap, diagnosisDetailMap, bannerMap, true))
                .filter(ObjectUtil::isNotNull)
                .collect(Collectors.toList());
    }

    /**
     * 根据科室ID查询对应的常用诊断ID，组装成关联Map
     */
    private Map<Long, List<Long>> queryCommonDiagnosisMapByDeptId(List<Long> deptIdList, Integer classificationType) {
        if (CollectionUtil.isEmpty(deptIdList)) {
            return Maps.newHashMap();
        }
        LambdaQueryWrapper<CombinationPrescriptionCategoryEntity> wrapper = Wrappers.<CombinationPrescriptionCategoryEntity>lambdaQuery()
                .in(CombinationPrescriptionCategoryEntity::getBusinessId, deptIdList)
                .eq(CombinationPrescriptionCategoryEntity::getClassificationType, classificationType)
                .eq(CombinationPrescriptionCategoryEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(CombinationPrescriptionCategoryEntity::getSort);
        List<CombinationPrescriptionCategoryEntity> combinationPrescriptionCategoryEntityList = this.list(wrapper);
        return combinationPrescriptionCategoryEntityList.stream()
                .collect(Collectors.groupingBy(
                        CombinationPrescriptionCategoryEntity::getBusinessId,
                        Collectors.mapping(
                                CombinationPrescriptionCategoryEntity::getAssociationId,
                                Collectors.toList()
                        )
                ));
    }

    /**
     * 构建最终结果VO
     */
    private CombinationPrescriptionCategoryVO buildCombinationPrescriptionCategoryVO(Long deptId, Map<Long, String> deptDetailMap,
                                                                                     Map<Long, List<Long>> diagnosisDeptMap,
                                                                                     Map<Long, DiagnosisVO> diagnosisDetailMap,
                                                                                     Map<Long, CombinationPrescriptionCategoryEntity> bannerMap,
                                                                                     boolean showAll) {
        String departmentName = deptDetailMap.get(deptId);
        CombinationPrescriptionCategoryEntity combinationPrescriptionCategoryEntity = bannerMap.get(deptId);
        if (StrUtil.isEmpty(departmentName)) {
            log.warn("科室信息不存在，deptId: {}", deptId);
            return null;
        }
        return CombinationPrescriptionCategoryVO.builder()
                .departmentId(deptId)
                .departmentName(departmentName)
                .departmentBannerUrl(StrUtil.isNotEmpty(combinationPrescriptionCategoryEntity.getBannerUrl()) ? combinationPrescriptionCategoryEntity.getBannerUrl() : combinationCategoryBannerUrl)
                .bannerJumpLink(StrUtil.isNotEmpty(combinationPrescriptionCategoryEntity.getBannerJumpLink()) ? combinationPrescriptionCategoryEntity.getBannerJumpLink() : combinationCategoryBannerJumpLink)
                .bannerJumpLinkBD(StrUtil.isNotEmpty(combinationPrescriptionCategoryEntity.getBannerJumpLinkBd()) ? combinationPrescriptionCategoryEntity.getBannerJumpLinkBd() : combinationCategoryBannerJumpLinkBd)
                .diagnosisVOList(convertDiagnosisList(diagnosisDeptMap.get(deptId), diagnosisDetailMap))
                // 全部展示，不隐藏
                .showFlag(showAll)
                .build();
    }

    /**
     * 获取诊断详情
     */
    private List<DiagnosisVO> convertDiagnosisList(List<Long> diagnosisIds, Map<Long, DiagnosisVO> diagnosisDetailMap) {
        if (CollectionUtil.isEmpty(diagnosisIds)) {
            return Lists.newArrayList();
        }
        return diagnosisIds.stream()
                .map(diagnosisDetailMap::get)
                .filter(ObjectUtil::isNotNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<DiagnosisVO> queryCommonDiagnosisListByDeptIdList(List<Long> deptIdList) {
        if (CollectionUtil.isEmpty(deptIdList)) {
            return Lists.newArrayList();
        }
        // 获取所有科室的常用诊断
        Map<Long, List<Long>> diagnosisDeptMap = this.queryCommonDiagnosisMapByDeptId(deptIdList, CombinationPrescriptionCategoryEnum.ALL_DIAGNOSIS.getCode());
        // 批量获取诊断详情
        List<Long> allDiagnosisIds = diagnosisDeptMap.values().stream().flatMap(List::stream).distinct().collect(Collectors.toList());
        Map<Long, DiagnosisVO> diagnosisDetailMap = drDiagnosisService.queryDiagnosisMapByIdList(allDiagnosisIds);
        // 转换为有序列表（按原始ID顺序）
        return allDiagnosisIds.stream()
                .map(diagnosisDetailMap::get)
                .filter(ObjectUtil::isNotNull)
                .collect(Collectors.toList());
    }
}