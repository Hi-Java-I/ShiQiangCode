package cn.strong.letao.work.task.facade;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.app.center.model.response.apporg.AppOrgResponse;
import cn.strong.letao.app.center.remote.api.AcAppRefRemoteApi;
import cn.strong.letao.work.order.constants.SystemIdEnum;
import cn.strong.letao.work.order.constants.task.TagTypeEnum;
import cn.strong.letao.work.order.constants.task.TaskConstants;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.dto.UrlContentDTO;
import cn.strong.letao.work.order.model.request.task.TaskEditEventReq;
import cn.strong.letao.work.order.model.request.task.TaskExtraInfoDTO;
import cn.strong.letao.work.order.model.request.task.TaskTypeQueryRequest;
import cn.strong.letao.work.order.model.response.task.PersonScheduleGroupResponse;
import cn.strong.letao.work.order.model.response.task.TaskTypeConfigResp;
import cn.strong.letao.work.task.config.TaskTypeConfigProperties;
import cn.strong.letao.work.task.dao.TaskTypeConfigDao;
import cn.strong.letao.work.task.entity.TaskTypeConfig;
import cn.strong.letao.work.task.service.ITaskTypeConfigService;
import cn.strong.letao.work.task.service.IUserService;
import cn.strong.model.auth.BaseUserInfo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

import static cn.strong.letao.work.order.constants.task.TaskConstants.TASK_ID;

/**
 * 任务配置应用层
 *
 * @author szz
 * @date 2023/6/9 9:40
 */
@Service
@Slf4j
public class TaskTypeConfigFacade {

    @Resource
    private ITaskTypeConfigService taskTypeConfigService;

    @Resource
    private IUserService userService;

    @Resource
    private TaskTypeConfigDao taskTypeConfigDao;

    @Resource
    private AcAppRefRemoteApi appRefRemoteApi;
    @Resource
    private TaskTypeConfigProperties taskTypeConfigProperties;

    @Resource
    private PersonScheduleGroupFacade personScheduleGroupFacade;

    @Value("${person.schedule.id}")
    public Long personScheduleId;

    public List<TaskTypeConfigResp> getTypeTreeByTagType(Integer tagType, String appId, BaseUserInfo baseUserInfo) {
        //TODO 这里是获取一个机构，进入时候的机构信息
        Long userCurrentOrgRootId = userService.getUserCurrentOrgRootId(baseUserInfo);
        return taskTypeConfigService.getTypeTreeByTagType(tagType, userCurrentOrgRootId, appId);
    }

    public List<TaskTypeConfigResp> getTypeTreeByTagType(Integer tagType, String appId, BaseUserInfo baseUserInfo, Boolean hasOrgApp) {
        log.info("getTypeTreeByTagType tagType={}, appId={}, hasOrgApp={}", tagType, appId, hasOrgApp);
        Long userCurrentOrgRootId = userService.getUserCurrentOrgRootId(baseUserInfo);
        if (!BooleanUtils.isTrue(hasOrgApp) || StringUtils.isNotBlank(appId)) {
            return taskTypeConfigService.getTypeTreeByTagType(tagType, userCurrentOrgRootId, appId);
        }

        Set<String> orgAppIds = getOrgAppIds(userCurrentOrgRootId, tagType);
        if (CollectionUtils.isEmpty(orgAppIds)) {
            return Collections.emptyList();
        }

        List<TaskTypeConfigResp> taskTypeConfigRespList = taskTypeConfigService.getTypeTreeByTagType(tagType, userCurrentOrgRootId, appId);
        taskTypeConfigRespList.removeIf(taskTypeConfigResp -> !orgAppIds.contains(taskTypeConfigResp.getAppId()));

        Set<String> orgConfigAppIds = CollectionUtils.convertToSet(taskTypeConfigRespList, TaskTypeConfigResp::getAppId);

        Collection<String> subAppIds = org.apache.commons.collections4.CollectionUtils.subtract(orgAppIds, orgConfigAppIds);
        if (CollectionUtils.isEmpty(subAppIds)) {
            return taskTypeConfigRespList;
        }

        List<TaskTypeConfigResp> globalTypeConfigRespList = taskTypeConfigService.getTypeTreeByTagType(tagType, 0L, subAppIds);
        if (CollectionUtils.isNotEmpty(globalTypeConfigRespList)) {
            taskTypeConfigRespList.addAll(globalTypeConfigRespList);
        }
        return taskTypeConfigRespList;
    }

