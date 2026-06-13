package com.drstrong.health.user.service.activity.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.dao.ActivityProjectOrgFromDao;
import com.drstrong.health.user.dto.request.activity.ActivityFromDefinitionRequest;
import com.drstrong.health.user.dto.request.activity.ActivityFromQrCodeRequest;
import com.drstrong.health.user.dto.request.activity.ActivityFromWeChatRequest;
import com.drstrong.health.user.entity.ActivityProjectManageEntity;
import com.drstrong.health.user.entity.ActivityProjectOrgFromEntity;
import com.drstrong.health.user.remote.BdRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectManageService;
import com.drstrong.health.user.service.activity.IActivityProjectOrgFromService;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.activity.ActivityProjectFromQrCodeVO;
import com.drstrong.health.user.vo.activity.ActivityProjectFromWeChatVO;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgBannerVO;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgFromVO;
import com.drstrong.health.user.vo.activity.FormFieldDefinitionVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @ClassName ActivityProjectOrgFromServiceImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/8 10:50
 */
@Service
@Slf4j
public class ActivityProjectOrgFromServiceImpl extends ServiceImpl<ActivityProjectOrgFromDao, ActivityProjectOrgFromEntity> implements IActivityProjectOrgFromService {

    @Autowired
    private BdRemotePlus bdRemotePlus;
    @Autowired
    private IActivityProjectManageService activityProjectManageService;

    @Override
    public ActivityProjectOrgFromVO getFormDefinition(ActivityFromDefinitionRequest request) {
        if (Objects.isNull(request)) {
            return null;
        }
        LambdaQueryWrapper<ActivityProjectOrgFromEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(request.getProjectCode() != null, ActivityProjectOrgFromEntity::getProjectCode, request.getProjectCode())
                .eq(request.getOrgId() != null, ActivityProjectOrgFromEntity::getOrgId, request.getOrgId())
                .eq(ActivityProjectOrgFromEntity::getFromStatus, 1)
                .eq(ActivityProjectOrgFromEntity::getDelFlag, 0);
        ActivityProjectOrgFromEntity activityProjectOrgFromEntity = this.getOne(queryWrapper);

        log.info("查询表单数据接口获取表单：{}", activityProjectOrgFromEntity);
        if (Objects.isNull(activityProjectOrgFromEntity)) {
            return null;
        }
        ActivityProjectOrgFromVO activityProjectOrgFromVO = new ActivityProjectOrgFromVO();
        if (Objects.nonNull(activityProjectOrgFromEntity.getFromDetail())) {
            List<FormFieldDefinitionVO> formFieldList = JSON.parseArray(activityProjectOrgFromEntity.getFromDetail(), FormFieldDefinitionVO.class);
            activityProjectOrgFromVO.setFormFieldDefinitionVOS(formFieldList);
        }
        if (Objects.nonNull(activityProjectOrgFromEntity.getBannerDetail())) {
            ActivityProjectOrgBannerVO bannerVO = JSON.parseObject(activityProjectOrgFromEntity.getBannerDetail(), ActivityProjectOrgBannerVO.class);
            activityProjectOrgFromVO.setBannerVO(bannerVO);
        }
        return activityProjectOrgFromVO;
    }

