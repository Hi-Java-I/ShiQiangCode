package cn.strong.letao.work.task.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.app.center.model.response.AppDetailResponse;
import cn.strong.letao.app.center.remote.api.AcDetailRemoteApi;
import cn.strong.letao.work.order.constants.task.TagTypeEnum;
import cn.strong.letao.work.order.model.request.task.TaskTypeConfigRequest;
import cn.strong.letao.work.order.model.request.task.TaskTypeQueryRequest;
import cn.strong.letao.work.order.model.response.task.TaskTypeConfigResp;
import cn.strong.letao.work.task.dao.TaskTypeConfigDao;
import cn.strong.letao.work.task.entity.TaskTypeConfig;
import cn.strong.letao.work.task.dto.TaskTypeConfigParentRelation;
import cn.strong.letao.work.task.service.ITaskTypeConfigService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务配置获取
 *
 * @author szz
 * @date 2023/5/24 10:57
 */
@Slf4j
@RefreshScope
@Service
public class TaskTypeConfigServiceImpl implements ITaskTypeConfigService {
    @Resource
    private TaskTypeConfigDao taskTypeConfigDao;

    @Resource
    private AcDetailRemoteApi acDetailRemoteApi;

    @Value("${person.schedule.id}")
    public Long personScheduleId;

    @Override
    public List<TaskTypeConfigResp> getTypeTreeByTagType(Integer tagType, Long orgRootId, String appId) {
        TaskTypeQueryRequest request = new TaskTypeQueryRequest();
        request.setTagType(tagType);
        request.setOrgRootId(orgRootId);
        request.setAppId(appId);
        List<TaskTypeConfig> tppeList = taskTypeConfigDao.getTypeList(request);
        List<TaskTypeConfigResp> typeTree = new ArrayList<>();
        //只写两层，多层需要重写
        tppeList.forEach(taskTypeConfig -> {
            if (Objects.equals(taskTypeConfig.getTagType(), tagType) && Objects.nonNull(taskTypeConfig) && Objects.equals(taskTypeConfig.getParentId(), -1L)) {
                TaskTypeConfigResp taskTypeConfigResp = new TaskTypeConfigResp();
                taskTypeConfigResp.setBusinessCode(taskTypeConfig.getBusinessCode());
                BeanUtils.copyProperties(taskTypeConfig, taskTypeConfigResp);
                typeTree.add(taskTypeConfigResp);
            }
        });
        for (TaskTypeConfigResp resp : typeTree) {
            List<TaskTypeConfig> collect = tppeList.stream().filter(taskTypeConfig -> Objects.equals(taskTypeConfig.getTagType(), tagType) && Objects.equals(taskTypeConfig.getParentId(), resp.getId())).collect(Collectors.toList());
            List<TaskTypeConfigResp> subResps = new ArrayList<>();
            collect.forEach(taskTypeConfig -> {
                TaskTypeConfigResp taskTypeConfigResp = new TaskTypeConfigResp();
                taskTypeConfigResp.setBusinessCode(taskTypeConfig.getBusinessCode());
                BeanUtils.copyProperties(taskTypeConfig, taskTypeConfigResp);
                subResps.add(taskTypeConfigResp);
            });
            if (CollectionUtils.isNotEmpty(subResps)) {
                resp.setSubTaskTypeList(subResps);
            }
        }
//        if (Objects.equals(tagType, TagTypeEnum.SCHEDULE.getCode())) {
//            TaskTypeConfig taskTypeConfig = taskTypeConfigDao.getBaseMapper().selectById(personScheduleId);
//            if (Objects.nonNull(taskTypeConfig)) {
//                TaskTypeConfigResp taskTypeConfigResp = new TaskTypeConfigResp();
//                BeanUtils.copyProperties(taskTypeConfig, taskTypeConfigResp);
//                taskTypeConfigResp.setBusinessCode(taskTypeConfig.getBusinessCode());
//                typeTree.add(taskTypeConfigResp);
//            }
//        }
        return typeTree;
    }

