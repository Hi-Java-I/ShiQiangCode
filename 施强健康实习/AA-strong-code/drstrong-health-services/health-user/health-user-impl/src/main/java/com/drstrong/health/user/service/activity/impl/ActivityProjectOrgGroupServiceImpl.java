package com.drstrong.health.user.service.activity.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.enums.EnableStatusEnums;
import com.drstrong.health.user.dao.ActivityProjectOrgGroupDao;
import com.drstrong.health.user.dto.*;
import com.drstrong.health.user.entity.ActivityProjectOrgGroupEntity;
import com.drstrong.health.user.enums.*;
import com.drstrong.health.user.service.activity.IActivityProjectOrgGroupService;
import com.drstrong.health.user.vo.activity.ActivityProjectGroupDetailVO;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgGroupSimpleVO;
import com.drstrong.health.user.vo.activity.ActivityRuleSimpleVO;
import com.drstrong.health.user.vo.activity.ActivityStageSimpleVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @ClassName ActivityProjectOrgGroupServiceImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:33
 */
@Service
@Slf4j
public class ActivityProjectOrgGroupServiceImpl extends ServiceImpl<ActivityProjectOrgGroupDao, ActivityProjectOrgGroupEntity> implements IActivityProjectOrgGroupService {



    @Value("${custom.form.readonly.url:https://infratest4.drstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s&mode=readOnly}")
    private String customFormReadonlyUrl;

    @Value("#{'${user.detail.diagnosis.description.project.id:15}'.split(',')}")
    private List<String> projectDescriptionList;

    @Override
    public ActivityProjectOrgGroupSimpleVO getGroupById(Long id) {
        if (Objects.isNull(id)){
            return null;
        }
        ActivityProjectOrgGroupEntity orgGroupEntity = this.getById(id);
        if (Objects.isNull(orgGroupEntity)){
            return null;
        }
        ActivityProjectOrgGroupSimpleVO groupSimpleVO = new ActivityProjectOrgGroupSimpleVO();
        BeanUtils.copyProperties(orgGroupEntity, groupSimpleVO);
        return groupSimpleVO;
    }

    @Override
    public ActivityProjectGroupDetailVO getActivityGroupDetail(Long id) {
        ActivityProjectGroupDetailVO activityProjectGroupDetailVO = new ActivityProjectGroupDetailVO();
        ActivityProjectOrgGroupEntity orgGroupEntity = this.getById(id);
        if (Objects.isNull(orgGroupEntity)) {
            return activityProjectGroupDetailVO;
        }
        activityProjectGroupDetailVO.setId(orgGroupEntity.getId());
        activityProjectGroupDetailVO.setGroupName(orgGroupEntity.getGroupName());
        activityProjectGroupDetailVO.setDiagnosisDescription(buildDiagnosisDescription(orgGroupEntity.getGroupDetail(),orgGroupEntity.getId()));
        activityProjectGroupDetailVO.setActivityStageSimpleVOList(buildActivityStageSimpleVOList(orgGroupEntity.getFollowDetail()));
        return activityProjectGroupDetailVO;
    }

