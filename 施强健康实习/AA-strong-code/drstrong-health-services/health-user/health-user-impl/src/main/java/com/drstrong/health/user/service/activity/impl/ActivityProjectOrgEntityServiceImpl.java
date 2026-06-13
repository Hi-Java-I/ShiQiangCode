package com.drstrong.health.user.service.activity.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.config.properties.WorkWomenProperties;
import com.drstrong.health.user.dao.ActivityProjectOrgDao;
import com.drstrong.health.user.dto.ActivityOrgDTO;
import com.drstrong.health.user.dto.request.ActivityScaleQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityOrgQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityOrgUpdateRequest;
import com.drstrong.health.user.dto.request.activity.ProjectOrgDeleteRequest;
import com.drstrong.health.user.dto.request.activity.QueryAuthOrgInfoRequest;
import com.drstrong.health.user.dto.request.activity.SaveProjectOrgRequest;
import com.drstrong.health.user.dto.response.activity.ActivityOrgInfoResponse;
import com.drstrong.health.user.dto.response.activity.ProjectOrgInfoResponse;
import com.drstrong.health.user.entity.ActivityProjectOrgEntity;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.service.activity.IActivityProjectOrgService;
import com.drstrong.health.user.service.activity.IActivityProjectRecordService;
import com.drstrong.health.user.service.wexin.WxApiService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Administrator
 * @description 针对表【activity_project_org(活动项目机构信息表)】的数据库操作Service实现
 * @createDate 2025-03-06 19:45:18
 */
@Service
@Slf4j
public class ActivityProjectOrgEntityServiceImpl extends ServiceImpl<ActivityProjectOrgDao, ActivityProjectOrgEntity> implements IActivityProjectOrgService {

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @Resource
    WxApiService wxApiService;

    @Resource
    WorkWomenProperties workWomenProperties;