    @Override
    public List<TaskTypeConfigResp> getTypeTreeByTagType(Integer tagType, Long orgRootId, Collection<String> appIds) {
        if (CollectionUtils.isEmpty(appIds)) {
            return Collections.emptyList();
        }
        TaskTypeQueryRequest request = new TaskTypeQueryRequest();
        request.setTagType(tagType);
        request.setOrgRootId(orgRootId);
        List<TaskTypeConfig> typeList = taskTypeConfigDao.getTypeList(request);
        typeList.removeIf(type -> !appIds.contains(type.getAppId()));
        if (CollectionUtils.isEmpty(typeList)) {
            return Collections.emptyList();
        }
        List<TaskTypeConfigResp> typeTree = new ArrayList<>();
        //只写两层，多层需要重写
        typeList.forEach(taskTypeConfig -> {
            if (Objects.equals(taskTypeConfig.getTagType(), tagType) && Objects.nonNull(taskTypeConfig) && Objects.equals(taskTypeConfig.getParentId(), -1L)) {
                TaskTypeConfigResp taskTypeConfigResp = new TaskTypeConfigResp();
                taskTypeConfigResp.setBusinessCode(taskTypeConfig.getBusinessCode());
                BeanUtils.copyProperties(taskTypeConfig, taskTypeConfigResp);
                typeTree.add(taskTypeConfigResp);
            }
        });
        for (TaskTypeConfigResp resp : typeTree) {
            List<TaskTypeConfig> collect = typeList.stream().filter(taskTypeConfig -> Objects.equals(taskTypeConfig.getTagType(), tagType) && Objects.equals(taskTypeConfig.getParentId(), resp.getId())).collect(Collectors.toList());
            List<TaskTypeConfigResp> subResps = new ArrayList<>();
            collect.forEach(taskTypeConfig -> {
                TaskTypeConfigResp taskTypeConfigResp = new TaskTypeConfigResp();
                taskTypeConfigResp.setBusinessCode(taskTypeConfig.getBusinessCode());
                BeanUtils.copyProperties(taskTypeConfig, taskTypeConfigResp);
                subResps.add(taskTypeConfigResp);
            });
            if (CollectionUtils.isNotEmpty(subResps)) {
                resp.setSubTaskTypeList(subResps);
            }
        }
//        if (Objects.equals(tagType, TagTypeEnum.SCHEDULE.getCode())) {
//            TaskTypeConfig taskTypeConfig = taskTypeConfigDao.getBaseMapper().selectById(personScheduleId);
//            if (Objects.nonNull(taskTypeConfig)) {
//                TaskTypeConfigResp taskTypeConfigResp = new TaskTypeConfigResp();
//                BeanUtils.copyProperties(taskTypeConfig, taskTypeConfigResp);
//                typeTree.add(taskTypeConfigResp);
//            }
//        }
        return typeTree;
    }

    @Override
    public List<TaskTypeConfig> getTypeConfigByTagType(Integer tagType) {
        LambdaQueryWrapper<TaskTypeConfig> qw = new LambdaQueryWrapper<>();
        qw.eq(TaskTypeConfig::getTagType, tagType);
        return taskTypeConfigDao.getBaseMapper().selectList(qw);
    }

    @Override
    public List<TaskTypeConfigParentRelation> getTypeConfigRoots(Set<Long> typeIds) {
        return taskTypeConfigDao.getRootTypeConfig(typeIds);
    }

    @Override
    public List<TaskTypeConfig> getSubConfigs(List<Long> taskTypes) {
        LambdaQueryWrapper<TaskTypeConfig> qw = new LambdaQueryWrapper<>();
        qw.in(TaskTypeConfig::getParentId, taskTypes);
        return taskTypeConfigDao.getBaseMapper().selectList(qw);
    }

    @Override
    public List<TaskTypeConfigResp> getTypeConfigList(TaskTypeQueryRequest request) {
        List<TaskTypeConfig> tppeList = taskTypeConfigDao.getTypeList(request);
        return BeanUtil.copyToList(tppeList, TaskTypeConfigResp.class);
    }

    @Override
    public TaskTypeConfig getTaskConfigById(Long taskTypeId) {
//        TaskTypeConfig taskTypeConfig = taskTypeConfigDao.getBaseMapper().selectById(taskTypeId);
//        while (!Objects.equals(taskTypeConfig.getParentId(), -1L)) {
//            taskTypeConfig = taskTypeConfigDao.getBaseMapper().selectById(taskTypeConfig.getParentId());
//        }
//        return taskTypeConfig;
        return taskTypeConfigDao.getById(taskTypeId);
    }