    @Override
    public PageResult<ActivityProjectOrgGroupSimpleVO> getActivityGroupByProjectCode(String projectCode, Integer pageNum, Integer pageSize) {
        // 创建分页对象
        IPage<ActivityProjectOrgGroupEntity> iPage = new Page<>(pageNum, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<ActivityProjectOrgGroupEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectOrgGroupEntity::getProjectCode, projectCode)
                .eq(ActivityProjectOrgGroupEntity::getGroupStatus, 1)
                .eq(ActivityProjectOrgGroupEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectOrgGroupEntity::getId);

        // 执行分页查询
        IPage<ActivityProjectOrgGroupEntity> page = this.baseMapper.selectPage(iPage, queryWrapper);

        // 将查询结果转换为 VO 类型
        List<ActivityProjectOrgGroupSimpleVO> resultList = BeanUtil.copyToList(page.getRecords(), ActivityProjectOrgGroupSimpleVO.class);

        // 构造并返回分页结果
        return new PageResult<>(resultList, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    @Override
    public List<ActivityProjectOrgGroupSimpleVO> getGroupInfoByProjectCode(String projectCode) {
        if (StringUtils.isEmpty(projectCode)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ActivityProjectOrgGroupEntity> queryWrapper = Wrappers.<ActivityProjectOrgGroupEntity>lambdaQuery()
                .eq(ActivityProjectOrgGroupEntity::getProjectCode, projectCode)
                .eq(ActivityProjectOrgGroupEntity::getGroupStatus, EnableStatusEnums.ENABLE.getStatus())
                .eq(ActivityProjectOrgGroupEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return BeanUtil.copyToList(this.list(queryWrapper), ActivityProjectOrgGroupSimpleVO.class);
    }

    @Override
    public Integer getGroupPhaseCount(Long activityGroupId) {
        if (Objects.isNull(activityGroupId)) {
            return null;
        }
        ActivityProjectOrgGroupEntity activityProjectOrgGroupEntity = this.getBaseMapper().selectById(activityGroupId);
        if (Objects.isNull(activityProjectOrgGroupEntity) || StringUtils.isEmpty(activityProjectOrgGroupEntity.getFollowDetail())) {
            return null;
        }
        // 获取临观组随访阶段
        List<ActivityStageInfoDTO> stageInfoList = getActivityStageInfoDtos(activityProjectOrgGroupEntity.getFollowDetail());
        if (CollectionUtil.isEmpty(stageInfoList)) {
            return null;
        }
        return stageInfoList.size();
    }

    private List<ActivityStageInfoDTO> getActivityStageInfoDtos(String followDetail) {
        if (StringUtils.isEmpty(followDetail)) {
            return Lists.newArrayList();
        }
        List<ActivityStageInfoDTO> stageInfoList = null;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            stageInfoList = objectMapper.readValue(followDetail,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, ActivityStageInfoDTO.class));
        } catch (Exception e) {
            log.error("解析随访计划失败，followDetail={}, msg={}", followDetail, e.getMessage());
        }
        return stageInfoList;
    }

    /**
     * 构建随访计划
     *
     * @param followDetail
     * @return
     */
    private List<ActivityStageSimpleVO> buildActivityStageSimpleVOList(String followDetail) {
        ObjectMapper objectMapper = new ObjectMapper();
        List<ActivityStageInfoDTO> stageInfoList = null;
        List<ActivityStageSimpleVO> activityStageSimpleVOList = new ArrayList<>();

        if (StringUtils.isNotEmpty(followDetail)) {
            try {
                stageInfoList = objectMapper.readValue(followDetail,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, ActivityStageInfoDTO.class));
            } catch (Exception e) {
                log.error("解析随访计划失败，followDetail={}, msg={}", followDetail, e.getMessage());
            }
        }
        if (CollectionUtil.isEmpty(stageInfoList)) {
            return activityStageSimpleVOList;
        }
        for (ActivityStageInfoDTO activityStageInfoDTO : stageInfoList) {
            ActivitySendRuleInfoDTO activitySendRuleInfoDTO = activityStageInfoDTO.getSendRuleInfo();
            ActivityStageSimpleVO activityStageSimpleVO = new ActivityStageSimpleVO();

            activityStageSimpleVO.setStageName(activityStageInfoDTO.getStageName());
            activityStageSimpleVO.setSendTimeType(activitySendRuleInfoDTO.getSendTimeType());
            activityStageSimpleVO.setSendTimeTypeName(SendTimeTypeEnum.
                    getByValue(activitySendRuleInfoDTO.getSendTimeType()).getDescription());
            activityStageSimpleVO.setTimeType(activitySendRuleInfoDTO.getTimeType());
            activityStageSimpleVO.setTimeTypeName(TimeTypeEnum.
                    getByValue(activitySendRuleInfoDTO.getTimeType()).getDescription());
            activityStageSimpleVO.setTimeNum(activitySendRuleInfoDTO.getTimeNum());

            List<ActivitySendRuleDTO> activitySendRuleDTOList = activitySendRuleInfoDTO.getRuleList();

            List<ActivityRuleSimpleVO> activityRuleSimpleList = new ArrayList<>();
            for (ActivitySendRuleDTO activitySendRuleDTO : activitySendRuleDTOList) {

                List<ActivitySendRuleTypeDTO> filterList = activitySendRuleDTO.getSendRuleTypeList()
                        .stream().filter(e -> ActivitySendRuleTypeEnum.SEND_DAY.getCode().equals(e.getSendRuleType())
                                || ActivitySendRuleTypeEnum.CYCLE_WEEK.getCode().equals(e.getSendRuleType())).collect(Collectors.toList());
                if (CollectionUtil.isEmpty(filterList)) {
                    continue;
                }

                ActivityRuleSimpleVO activityRuleSimpleVO = new ActivityRuleSimpleVO();
                filterList = filterList.stream().sorted((o1, o2) -> o1.getSendRuleType().compareTo(o2.getTimeNum())).collect(Collectors.toList());
                int i = 0;
                StringBuffer sendRuleDescriptionBuffer = new StringBuffer();
                for (ActivitySendRuleTypeDTO activitySendRuleTypeDTO : filterList) {
                    if (i > 0) {
                        sendRuleDescriptionBuffer.append(" 且 ");
                    }
                    if (ActivitySendRuleTypeEnum.CYCLE_WEEK.getCode().equals(activitySendRuleTypeDTO.getSendRuleType())) {

                        sendRuleDescriptionBuffer.append("入组后用药周期≥").append(activitySendRuleTypeDTO.getTimeNum()).append("周");

                    }
                    if (ActivitySendRuleTypeEnum.SEND_DAY.getCode().equals(activitySendRuleTypeDTO.getSendRuleType())) {

                        sendRuleDescriptionBuffer.append("患者").append(activitySendRuleTypeDTO.getTimeNum())
                                .append("天内，未收到相同量表");
                    }
                    i++;
                }
                activityRuleSimpleVO.setSendRuleDescription(sendRuleDescriptionBuffer.toString());
                activityRuleSimpleVO.setSurveyId(activitySendRuleDTO.getBusinessId());
                activityRuleSimpleVO.setSurveyName(activitySendRuleDTO.getBusinessName());
                activityRuleSimpleVO.setSurveyUrl(String.format(customFormReadonlyUrl,activitySendRuleDTO.getBusinessId()));
                activityRuleSimpleList.add(activityRuleSimpleVO);
                activityStageSimpleVO.setActivityRuleSimpleList(activityRuleSimpleList);
                activityStageSimpleVOList.add(activityStageSimpleVO);
            }
        }

        return activityStageSimpleVOList;
    }

    /**
     * 构建入组条件
     *
     * @param groupDetail
     * @return
     */
    private List<String> buildDiagnosisDescription(String groupDetail,Long id) {
        List<String> diagnosisDescription = new ArrayList<>();

        ObjectMapper objectMapper = new ObjectMapper();
        ActivityAllRuleGroupDTO ruleGroupDTO = null;
        if (StringUtils.isNotEmpty(groupDetail)) {
            try {
                ruleGroupDTO = objectMapper.readValue(groupDetail, ActivityAllRuleGroupDTO.class);
            } catch (Exception e) {
                log.error("解析入组条件失败，groupDetail={}, msg={}", groupDetail, e.getMessage());
            }

        }
        //获取入组条件 只获取诊断
        Map<String, List<ActivityGroupRuleDTO>> mapActivityGroupRuleDTOList = null;
        if (Objects.nonNull(ruleGroupDTO)) {
            List<ActivityRuleGroupDTO> activityRuleGroupDTOList = ruleGroupDTO.getRuleGroup();
            for (ActivityRuleGroupDTO activityRuleGroupDTO : activityRuleGroupDTOList) {
                List<ActivityGroupRuleDTO> subActivityRuleGroupDTOList = activityRuleGroupDTO.getRule();
                List<ActivityGroupRuleDTO> filterList = subActivityRuleGroupDTOList.stream().filter(e ->
                        DiagnosisRuleEnum.DIAGNOSIS.getValue().equals(e.getType())).collect(Collectors.toList());
                mapActivityGroupRuleDTOList = filterList.stream().collect(Collectors.groupingBy(e -> e.getCondition()));
            }
        }

        // 配置的不展示诊断前缀
        boolean showDescriptionBoolean = projectDescriptionList.contains(id.toString());
        if (CollectionUtil.isNotEmpty(mapActivityGroupRuleDTOList)) {
            List<ActivityGroupRuleDTO> equalList = mapActivityGroupRuleDTOList.get(ActivityGroupRuleTypeEnum.EQUAL.getCode());
            List<ActivityGroupRuleDTO> noEqualList = mapActivityGroupRuleDTOList.get(ActivityGroupRuleTypeEnum.NO_EQUAL.getCode());
            List<ActivityGroupRuleDTO> includeList = mapActivityGroupRuleDTOList.get(ActivityGroupRuleTypeEnum.INCLUDE.getCode());
            List<ActivityGroupRuleDTO> noIncludeList = mapActivityGroupRuleDTOList.get(ActivityGroupRuleTypeEnum.NO_INCLUDE.getCode());
            if (CollectionUtil.isNotEmpty(equalList)) {
                String equalStr = equalList.stream().map(ActivityGroupRuleDTO::getBusinessName).collect(Collectors.joining(" / "));
                if (showDescriptionBoolean){
                    diagnosisDescription.add(equalStr);
                }else {
                    diagnosisDescription.add(ActivityGroupRuleTypeEnum.EQUAL.getDescription() + equalStr);
                }
            }
            if (CollectionUtil.isNotEmpty(noEqualList)) {
                String equalStr = equalList.stream().map(ActivityGroupRuleDTO::getBusinessName).collect(Collectors.joining(" / "));
                if (showDescriptionBoolean){
                    diagnosisDescription.add(equalStr);
                }else {
                    diagnosisDescription.add(ActivityGroupRuleTypeEnum.NO_EQUAL.getDescription() + equalStr);
                }
            }
            if (CollectionUtil.isNotEmpty(includeList)) {
                String equalStr = includeList.stream().map(ActivityGroupRuleDTO::getBusinessName).collect(Collectors.joining(" / "));
                if (showDescriptionBoolean){
                    diagnosisDescription.add(equalStr);
                }else {
                    diagnosisDescription.add(ActivityGroupRuleTypeEnum.INCLUDE.getDescription() + equalStr);
                }
            }
            if (CollectionUtil.isNotEmpty(noIncludeList)) {
                String equalStr = noIncludeList.stream().map(ActivityGroupRuleDTO::getBusinessName).collect(Collectors.joining(" / "));
                if (showDescriptionBoolean){
                    diagnosisDescription.add(equalStr);
                }else {
                    diagnosisDescription.add(ActivityGroupRuleTypeEnum.NO_INCLUDE.getDescription() + equalStr);
                }
            }
        }
        return diagnosisDescription;
    }

}