    public List<TaskTypeConfigResp> getConfigTreeByTagType(Integer tagType, String appId, BaseUserInfo baseUserInfo, Boolean hasOrgApp) {
        List<TaskTypeConfigResp> taskTypeConfigRespList = getTypeTreeByTagType(tagType, appId, baseUserInfo, hasOrgApp);
        if (!TagTypeEnum.SCHEDULE.getCode().equals(tagType)) {
            return taskTypeConfigRespList;
        }

        if (CollectionUtils.isEmpty(taskTypeConfigRespList)) {
            return Collections.singletonList(personScheduleConfigResp());
        } else {
            taskTypeConfigRespList.add(personScheduleConfigResp());
            return taskTypeConfigRespList;
        }
    }

    private TaskTypeConfigResp personScheduleConfigResp() {
        TaskTypeConfig personScheduleConfig = taskTypeConfigDao.getBaseMapper().selectById(personScheduleId);
        return BeanUtil.copyProperties(personScheduleConfig, TaskTypeConfigResp.class);
    }

    public TaskTypeConfigResp getConfigTreeWithAll(Integer tagType, String appId, BaseUserInfo baseUserInfo, Boolean hasOrgApp) {
        TaskTypeConfigResp root = new TaskTypeConfigResp();
        root.setId(-1L);
        root.setName("全部日程");
        root.setTagType(TagTypeEnum.SCHEDULE.getCode());
        List<TaskTypeConfigResp> taskTypeConfigRespList = getTypeTreeByTagType(tagType, appId, baseUserInfo, hasOrgApp);

        TaskTypeConfigResp personScheduleConfigResp = personScheduleConfigResp();
        if (Objects.nonNull(personScheduleConfigResp)) {
            List<PersonScheduleGroupResponse> groupList = personScheduleGroupFacade.getGroupList(baseUserInfo.getUserId());
            List<TaskTypeConfigResp> subPersonScheduleConfigList = CollectionUtils.convertToList(groupList, this::toTaskTypeConfigResp);
            personScheduleConfigResp.setSubTaskTypeList(subPersonScheduleConfigList);

            taskTypeConfigRespList.add(personScheduleConfigResp);
        }

        root.setSubTaskTypeList(taskTypeConfigRespList);
        return root;
    }

    private TaskTypeConfigResp toTaskTypeConfigResp(PersonScheduleGroupResponse personScheduleGroupResponse) {
        TaskTypeConfigResp taskTypeConfigResp = new TaskTypeConfigResp();
        taskTypeConfigResp.setId(personScheduleGroupResponse.getId());
        taskTypeConfigResp.setName(personScheduleGroupResponse.getGroupName());
        taskTypeConfigResp.setTagType(TagTypeEnum.SCHEDULE.getCode());
        taskTypeConfigResp.setOrgRootId(-1L);
        taskTypeConfigResp.setBusinessCode(TaskConstants.PERSON_SCHEDULE_GROUP);
        return taskTypeConfigResp;
    }

    private Set<String> getOrgAppIds(Long userCurrentOrgRootId, Integer tagType) {
        // 获取该机构下开通的应用列表
        List<AppOrgResponse> appOrgResponseList = appRefRemoteApi.listByOrgId(userCurrentOrgRootId).getData();
        if (Objects.isNull(appOrgResponseList)) {
            appOrgResponseList = Lists.newArrayList();
        }
        Set<String> orgAppIds = CollectionUtils.convertToSet(appOrgResponseList, AppOrgResponse::getAppId);
        if (CollectionUtils.isEmpty(taskTypeConfigProperties.getTagTypeAppIdsMap())) {
            return orgAppIds;
        }

        List<String> globalAppIds = taskTypeConfigProperties.getTagTypeAppIdsMap().get(tagType);
        if (CollectionUtils.isNotEmpty(globalAppIds)) {
            orgAppIds.addAll(globalAppIds);
        }

        return orgAppIds;
    }