    @Override
    public PageResult<ActivityOrgInfoResponse> orgPage(ActivityOrgQueryRequest activityOrgQueryRequest) {
        log.info("activityOrgQueryRequest:{}", JSONObject.toJSONString(activityOrgQueryRequest));
        // 1.获取当前账号有权限的机构id
        Set<Long> hasAuthOrgIds = checkAndGetUserOrgIds(activityOrgQueryRequest.getOperatorId(), activityOrgQueryRequest.getOrgId());
        // 2.查询机构基础信息
        List<ActivityProjectOrgEntity> activityProjectOrgEntityList = listOrgByIds(hasAuthOrgIds);
        if (CollectionUtil.isEmpty(activityProjectOrgEntityList)) {
            return new PageResult<>(Lists.newArrayList(), 0, activityOrgQueryRequest.getPageSize(), activityOrgQueryRequest.getPageNo());
        }
        //3.查询机构的填写情况
        if (activityOrgQueryRequest.getStartTime() == null || activityOrgQueryRequest.getEndTime() == null) {
            activityOrgQueryRequest.setStartTime(DateUtil.beginOfDay(new Date()));
            activityOrgQueryRequest.setEndTime(DateUtil.endOfDay(new Date()));
        }
        ActivityScaleQueryRequest request = ActivityScaleQueryRequest.builder()
                .projectIds(Lists.newArrayList(ActivityEnum.WORK_WOMEN.getId()))
                .orgIds(Lists.newArrayList(hasAuthOrgIds))
                .startTime(activityOrgQueryRequest.getStartTime())
                .endTime(activityOrgQueryRequest.getEndTime())
                .build();
        Map<Long, ActivityOrgDTO> orgRecordMap = activityProjectRecordService.mapOrgAndPatientScale(request).getOrDefault(ActivityEnum.WORK_WOMEN.getId(), Maps.newHashMap());
        // 4.组装最终结果
        Map<Long, ActivityOrgInfoResponse> resultMaps = Maps.newHashMapWithExpectedSize(hasAuthOrgIds.size());
        Map<Long, ActivityProjectOrgEntity> hasAuthOrgIdEntityMap = activityProjectOrgEntityList.stream().collect(Collectors.toMap(ActivityProjectOrgEntity::getId, dto -> dto, (v1, v2) -> v1));
        for (ActivityProjectOrgEntity activityProjectOrgEntity : activityProjectOrgEntityList) {
            if (resultMaps.containsKey(activityProjectOrgEntity.getId())) {
                continue;
            }
            // 如果是一级机构，或者不是一级机构，且没有父机构权限，单独展示为一条记录
            if (Objects.equals(activityProjectOrgEntity.getOrgLevel(), 1) || !hasAuthOrgIdEntityMap.containsKey(activityProjectOrgEntity.getParentOrgId())) {
                ActivityOrgInfoResponse activityOrgInfoResponse = buildAndSetTaskCount(orgRecordMap, activityProjectOrgEntity);
                resultMaps.put(activityProjectOrgEntity.getId(), activityOrgInfoResponse);
                continue;
            }
            // 不是一级机构，但有父机构权限，作为父机构的子机构展示
            if (!resultMaps.containsKey(activityProjectOrgEntity.getParentOrgId())) {
                ActivityProjectOrgEntity parentOrgEntity = hasAuthOrgIdEntityMap.get(activityProjectOrgEntity.getParentOrgId());
                ActivityOrgInfoResponse activityOrgInfoResponse = buildAndSetTaskCount(orgRecordMap, parentOrgEntity);
                resultMaps.put(parentOrgEntity.getId(), activityOrgInfoResponse);
            }
            ActivityOrgInfoResponse activityOrgInfoResponse = buildAndSetTaskCount(orgRecordMap, activityProjectOrgEntity);
            resultMaps.get(activityProjectOrgEntity.getParentOrgId()).getChildActivityOrgInfoList().add(activityOrgInfoResponse);
        }
        List<ActivityOrgInfoResponse> allOrgInfoList = Lists.newArrayList(resultMaps.values());
        allOrgInfoList.sort(Comparator.comparing(ActivityOrgInfoResponse::getId, Comparator.reverseOrder()));
        List<ActivityOrgInfoResponse> resultList = allOrgInfoList.stream().skip((long) (activityOrgQueryRequest.getPageNo() - 1) * activityOrgQueryRequest.getPageSize()).limit(activityOrgQueryRequest.getPageSize()).collect(Collectors.toList());
        // 5.父机构的指标需要合并
        resultList.forEach(activityOrgInfoResponse -> {
            // 如果是子机构，则数值相等，无需处理
            if (ObjectUtil.notEqual(activityOrgInfoResponse.getOrgLevel(), 1) || CollectionUtil.isEmpty(activityOrgInfoResponse.getChildActivityOrgInfoList())) {
                return;
            }
            activityOrgInfoResponse.getChildActivityOrgInfoList().sort(Comparator.comparing(ActivityOrgInfoResponse::getId, Comparator.reverseOrder()));
            // 父机构需要合并统计
            int childQueryFinishTaskCount = activityOrgInfoResponse.getChildActivityOrgInfoList().stream().mapToInt(ActivityOrgInfoResponse::getQueryFinishTaskCount).sum();
            activityOrgInfoResponse.setQueryAllFinishTaskCount(activityOrgInfoResponse.getQueryAllFinishTaskCount() + childQueryFinishTaskCount);
        });
        return new PageResult<>(resultList, resultMaps.size(), activityOrgQueryRequest.getPageSize(), activityOrgQueryRequest.getPageNo());
    }

