package com.naiterui.ehp.bs.patient.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.remote.api.fullcourseservices.FullCourseServicesRemoteApi;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.fullcourseservices.DiseaseCourseCycleResponse;
import com.drstrong.health.finance.model.enums.DoctorSunshineScanConditionEnum;
import com.drstrong.health.finance.model.request.SunshineScanEffectiveRequest;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.patient.entity.FullCourseRecord;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.mapper.FullCourseRecordMapper;
import com.naiterui.ehp.bs.patient.plus.FinanceFeignPlus;
import com.naiterui.ehp.bs.patient.properties.FullCourseServicesMsgProperties;
import com.naiterui.ehp.bs.patient.service.IFullCourseServicesService;
import com.naiterui.ehp.bs.patient.vo.fullcourseservices.JoinCourseServicesRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/6 15:24
 */
@Service
@Slf4j
public class FullCourseServicesService extends ServiceImpl<FullCourseRecordMapper, FullCourseRecord> implements IFullCourseServicesService {

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private FullCourseServicesMsgProperties fullCourseServicesMsgProperties;

    @Resource
    private FullCourseServicesRemoteApi fullCourseServicesRemoteApi;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Override
    @Transactional
    public void initCourseServices(JoinCourseServicesRequest joinCourseServicesRequest) {
        if (null == joinCourseServicesRequest.getUcPatientId()) {
            joinCourseServicesRequest.setUcPatientId(UserUtil.getUserId());
        }

        FullCourseRecord fullCourseRecord = queryByUcDoctorIdAndUcPatientId(joinCourseServicesRequest);
        if (null != fullCourseRecord) {
            return;
        }

        FullCourseRecord defaultEntity = FullCourseRecord.buildByJoinCourseServicesRequest(joinCourseServicesRequest);
        defaultEntity.setCourseServicesFlag(YesNoEnum.NO.getValue());
        save(defaultEntity);
    }

    @Override
    @Transactional
    public void joinCourseServices(JoinCourseServicesRequest joinCourseServicesRequest) {
        if (null == joinCourseServicesRequest.getUcPatientId()) {
            joinCourseServicesRequest.setUcPatientId(UserUtil.getUserId());
        }
        FullCourseRecord one = queryByUcDoctorIdAndUcPatientId(joinCourseServicesRequest);
        if (null != one && YesNoEnum.isYes(one.getCourseServicesFlag())) {
            throw new BusinessException(ExceptionCodes.FAILED, "已加入");
        }


        UpdateWrapper<FullCourseRecord> updateWrapper = new UpdateWrapper<FullCourseRecord>()
                .eq("uc_doctor_id", joinCourseServicesRequest.getUcDoctorId())
                .eq("uc_patient_id", joinCourseServicesRequest.getUcPatientId())
                .eq("del_flag", YesNoEnum.NO.getValue());
        FullCourseRecord fullCourseRecord = FullCourseRecord.buildByJoinCourseServicesRequest(joinCourseServicesRequest);
        saveOrUpdate(fullCourseRecord, updateWrapper);

        if (YesNoEnum.isYes(joinCourseServicesRequest.getCourseServicesFlag())) {
            sendCustomMessageToGroupByAdmin(joinCourseServicesRequest);

            // effective
            scanEffective(joinCourseServicesRequest.getUcDoctorId(), joinCourseServicesRequest.getUcPatientId());

            // 失效工单
            fullCourseServicesRemoteApi.wholePatientServiceInvalidEvent(joinCourseServicesRequest.getUcDoctorId(), joinCourseServicesRequest.getUcPatientId());
        }
    }

    private FullCourseRecord queryByUcDoctorIdAndUcPatientId(JoinCourseServicesRequest joinCourseServicesRequest) {
        QueryWrapper<FullCourseRecord> queryWrapper = new QueryWrapper<FullCourseRecord>()
                .eq("uc_doctor_id", joinCourseServicesRequest.getUcDoctorId())
                .eq("uc_patient_id", joinCourseServicesRequest.getUcPatientId())
                .eq("del_flag", YesNoEnum.NO.getValue()).last("limit 1");
        return getOne(queryWrapper);
    }