    @Override
    public TaskTypeConfigResp create(TaskTypeConfigRequest request) {
        TaskTypeConfig taskTypeConfig = new TaskTypeConfig();
        BeanUtil.copyProperties(request, taskTypeConfig);
        if (CollectionUtils.isNotEmpty(request.getUrlDTOList())) {
            taskTypeConfig.setUrls(JsonUtils.toJSONString(request.getUrlDTOList()));
        }

        if (StringUtils.isEmpty(request.getIconUrl())) {
            String logoUrl = getLogoUrlByAppId(request.getAppId());
            taskTypeConfig.setIconUrl(logoUrl);
        }

        taskTypeConfig = taskTypeConfigDao.create(taskTypeConfig);
        return BeanUtil.copyProperties(taskTypeConfig, TaskTypeConfigResp.class);
    }

    @Value("${calendar.appId:}")
    private String calendarAppId = null;

    @Value("${od.appId:}")
    private String ODAppId = null;

    @Value("${duteweek.appId:}")
    private String duteWeekAppId = null;

    @Value("${course.appId:}")
    private String courseAppId = null;

    @Value("${meeting.appId:}")
    private String meetingAppId = null;

    @Value("${oa.appId:}")
    private String oaAppId = null;

    @Override
    public Boolean init(Long orgRootId) {
        if (StringUtils.isNotEmpty(calendarAppId)) {
            calendarInit(orgRootId, calendarAppId);
        }
        if (StringUtils.isNotEmpty(ODAppId)) {
            ODInit(orgRootId, ODAppId);
        }
        if (StringUtils.isNotEmpty(duteWeekAppId)) {
            duteWeekInit(orgRootId, duteWeekAppId);
        }
        if (StringUtils.isNotEmpty(courseAppId)) {
            courseInit(orgRootId, courseAppId);
        }
        if (StringUtils.isNotEmpty(meetingAppId)) {
            meetingInit(orgRootId, meetingAppId);
        }
        if (StringUtils.isNotEmpty(oaAppId)) {
            oaInit(orgRootId, oaAppId);
        }
        return true;
    }

    @Override
    public boolean appInit(Long orgRootId, String appId) {
        if (Objects.equals(appId, calendarAppId)) {
            calendarInit(orgRootId, calendarAppId);
        } else if (Objects.equals(appId, ODAppId)) {
            ODInit(orgRootId, ODAppId);
        } else if (Objects.equals(appId, duteWeekAppId)) {
            duteWeekInit(orgRootId, duteWeekAppId);
        } else if (Objects.equals(appId, courseAppId)) {
            courseInit(orgRootId, courseAppId);
        } else if (Objects.equals(appId, meetingAppId)) {
            meetingInit(orgRootId, meetingAppId);
        } else if (Objects.equals(appId, oaAppId)) {
            oaInit(orgRootId, oaAppId);
        } else {
            log.warn("appInit暂无此应用配置初始化, appId={}", appId);
            return false;
        }

        return true;
    }

