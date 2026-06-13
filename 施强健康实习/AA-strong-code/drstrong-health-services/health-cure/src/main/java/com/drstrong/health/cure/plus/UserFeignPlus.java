package com.drstrong.health.cure.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ActivityProjectManageFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.request.activity.ActivityRecordListRequest;
import com.drstrong.health.user.dto.request.activity.SendScaleResultMsgRequest;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/11 20:48
 */
@Component
@Slf4j
public class UserFeignPlus {
    @Resource
    private PatientFacade patientFacade;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private ActivityProjectManageFacade activityProjectManageFacade;

    public PatientVO selectByPatientId(Long patientId) {
        Map<Long, PatientVO> patientIdPatientVOMap = selectByPatientIds(Lists.newArrayList(patientId));
        return patientIdPatientVOMap.get(patientId);
    }

    public Map<Long, PatientVO> selectByPatientIds(List<Long> patientIds) {
        if (CollectionUtil.isEmpty(patientIds)) {
            return Maps.newHashMap();
        }
        try {
            log.info("查询患者ucID参数为：{}", patientIds);
            Result<List<PatientVO>> listResult = patientFacade.selectByPatientIds(patientIds);
            if (Objects.isNull(listResult) || !listResult.isSuccess() || CollectionUtil.isEmpty(listResult.getData())) {
                log.error("查询患者ucID失败，返回值为：{}", JSONUtil.toJsonStr(listResult));
                throw new BusinessException("查询患者ucID失败");
            }
            return listResult.getData().stream().collect(Collectors.toMap(PatientVO::getId, dto -> dto, (v1, v2) -> v1));
        } catch (Exception e) {
            log.error("调用patientFacade.selectByPatientIds失败", e);
            throw new BusinessException("查询患者ucID失败");
        }
    }

    public Map<Long, PatientVO> selectByUcUserIdsPost(List<Long> ucPatientIdList) {
        if (CollectionUtil.isEmpty(ucPatientIdList)) {
            return Maps.newHashMap();
        }
        try {
            log.info("查询患者ucID参数为：{}", ucPatientIdList);
            Result<List<PatientVO>> listResult = patientFacade.selectByUcUserIdsPost(ucPatientIdList);
            if (Objects.isNull(listResult) || !listResult.isSuccess() || CollectionUtil.isEmpty(listResult.getData())) {
                log.error("查询患者ucID失败，返回值为：{}", JSONUtil.toJsonStr(listResult));
                throw new BusinessException("查询患者ucID失败");
            }
            return listResult.getData().stream().collect(Collectors.toMap(PatientVO::getUcUserId, dto -> dto, (v1, v2) -> v1));
        } catch (Exception e) {
            log.error("调用patientFacade.selectByUcUserIdsPost", e);
            throw new BusinessException("查询患者ucID失败");
        }
    }

    public PatientVO selectByUcUserId(Long ucUserId) {
        if (null == ucUserId) {
            return null;
        }

        try {
            Result<PatientVO> result = patientFacade.selectByUcUserId(ucUserId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("调用patientFacade.selectByUcUserId失败", e);
        }
        return null;
    }

    public BsUserInfoVO selectBDByUcDoctorId(Long ucDoctorId) {
        if (null == ucDoctorId) {
            return null;
        }
        try {
            Result<BsUserInfoVO> bsUserInfoVOResult = ucUserFacade.selectBDByDoctorId(ucDoctorId);
            if (null != bsUserInfoVOResult && bsUserInfoVOResult.isSuccess()) {
                return bsUserInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("调用ucUserFacade.selectBDByDoctorId失败", e);
        }
        return null;
    }

    public Long getBdUcUserIdByDoctorId(Long ucDoctorId) {
        if (null == ucDoctorId) {
            return null;
        }
        try {
            Result<Long> result = ucUserFacade.getBdUcUserIdByDoctorId(ucDoctorId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("调用ucUserFacade.getBdUcUserIdByDoctorId失败", e);
        }
        return null;
    }


    /**
     * 根据ucDoctorIdList查询对应的bd信息
     *
     * @param ucDoctorIdList 用户中心id集合
     * @return List<BsUserInfoVO> bd信息集合
     */
    public List<BsUserInfoVO> getBdUserInfoByDoctorUcIds(List<Long> ucDoctorIdList) {
        try {
            log.info("医生ucDoctorIdList集合参数:{}", StringUtils.join(ucDoctorIdList, ","));
            Result<List<BsUserInfoVO>> result = ucUserFacade.selectBDByDoctorIds(ucDoctorIdList);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception ex) {
            log.error("调用ucUserFacade.selectBDByDoctorIds失败", ex.getMessage());
        }
        return null;
    }

    /**
     * 获取医患绑定关系
     */
    public PatientPersonalDoctorDTO selectDoctorPatientBinding(Long ucPatientId, Long ucDoctorId) {
        try {
            log.info("获取医患绑定关系入参 ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
            Result<PatientPersonalDoctorDTO> result = ucUserFacade.selectDoctorPatientBinding(ucPatientId, ucDoctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取医患绑定关系失败:", e);
        }
        return null;
    }

    public List<ActivityRecordResponse> getScaleRecordInfoList(ActivityRecordListRequest request) {
        try {
            log.info("查询患者填写量表记录 request:{}", JSONObject.toJSONString(request));
            Result<List<ActivityRecordResponse>> result = activityProjectManageFacade.getScaleRecordInfoList(request);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询患者填写量表记录失败:", e);
        }
        return null;
    }

    public Boolean checkPatientHealthByScale(Long scaleResultId) {
        try {
            log.info("根据量表校验患者是否健康 request:{}", scaleResultId);
            Result<Boolean> result = activityProjectManageFacade.checkPatientHealthByScale(scaleResultId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("根据量表校验患者是否健康失败:", e);
        }
        return Boolean.FALSE;
    }

    public void sendScaleResultMsgToGroup(String groupId, Long ucDoctorId, Long ucPatientId, Long bdUcUserId, ActivityRecordResponse userScaleRecordInfo) {
        try {
            log.info("发送量表结果卡片 groupId:{}, ucDoctorId:{}, ucPatientId:{}, bdUcUserId:{}, userScaleRecordInfo:{}", groupId, ucDoctorId, ucPatientId, bdUcUserId, userScaleRecordInfo);
            activityProjectManageFacade.sendScaleResultMsgToGroup(SendScaleResultMsgRequest.builder()
                    .groupId(groupId)
                    .ucDoctorId(ucDoctorId)
                    .ucPatientId(ucPatientId)
                    .bdUcUserId(bdUcUserId)
                    .userScaleRecordInfo(userScaleRecordInfo)
                    .build());
        } catch (Exception e) {
            log.error("发送量表结果卡片:", e);
        }
    }
}