    /**
     * 设置完成任务数
     */
    private ActivityOrgInfoResponse buildAndSetTaskCount(Map<Long, ActivityOrgDTO> orgRecordMap, ActivityProjectOrgEntity activityProjectOrgEntity) {
        ActivityOrgInfoResponse activityOrgInfoResponse = BeanUtil.copyProperties(activityProjectOrgEntity, ActivityOrgInfoResponse.class);
        ActivityOrgDTO activityOrgDTO = orgRecordMap.get(activityOrgInfoResponse.getOrgId());
        activityOrgInfoResponse.setFinishTaskCount(Objects.nonNull(activityOrgDTO) ? activityOrgDTO.getScaleCount() : 0);
        activityOrgInfoResponse.setQueryFinishTaskCount(Objects.nonNull(activityOrgDTO) ? activityOrgDTO.getRangeScaleCount() : 0);
        activityOrgInfoResponse.setQueryAllFinishTaskCount(activityOrgInfoResponse.getQueryFinishTaskCount());
        activityOrgInfoResponse.setChildActivityOrgInfoList(Lists.newArrayList());
        return activityOrgInfoResponse;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> orgUpdate(ActivityOrgUpdateRequest activityOrgUpdateRequest) {
        log.info("orgUpdate activityOrgUpdateRequest:{}", JSONObject.toJSONString(activityOrgUpdateRequest));
        ActivityProjectOrgEntity activityProjectOrgEntity = BeanUtil.copyProperties(activityOrgUpdateRequest, ActivityProjectOrgEntity.class);
        activityProjectOrgEntity.setChangedBy(UserUtil.getUserId());
        activityProjectOrgEntity.setChangedAt(new Date());
        this.updateById(activityProjectOrgEntity);
        return Result.success();
    }

    @Override
    public ActivityProjectOrgEntity queryOneOrgByProjectId(Long id) {
        if (Objects.isNull(id)) {
            return null;
        }
        LambdaQueryWrapper<ActivityProjectOrgEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectOrgEntity::getProjectId, id)
                .eq(ActivityProjectOrgEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectOrgEntity::getId);
        List<ActivityProjectOrgEntity> list = this.baseMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(list) || Objects.isNull(list.get(0))) {
            return null;
        }
        return list.get(0);
    }


    @Override
    public ActivityProjectOrgEntity queryOrgById(Long orgId) {
        if (Objects.isNull(orgId)) {
            return null;
        }
        return lambdaQuery().eq(ActivityProjectOrgEntity::getId, orgId)
                .eq(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .one();
    }

    @Override
    public List<ActivityProjectOrgEntity> listOrgByIds(Set<Long> orgIds) {
        if (CollectionUtil.isEmpty(orgIds)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().in(ActivityProjectOrgEntity::getId, orgIds)
                .eq(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .list();
    }

    @Override
    public List<ActivityProjectOrgEntity> listOrgByIdsAndRequest(Set<Long> orgIds, QueryAuthOrgInfoRequest queryAuthOrgInfoRequest) {
        if (CollectionUtil.isEmpty(orgIds)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().in(ActivityProjectOrgEntity::getId, orgIds)
                .eq(Objects.nonNull(queryAuthOrgInfoRequest.getOrgLevel()), ActivityProjectOrgEntity::getOrgLevel, queryAuthOrgInfoRequest.getOrgLevel())
                .like(StrUtil.isNotBlank(queryAuthOrgInfoRequest.getQueryKeyword()), ActivityProjectOrgEntity::getOrgName, queryAuthOrgInfoRequest.getQueryKeyword())
                .eq(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .list();
    }

    @Override
    public List<ActivityProjectOrgEntity> queryOrgByParentId(Long parentOrgId) {
        if (Objects.isNull(parentOrgId)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(ActivityProjectOrgEntity::getParentOrgId, parentOrgId)
                .eq(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .list();
    }

    @Override
    public List<ActivityProjectOrgEntity> queryOrgByProjectId(Long projectId) {
        if (Objects.isNull(projectId)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(ActivityProjectOrgEntity::getProjectId, projectId)
                .eq(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .list();
    }

    /**
     * 根据条件查询
     *
     * @author liuqiuyi
     * @date 2025/5/16 10:12
     */
    @Override
    public List<ActivityProjectOrgEntity> queryOrgByRequest(QueryAuthOrgInfoRequest queryAuthOrgInfoRequest) {
        if (Objects.isNull(queryAuthOrgInfoRequest.getProjectId())) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(ActivityProjectOrgEntity::getProjectId, queryAuthOrgInfoRequest.getProjectId())
                .eq(Objects.nonNull(queryAuthOrgInfoRequest.getOrgLevel()), ActivityProjectOrgEntity::getOrgLevel, queryAuthOrgInfoRequest.getOrgLevel())
                .like(StrUtil.isNotBlank(queryAuthOrgInfoRequest.getQueryKeyword()), ActivityProjectOrgEntity::getOrgName, queryAuthOrgInfoRequest.getQueryKeyword())
                .eq(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .list();
    }

    @Override
    public ActivityProjectOrgEntity queryOrgByProjectIdAndName(Long projectId, String orgName) {
        if (Objects.isNull(projectId) || StrUtil.isBlank(orgName)) {
            return null;
        }
        return lambdaQuery().eq(ActivityProjectOrgEntity::getProjectId, projectId)
                .eq(ActivityProjectOrgEntity::getOrgName, orgName)
                .eq(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .one();
    }

    /**
     * 项目机构删除
     *
     * @param projectOrgDeleteRequest
     * @author liuqiuyi
     * @date 2025/5/15 13:38
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void projectOrgDelete(ProjectOrgDeleteRequest projectOrgDeleteRequest) {
        log.info("执行活动项目机构删除，参数为：{}", JSONUtil.toJsonStr(projectOrgDeleteRequest));
        // 1.查询机构信息
        ActivityProjectOrgEntity activityProjectOrgEntity = queryOrgById(projectOrgDeleteRequest.getOrgId());
        Assert.notNull(activityProjectOrgEntity, () -> new BusinessException("项目机构不存在"));
        List<Long> needDeleteOrgIds = Lists.newArrayList(activityProjectOrgEntity.getId());
        // 2.如果是父机构，连同子机构一并删除
        List<ActivityProjectOrgEntity> activityProjectOrgEntityList = queryOrgByParentId(activityProjectOrgEntity.getId());
        if (CollectionUtil.isNotEmpty(activityProjectOrgEntityList)) {
            List<Long> childOrgIds = activityProjectOrgEntityList.stream().map(ActivityProjectOrgEntity::getId).collect(Collectors.toList());
            log.info("当前删除的机构是父机构，对应的子机构将一起删除，删除的子机构为：{}", JSONUtil.toJsonStr(childOrgIds));
            needDeleteOrgIds.addAll(childOrgIds);
        }
        // 3.删除
        boolean update = lambdaUpdate().in(ActivityProjectOrgEntity::getId, needDeleteOrgIds)
                .eq(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(ActivityProjectOrgEntity::getChangedBy, projectOrgDeleteRequest.getOperateId())
                .set(ActivityProjectOrgEntity::getDelFlag, DelFlagEnum.YES.getValue())
                .update();
        Assert.isTrue(update, () -> new BusinessException("删除机构失败"));
    }

    /**
     * 项目机构保存
     *
     * @param saveProjectOrgRequest
     * @author liuqiuyi
     * @date 2025/5/15 14:24
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveProjectOrg(SaveProjectOrgRequest saveProjectOrgRequest) {
        log.info("执行项目机构保存，参数为：{}", JSONUtil.toJsonStr(saveProjectOrgRequest));
        // 1.判断父机构是否存在
        if (Objects.nonNull(saveProjectOrgRequest.getParentOrgId())) {
            ActivityProjectOrgEntity activityProjectOrgEntity = queryOrgById(saveProjectOrgRequest.getParentOrgId());
            Assert.notNull(activityProjectOrgEntity, () -> new BusinessException("项目父机构不存在"));
            saveProjectOrgRequest.setOrgLevel(activityProjectOrgEntity.getOrgLevel() + 1);
        }
        // 判断机构名称是否存在
        ActivityProjectOrgEntity projectOrgEntityByOrgName = queryOrgByProjectIdAndName(saveProjectOrgRequest.getProjectId(), saveProjectOrgRequest.getOrgName());
        Assert.isNull(projectOrgEntityByOrgName, () -> new BusinessException("该项目下机构名称已经存在"));
        // 2.保存机构信息
        ActivityProjectOrgEntity activityProjectOrgEntity = ActivityProjectOrgEntity.builder()
                .orgName(saveProjectOrgRequest.getOrgName())
                .projectId(saveProjectOrgRequest.getProjectId())
                .leaderName(saveProjectOrgRequest.getLeaderName())
                .planTaskCount(saveProjectOrgRequest.getPlanTaskCount())
                .parentOrgId(Objects.nonNull(saveProjectOrgRequest.getParentOrgId()) ? saveProjectOrgRequest.getParentOrgId() : 0)
                .orgType(0)
                .orgLevel(Objects.isNull(saveProjectOrgRequest.getOrgLevel()) ? 1 : saveProjectOrgRequest.getOrgLevel())
                .createdAt(new Date())
                .changedAt(new Date())
                .createdBy(saveProjectOrgRequest.getOperatorId())
                .changedBy(saveProjectOrgRequest.getOperatorId())
                .build();
        save(activityProjectOrgEntity);
        // 3.调用微信获取二维码
        String weiXinLimitUrl = wxApiService.getWeiXinLimitUrl(saveProjectOrgRequest.getProjectId(), activityProjectOrgEntity.getId());
        boolean update = lambdaUpdate().eq(ActivityProjectOrgEntity::getId, activityProjectOrgEntity.getId())
                .set(ActivityProjectOrgEntity::getPatientQrcode, weiXinLimitUrl)
                .update();
        if (!update) {
            throw new BusinessException("更新机构患者小程序码失败");
        }
        return activityProjectOrgEntity.getId();
    }

    /**
     * 查询有权限的机构id
     *
     * @param queryAuthOrgInfoRequest
     * @author liuqiuyi
     * @date 2025/5/15 16:43
     */
    @Override
    public List<ProjectOrgInfoResponse> queryAuthOrgInfo(QueryAuthOrgInfoRequest queryAuthOrgInfoRequest) {
        Assert.isTrue(Objects.nonNull(queryAuthOrgInfoRequest.getProjectId()) && Objects.nonNull(queryAuthOrgInfoRequest.getUserId()), () -> new BusinessException("用户id和项目id不能为空"));
        // 1.目前仅支持职业女性
        Assert.isTrue(Objects.equals(ActivityEnum.WORK_WOMEN.getId(), queryAuthOrgInfoRequest.getProjectId()), () -> new BusinessException("当前项目不支持获取机构权限"));
        // 2.获取用户的权限配置
        Set<Long> userOrgIds = workWomenProperties.getUserOrgIds(queryAuthOrgInfoRequest.getUserId());
        if (CollectionUtil.isEmpty(userOrgIds)) {
            log.info("当前账户没有任何数据权限,请找对应负责人进行配置,用户Id为:{}", queryAuthOrgInfoRequest.getUserId());
            return Lists.newArrayList();
        }
        List<ProjectOrgInfoResponse> orgInfoResponseList;
        // 如果权限列表仅有一个，且为-1，默认查询所有的机构权限
        if (userOrgIds.size() == 1 && userOrgIds.contains(-1L)) {
            orgInfoResponseList = queryOrgByRequest(queryAuthOrgInfoRequest).stream().map(activityProjectOrgEntity -> ProjectOrgInfoResponse.builder()
                    .orgId(activityProjectOrgEntity.getId())
                    .orgName(activityProjectOrgEntity.getOrgName())
                    .orgLevel(activityProjectOrgEntity.getOrgLevel())
                    .build()
            ).collect(Collectors.toList());
        } else {
            orgInfoResponseList = listOrgByIdsAndRequest(userOrgIds, queryAuthOrgInfoRequest).stream().map(activityProjectOrgEntity -> ProjectOrgInfoResponse.builder()
                    .orgId(activityProjectOrgEntity.getId())
                    .orgName(activityProjectOrgEntity.getOrgName())
                    .orgLevel(activityProjectOrgEntity.getOrgLevel())
                    .build()
            ).collect(Collectors.toList());
        }
        log.info("当前查询条件为:{},具有权限的机构id为:{}", JSONUtil.toJsonStr(queryAuthOrgInfoRequest), JSONUtil.toJsonStr(userOrgIds));
        return orgInfoResponseList;
    }

    /**
     * 查询当前账号的机构权限
     *
     * @param userId
     * @param queryOrgId
     * @author liuqiuyi
     * @date 2025/5/16 17:16
     */
    @Override
    public Set<Long> checkAndGetUserOrgIds(Long userId, Long queryOrgId) {
        QueryAuthOrgInfoRequest queryAuthOrgInfoRequest = QueryAuthOrgInfoRequest.builder().projectId(ActivityEnum.WORK_WOMEN.getId()).userId(userId).build();
        Set<Long> hasAuthOrgIds = queryAuthOrgInfo(queryAuthOrgInfoRequest).stream().map(ProjectOrgInfoResponse::getOrgId).collect(Collectors.toSet());
        if (Objects.nonNull(queryOrgId) && !hasAuthOrgIds.contains(queryOrgId)) {
            throw new BusinessException("当前查询的机构没有访问权限");
        }
        if (Objects.isNull(queryOrgId)) {
            return hasAuthOrgIds;
        }
        // 如果查询的是父机构，则返回父机构+有权限的子机构,如果是子机构，仅返回子机构id
        ActivityProjectOrgEntity activityProjectOrgEntity = queryOrgById(queryOrgId);
        Assert.notNull(activityProjectOrgEntity, () -> new BusinessException("机构不存在"));
        if (ObjectUtil.notEqual(1, activityProjectOrgEntity.getOrgLevel())) {
            return Sets.newHashSet(queryOrgId);
        }
        Set<Long> childOrgIds = queryOrgByParentId(queryOrgId).stream().map(ActivityProjectOrgEntity::getId).filter(hasAuthOrgIds::contains).collect(Collectors.toSet());
        childOrgIds.add(queryOrgId);
        return childOrgIds;
    }
}