    @Override
    public List<Long> getIdsByIdsAndTagType(Set<Long> ids, Integer tagType) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        List<TaskTypeConfig> taskTypeIdEntities = taskTypeConfigDao.lambdaQuery()
                .in(TaskTypeConfig::getId, ids)
                .eq(TaskTypeConfig::getTagType, tagType)
                .select(TaskTypeConfig::getId)
                .list();
        return CollectionUtils.convertList(taskTypeIdEntities, TaskTypeConfig::getId);
    }

    private String getLogoUrlByAppId(String appId) {
        Result<AppDetailResponse> appResult = acDetailRemoteApi.getByAppId(appId);
        AppDetailResponse appDetailResponse = appResult.getData();
        Asserts.notNull(appDetailResponse, "应用信息不存在");
        return appDetailResponse.getLogoUrl();
    }

    private void calendarInit(Long orgRootId, String appId) {
        String logoUrl = getLogoUrlByAppId(appId);

        TaskTypeConfig taskTypeConfig = new TaskTypeConfig("行事历", "", TagTypeEnum.TODO.getCode(), "", orgRootId, appId, -1L, logoUrl);
        TaskTypeConfig xing = taskTypeConfigDao.create(taskTypeConfig);
        TaskTypeConfig taskTypeConfig1 = new TaskTypeConfig("行事历审批", "APPROVE", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 1, \"url\": \"https://letao.cnstrong.cn/letao-calendar-web/#/calendar/${id}\"}]", orgRootId, appId, xing.getId(), logoUrl);
        TaskTypeConfig taskTypeConfig2 = new TaskTypeConfig("行事历协作", "COORDINATION", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 1, \"url\": \"https://letao.cnstrong.cn/letao-calendar-web/#/calendar/${id}\"}]", orgRootId, appId, xing.getId(), logoUrl);
        taskTypeConfigDao.create(taskTypeConfig1);
        taskTypeConfigDao.create(taskTypeConfig2);

        TaskTypeConfig taskTypeConfig3 = new TaskTypeConfig("行事历", "", TagTypeEnum.SCHEDULE.getCode(), "", orgRootId, appId, -1L, logoUrl);
        TaskTypeConfig xingSche = taskTypeConfigDao.create(taskTypeConfig3);
        TaskTypeConfig taskTypeConfig4 = new TaskTypeConfig("行事历指派任务", "ASSIGN", TagTypeEnum.SCHEDULE.getCode(), "", orgRootId, appId, xingSche.getId(), logoUrl);
        taskTypeConfigDao.create(taskTypeConfig4);
    }

    private void ODInit(Long orgRootId, String appId) {
        String logoUrl = getLogoUrlByAppId(appId);

        TaskTypeConfig taskTypeConfig = new TaskTypeConfig("公文管理", "", TagTypeEnum.TODO.getCode(), "", orgRootId, appId, -1L, logoUrl);
        TaskTypeConfig OD = taskTypeConfigDao.create(taskTypeConfig);
        TaskTypeConfig taskTypeConfig1 = new TaskTypeConfig("收文审批", "OD-RECEIVING", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 1, \"url\": \"https://letao.cnstrong.cn/official-document-manage/#/process/register-paper?id=${id}\"}]", orgRootId, appId, OD.getId(), logoUrl);
        TaskTypeConfig taskTypeConfig2 = new TaskTypeConfig("发文审批", "OD-SENDING", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 1, \"url\": \"https://letao.cnstrong.cn/official-document-manage/#/process/draft-paper?id=${id}\"}]", orgRootId, appId, OD.getId(), logoUrl);
        taskTypeConfigDao.create(taskTypeConfig1);
        taskTypeConfigDao.create(taskTypeConfig2);
    }

    private void duteWeekInit(Long orgRootId, String appId) {
        String logoUrl = getLogoUrlByAppId(appId);

        TaskTypeConfig taskTypeConfig = new TaskTypeConfig("值日值周", "", TagTypeEnum.TODO.getCode(), "", orgRootId, appId, -1L, logoUrl);
        TaskTypeConfig duteWeek = taskTypeConfigDao.create(taskTypeConfig);
        TaskTypeConfig taskTypeConfig1 = new TaskTypeConfig("德育管评", "MORAL_EDU", TagTypeEnum.TODO.getCode(), "", "[{\"type\":1,\"url\":\"https://letao.cnstrong.cn/letao-duty-week/#/taskManager/details?taskId=${taskId}\"},{\"type\":2,\"url\":\"https://letao.cnstrong.cn/letao-duty-week-h5/#/tag/${taskId}/base\"}]", orgRootId, appId, duteWeek.getId(), logoUrl);
        TaskTypeConfig taskTypeConfig2 = new TaskTypeConfig("任务安排", "OTHER", TagTypeEnum.TODO.getCode(), "", "[{\"type\":1,\"url\":\"https://letao.cnstrong.cn/letao-duty-week/#/taskManager/details?taskId=${taskId}\"},{\"type\":2,\"url\":\"https://letao.cnstrong.cn/letao-duty-week-h5/#/tag/${taskId}/base\"}]", orgRootId, appId, duteWeek.getId(), logoUrl);
        taskTypeConfigDao.create(taskTypeConfig1);
        taskTypeConfigDao.create(taskTypeConfig2);
    }

    private void courseInit(Long orgRootId, String appId) {
        String logoUrl = getLogoUrlByAppId(appId);

        TaskTypeConfig taskTypeConfig = new TaskTypeConfig("排课", "", TagTypeEnum.SCHEDULE.getCode(), "", orgRootId, appId, -1L, logoUrl);
        TaskTypeConfig course = taskTypeConfigDao.create(taskTypeConfig);
        TaskTypeConfig taskTypeConfig1 = new TaskTypeConfig("课表", "KEBIAO", TagTypeEnum.SCHEDULE.getCode(), "", orgRootId, appId, course.getId(), logoUrl);
        taskTypeConfigDao.create(taskTypeConfig1);
    }

    private void meetingInit(Long orgRootId, String appId) {
        String logoUrl = getLogoUrlByAppId(appId);

        TaskTypeConfig taskTypeConfig = new TaskTypeConfig("在线会议", "", TagTypeEnum.SCHEDULE.getCode(), "", orgRootId, appId, -1L, logoUrl);
        TaskTypeConfig course = taskTypeConfigDao.create(taskTypeConfig);
        TaskTypeConfig taskTypeConfig1 = new TaskTypeConfig("会议列表", "MEETING", TagTypeEnum.SCHEDULE.getCode(), "", orgRootId, appId, course.getId(), logoUrl);
        taskTypeConfigDao.create(taskTypeConfig1);
    }

    private void oaInit(Long orgRootId, String appId) {
        String logoUrl = getLogoUrlByAppId(appId);

        TaskTypeConfig taskTypeConfig = new TaskTypeConfig("OA", "", TagTypeEnum.TODO.getCode(), "", orgRootId, appId, -1L, logoUrl);
        TaskTypeConfig oa = taskTypeConfigDao.create(taskTypeConfig);
        Long parentId = oa.getId();
        TaskTypeConfig taskTypeConfig1 = new TaskTypeConfig("工作流", "1", TagTypeEnum.TODO.getCode(), "","[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/approve-the-form?rowId=${rowId}&key=Todo\"}]",  orgRootId, appId, parentId, logoUrl);
        TaskTypeConfig taskTypeConfig2 = new TaskTypeConfig("考勤地点备案", "2", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/approve-location?formId=${formId}\"}]", orgRootId, appId, parentId, logoUrl);
        TaskTypeConfig taskTypeConfig3 = new TaskTypeConfig("异常出勤修改", "3", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/abnormal-attendance-edit${params}\"}]", orgRootId, appId, parentId, logoUrl);
        TaskTypeConfig taskTypeConfig4 = new TaskTypeConfig("外勤确认", "4", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/outside-attendance-approval?rowId=${rowId}&orgId=${orgId}\"}]", orgRootId, appId, parentId, logoUrl);
        TaskTypeConfig taskTypeConfig5 = new TaskTypeConfig("异常出勤修改-签退缺卡", "5", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/abnormal-attendance-edit${params}\"}]", orgRootId, appId, parentId, logoUrl);
        TaskTypeConfig taskTypeConfig6 = new TaskTypeConfig("BD每日工作反馈表", "6", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/approve-sponsor${params}\"}]", orgRootId, appId, parentId, logoUrl);
        TaskTypeConfig taskTypeConfig7 = new TaskTypeConfig("BD拜访工作反馈表", "7", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/approve-sponsor${params}\"}]", orgRootId, appId, parentId, logoUrl);
        TaskTypeConfig taskTypeConfig8 = new TaskTypeConfig("其他工作反馈表", "8", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/approve-sponsor${params}\"}]", orgRootId, appId, parentId, logoUrl);
        TaskTypeConfig taskTypeConfig9 = new TaskTypeConfig("BD工作分析", "9", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/bd-work-analysis/group?from=todo${params}\"}]", orgRootId, appId, parentId, logoUrl);
        TaskTypeConfig taskTypeConfig10 = new TaskTypeConfig("迟到早退/忘打卡次数待办", "10", TagTypeEnum.TODO.getCode(), "", "[{\"type\": 2, \"url\": \"https://${domain}/oa-mobile-front/index.html#/abnormal-tip?abnormalType=${abnormalType}&todoId=${todoId}&userName=${userName}&doStatus=${doStatus}\"}]", orgRootId, appId, parentId, logoUrl);
        taskTypeConfigDao.create(taskTypeConfig1);
        taskTypeConfigDao.create(taskTypeConfig2);
        taskTypeConfigDao.create(taskTypeConfig3);
        taskTypeConfigDao.create(taskTypeConfig4);
        taskTypeConfigDao.create(taskTypeConfig5);
        taskTypeConfigDao.create(taskTypeConfig6);
        taskTypeConfigDao.create(taskTypeConfig7);
        taskTypeConfigDao.create(taskTypeConfig8);
        taskTypeConfigDao.create(taskTypeConfig9);
        taskTypeConfigDao.create(taskTypeConfig10);
    }
}