    public void scanEffective(Long ucDoctorId, Long ucPatientId) {
        SunshineScanEffectiveRequest sunshineScanEffectiveRequest = new SunshineScanEffectiveRequest();
        sunshineScanEffectiveRequest.setUcDoctorId(ucDoctorId);
        sunshineScanEffectiveRequest.setUcPatientId(ucPatientId);
        sunshineScanEffectiveRequest.setDoctorSunshineScanCondition(DoctorSunshineScanConditionEnum.FULL_COURSE_SERVICES.getValue());
        financeFeignPlus.scanEffective(sunshineScanEffectiveRequest);
    }



    @Override
    public List<FullCourseRecord> getAllList() {
        QueryWrapper<FullCourseRecord> queryWrapper = new QueryWrapper<FullCourseRecord>()
                .eq("del_flag", YesNoEnum.NO.getValue());

        return this.list(queryWrapper);
    }

    @Override
    public FullCourseRecord selectByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId) {
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        QueryWrapper<FullCourseRecord> queryWrapper = new QueryWrapper<FullCourseRecord>()
                .eq("uc_doctor_id", ucDoctorId)
                .eq("uc_patient_id", ucPatientId)
                .eq("del_flag", YesNoEnum.NO.getValue()).last("limit 1");
        return getOne(queryWrapper);
    }

    @Override
    public List<FullCourseRecord> getByUcPatientIdList(List<Long> ucPatientIdList) {
        if (CollUtil.isEmpty(ucPatientIdList)) {
            return Lists.newArrayList();
        }

        QueryWrapper<FullCourseRecord> queryWrapper = new QueryWrapper<FullCourseRecord>()
                .in("uc_patient_id", ucPatientIdList)
                .eq("del_flag", YesNoEnum.NO.getValue());
        return list(queryWrapper);
    }

    @Override
    public List<FullCourseRecord> getFullCourseServicesByFlag(Integer courseServicesFlag) {
        QueryWrapper<FullCourseRecord> queryWrapper = new QueryWrapper<FullCourseRecord>()
                .eq("course_services_flag", courseServicesFlag)
                .eq("del_flag", YesNoEnum.NO.getValue());

        return this.list(queryWrapper);
    }

    private void sendCustomMessageToGroupByAdmin(JoinCourseServicesRequest joinCourseServicesRequest) {
        try {
            String groupId;
            CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(joinCourseServicesRequest.getUcPatientId(), joinCourseServicesRequest.getUcDoctorId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            if (response.isSuccess() && response.getData() != null) {
                groupId = response.getData().getGroupId();
            } else {
                log.info("未查询到私聊群信息：{}", joinCourseServicesRequest);
                return;
            }
            // 发送系统消息
            Map<String, Object> map = new HashMap<>();
            map.put("toPatient", fullCourseServicesMsgProperties.getJoinToPatient());
            map.put("toDoctor", fullCourseServicesMsgProperties.getJoinToDoctor());
            map.put("toBd", fullCourseServicesMsgProperties.getJoinToBd());
            map.put("toDa", fullCourseServicesMsgProperties.getJoinToDa());
            log.info("患者同意加入全病程服务，发送系统消息，消息内容={}", map);
            CommonResponse<MsgVO> systemMsgResponse = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.JOIN_FULL_COURSE_SERVICES.getBusinessType()), map);
            log.info("患者同意加入全病程服务，发送系统消息，结果={}", systemMsgResponse);
        } catch (Exception e) {
            log.error("发送系统消息异常", e);
        }
    }

    /**
     * 查询医患的全病程周期列表
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @author liuqiuyi
     * @date 2025/7/9 20:17
     */
    @Override
    public List<DiseaseCourseCycleResponse> queryDiseaseCourseCycleListById(Long ucDoctorId, Long ucPatientId) {
        Assert.notNull(ucDoctorId, "ucDoctorId不能为空");
        Assert.notNull(ucPatientId, "ucPatientId不能为空");
        Result<List<DiseaseCourseCycleResponse>> listResult = fullCourseServicesRemoteApi.queryDiseaseCourseCycleListById(ucDoctorId, ucPatientId);
        if (Objects.isNull(listResult) || !listResult.isSuccess()) {
            throw new com.drstrong.health.common.exception.BusinessException("获取医患全病程周期列表失败");
        }
        return listResult.getData();
    }
}
