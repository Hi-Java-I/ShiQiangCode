package com.drstrong.health.user.service.source.strategy.scan;

import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.user.dto.request.patient.LastUseDoctorRequest;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.dto.request.source.payload.ScanQrPayloadRequest;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.source.IUserInformationCommonService;
import com.drstrong.health.user.service.source.strategy.SourceStrategy;
import com.drstrong.health.user.service.wexin.WxApiService;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Slf4j
@Component("PatientScanQrSourceStrategy")
public class PatientScanQrSourceStrategy implements SourceStrategy {

    @Resource
    private IUserInformationCommonService userInformationService;

    @Resource
    private IPatientService patientService;

    @Resource
    private WxApiService wxApiService;

    @Override
    public Object execute(SourceCommonRequest sourceCommonRequest) {
        validateParams(sourceCommonRequest.getPayload());

        ScanQrPayloadRequest scanQrPayloadRequest = JSON.parseObject(sourceCommonRequest.getPayload(), ScanQrPayloadRequest.class);

        WxMaJscode2SessionResult wxMaJscode2SessionResult = wxApiService.getWxUnionId(scanQrPayloadRequest.getJsCode());

        List<PatientVO> patientVOList = patientService.selectByUnionIds(Arrays.asList(wxMaJscode2SessionResult.getUnionid())).getData();

        if (CollectionUtil.isNotEmpty(patientVOList)) {
            userInformationService.saveLastDoctor(patientVOList, scanQrPayloadRequest.getUcDoctorId());
        }

        return userInformationService.getDoctorInformationByDoctorId(null, scanQrPayloadRequest.getUcDoctorId());

    }
}