package com.drstrong.health.user.service.source.strategy.scan;

import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.imapi.domain.vo.AllGroupMemberVO;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.dto.request.source.payload.SelfLoginPayloadRequest;
import com.drstrong.health.user.remote.ImRemotePlus;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.source.IUserInformationCommonService;
import com.drstrong.health.user.service.source.strategy.SourceStrategy;
import com.drstrong.health.user.service.wexin.WxApiService;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Slf4j
@Component("PatientSelfLoginSourceStrategy")
public class PatientSelfLoginSourceStrategy implements SourceStrategy {

    @Resource
    private IPatientService patientService;

    @Resource
    private WxApiService wxApiService;

    @Resource
    private IUserInformationCommonService userInformationService;

    @Resource
    private ImRemotePlus imRemotePlus;


    @Override
    public Object execute(SourceCommonRequest sourceCommonRequest) {
        validateParams(sourceCommonRequest.getPayload());

        SelfLoginPayloadRequest selfLoginPayloadRequest = JSON.parseObject(sourceCommonRequest.getPayload(), SelfLoginPayloadRequest.class);

        WxMaJscode2SessionResult wxMaJscode2SessionResult = wxApiService.getWxUnionId(selfLoginPayloadRequest.getJsCode());

        List<PatientVO> patientVOList = patientService.selectByUnionIds(Arrays.asList(wxMaJscode2SessionResult.getUnionid())).getData();

        if (selfLoginPayloadRequest.getUcDoctorId() == null && StrUtil.isNotEmpty(selfLoginPayloadRequest.getGroupId())) {
            log.info("ucDoctorId为空, 且groupId不为空时, 通过groupId得到ucDoctorId");
            handleSetUcDoctorIdByGroupId(selfLoginPayloadRequest);
        }

        if (selfLoginPayloadRequest.getUcDoctorId() != null) {
            userInformationService.saveLastDoctor(patientVOList, selfLoginPayloadRequest.getUcDoctorId());
            return userInformationService.getDoctorInformationByDoctorId(null, selfLoginPayloadRequest.getUcDoctorId());
        }

        if (CollectionUtil.isEmpty(patientVOList)) {
            log.info("没有获取患者信息，展示默认页 sourceCommonRequest:{}", sourceCommonRequest);
            return userInformationService.defaultInfo(sourceCommonRequest);
        }

        for (PatientVO patientVO : patientVOList.stream().sorted(Comparator.comparing(PatientVO::getAgencyId).reversed()).collect(Collectors.toList())) {
            if (patientVO.getLastUseDoctor() != null && patientVO.getLastUseDoctor() != 0) {
                log.info("已获取上一次最近的医生 ucDoctorId:{}", patientVO.getLastUseDoctor());
                return userInformationService.getDoctorInformationByDoctorId(null, patientVO.getLastUseDoctor());
            }
        }

        Long ucDoctorId = userInformationService.getDoctorInformationByPatientId(patientVOList.get(0).getUcUserId());
        if (ucDoctorId != null) {
            userInformationService.saveLastDoctor(patientVOList, ucDoctorId);
            return userInformationService.getDoctorInformationByDoctorId(null, ucDoctorId);
        }

        log.info("没有获取任何医生信息，展示默认页 sourceCommonRequest:{}", sourceCommonRequest);
        return userInformationService.defaultInfo(sourceCommonRequest);
    }

    /**
     * 根据groupId获取医生信息
     * @param selfLoginPayloadRequest
     */
    private void handleSetUcDoctorIdByGroupId(SelfLoginPayloadRequest selfLoginPayloadRequest) {
        // groupId为空  或者 ucDoctorId 不为空，直接返回
        if (StrUtil.isEmpty(selfLoginPayloadRequest.getGroupId()) || selfLoginPayloadRequest.getUcDoctorId() != null) {
            return;
        }
        if (selfLoginPayloadRequest.getUcDoctorId() != null && selfLoginPayloadRequest.getUcDoctorId() == 0) {
            return;
        }
        // 根据groupId查询医生信息
        AllGroupMemberVO allGroupMemberVO = imRemotePlus.getAllGroupMembers(selfLoginPayloadRequest.getGroupId());
        if (allGroupMemberVO != null) {
            Long ucDoctorId = allGroupMemberVO.getUcDoctorId();
            log.info("根据groupId获取医生信息, ucDoctorId:{}, groupId={}", ucDoctorId, selfLoginPayloadRequest.getGroupId());
            selfLoginPayloadRequest.setUcDoctorId(ucDoctorId);
        }
    }

}