    @Override
    public ActivityProjectFromWeChatVO getFormWeChatMessage(ActivityFromWeChatRequest request) {
        if (Objects.isNull(request)) {
            return null;
        }
        LambdaQueryWrapper<ActivityProjectOrgFromEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(request.getProjectCode() != null, ActivityProjectOrgFromEntity::getProjectCode, request.getProjectCode())
                .eq(request.getOrgId() != null, ActivityProjectOrgFromEntity::getOrgId, request.getOrgId())
                .eq(ActivityProjectOrgFromEntity::getFromStatus, 1)
                .eq(ActivityProjectOrgFromEntity::getDelFlag, 0);
        ActivityProjectOrgFromEntity activityProjectOrgFromEntity = this.getOne(queryWrapper);
        log.info("获取项目微信分享内容：{}", activityProjectOrgFromEntity);
        if (Objects.isNull(activityProjectOrgFromEntity) || Objects.isNull(activityProjectOrgFromEntity.getBannerDetail())) {
            return null;
        }
        ActivityProjectFromWeChatVO activityProjectFromWeChatVO = JSON.parseObject(activityProjectOrgFromEntity.getBannerDetail(), ActivityProjectFromWeChatVO.class);
        //文案构建，有些需要加入bd等信息
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        if (Objects.equals(role, AccountTypeEnum.ASSISTANT.getValue())) {
            BsUserInfoVO bsUserInfoVO = bdRemotePlus.selectByUcUserId(userId);
            if (Objects.nonNull(bsUserInfoVO)) {
                activityProjectFromWeChatVO.setWeChatMessage(replaceAssistantTag(activityProjectFromWeChatVO.getWeChatMessage(), bsUserInfoVO.getUserName()));
                activityProjectFromWeChatVO.setWeChatTitle(replaceAssistantTag(activityProjectFromWeChatVO.getWeChatTitle(), bsUserInfoVO.getUserName()));
                //分享链接构建
                String tempQrCodeUrl = String.format(activityProjectFromWeChatVO.getWeChatShareUrl(), bsUserInfoVO.getId(), request.getProjectCode());
                activityProjectFromWeChatVO.setWeChatShareUrl(tempQrCodeUrl);
            }
        }

        return activityProjectFromWeChatVO;
    }

    @Override
    public List<ActivityProjectFromQrCodeVO> getFormQrCodeMessage(List<ActivityFromQrCodeRequest> request) {
        //后续可能是先获取bd有加入哪些项目，先做成List查询
        if (Objects.isNull(request)) {
            return new ArrayList<>();
        }
        List<String> projectCodeList = request.stream()
                .map(ActivityFromQrCodeRequest::getProjectCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        List<Long> projectOrgList = request.stream()
                .map(ActivityFromQrCodeRequest::getOrgId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        LambdaQueryWrapper<ActivityProjectOrgFromEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(CollectionUtils.isNotEmpty(projectCodeList), ActivityProjectOrgFromEntity::getProjectCode, projectCodeList)
                .in(CollectionUtils.isNotEmpty(projectOrgList), ActivityProjectOrgFromEntity::getOrgId, projectOrgList)
                .eq(ActivityProjectOrgFromEntity::getFromStatus, 1)
                .eq(ActivityProjectOrgFromEntity::getDelFlag, 0);
        List<ActivityProjectOrgFromEntity> list = this.list(queryWrapper);
        List<ActivityProjectFromQrCodeVO> returnList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(list)) {
            for (ActivityProjectOrgFromEntity entity : list) {
                ActivityProjectFromQrCodeVO activityProjectFromQrCodeVO = JSON.parseObject(entity.getBannerDetail(), ActivityProjectFromQrCodeVO.class);
                activityProjectFromQrCodeVO.setProjectCode(entity.getProjectCode());
                returnList.add(activityProjectFromQrCodeVO);
            }
        }
        if (CollectionUtils.isNotEmpty(returnList)) {
            List<String> projectCodes = returnList.stream().map(ActivityProjectFromQrCodeVO::getProjectCode).distinct().collect(Collectors.toList());
            List<ActivityProjectManageEntity> byCodeList = activityProjectManageService.getByCodeList(projectCodes);
            if (CollectionUtils.isNotEmpty(byCodeList)) {
                Map<String, ActivityProjectManageEntity> activityProjectManageEntityMap = byCodeList.stream().collect(Collectors.toMap(ActivityProjectManageEntity::getProjectCode, t -> t, (v1, v2) -> v1));
                for (ActivityProjectFromQrCodeVO vo : returnList) {
                    ActivityProjectManageEntity activityProjectManageEntity = activityProjectManageEntityMap.get(vo.getProjectCode());
                    if (Objects.nonNull(activityProjectManageEntity)){
                        vo.setProjectName(activityProjectManageEntity.getProjectName());
                    }
                }
            }
        }
        return returnList;
    }

    /**
     * 替换微信标题中的 %assistant 为 “医生助手”
     *
     * @param text 原始字符串
     * @return 替换后的字符串
     */
    private String replaceAssistantTag(String text, String bdName) {
        if (text == null) {
            return null;
        }
        return text.replace("%assistant", bdName);
    }
}