    public TaskTypeConfig getTaskExtraInfo(Long taskTypeId) {
        if(Objects.isNull(taskTypeId)){
            return null;
        }
        return taskTypeConfigDao.getById(taskTypeId);
    }

    public String getTaskExtraInfo(TaskInfo taskInfo, TaskEditEventReq req) {
        Long taskTypeId = req.getTaskTypeId();
        List<UrlContentDTO> urlParams = req.getUrlParams();

        //根据ID 获取对应的 配置信息
        TaskTypeConfig taskTypeConfig = Asserts.notNullAndReturn(taskTypeConfigDao.getById(taskTypeId), "任务类型不存在");
        if (taskTypeConfig.getOrgRootId() > 0L) {
            Asserts.isTrue(taskTypeConfig.getOrgRootId().equals(taskInfo.getTenantId()), "类型机构与任务机构不一致");
        }

        TaskExtraInfoDTO taskExtraInfoDTO = new TaskExtraInfoDTO();
        if (StringUtils.isNotBlank(req.getTargetUrl())) {
            taskExtraInfoDTO.setTargetUrl(req.getTargetUrl());
        }
        if (CollectionUtils.isNotEmpty(req.getTargetUrls())) {
            taskExtraInfoDTO.setTargetUrls(req.getTargetUrls());
        }
        if (StringUtils.isNotBlank(req.getMsgText())) {
            taskExtraInfoDTO.setMsgText(req.getMsgText());
        }
        if (StringUtils.isNotBlank(req.getMsgTitle())) {
            taskExtraInfoDTO.setMsgTitle(req.getMsgTitle());
        }
        if (StringUtils.isNotBlank(req.getFinishCallbackUrl())) {
            taskExtraInfoDTO.setFinishCallbackUrl(req.getFinishCallbackUrl());
        }
        if (StringUtils.isNotBlank(req.getStateChangeCallbackUrl())) {
            taskExtraInfoDTO.setStateChangeCallbackUrl(req.getStateChangeCallbackUrl());
        }
        String strUrl = taskTypeConfig.getUrl();
        String urls = taskTypeConfig.getUrls();
        if (StringUtils.isAllBlank(strUrl, urls)) {
            return JSON.toJSONString(taskExtraInfoDTO);
        }

        urlParams = getUrlParamsWithDuteWeek(taskInfo, urlParams, req.getNeedTaskIdToUrl());

        taskExtraInfoDTO.setUrlContentDTOList(urlParams);
        return JSON.toJSONString(taskExtraInfoDTO);
    }

    private static List<UrlContentDTO> getUrlParamsWithDuteWeek(TaskInfo taskInfo, List<UrlContentDTO> urlParams, Boolean needTaskIdToUrl) {
        if (BooleanUtil.isTrue(needTaskIdToUrl) || SystemIdEnum.LETAO_DUTE_WEEK.getCode().equals(taskInfo.getSystemId())) {
            if (Objects.isNull(urlParams)) {
                urlParams = new ArrayList<>();
            }

            List<String> urlKeys = CollectionUtils.convertList(urlParams, UrlContentDTO::getKey);
            if (!urlKeys.contains(TASK_ID)) {
                UrlContentDTO urlContentDTO = new UrlContentDTO();
                urlContentDTO.setKey(TASK_ID);
                urlContentDTO.setValue(taskInfo.getId() + "");
                urlParams.add(urlContentDTO);
            }
        }
        return urlParams;
    }

    public Map<Long, TaskTypeConfig> getTaskTypeConfigMapByIds(Set<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        TaskTypeQueryRequest queryRequest = new TaskTypeQueryRequest();
        queryRequest.setIds(ids);
        List<TaskTypeConfig> taskTypeConfigList = taskTypeConfigDao.getTypeList(queryRequest);
        if (CollectionUtils.isEmpty(taskTypeConfigList)) {
            return Collections.emptyMap();
        }

        return CollectionUtils.toMap(taskTypeConfigList, TaskTypeConfig::getId);
    }
}
