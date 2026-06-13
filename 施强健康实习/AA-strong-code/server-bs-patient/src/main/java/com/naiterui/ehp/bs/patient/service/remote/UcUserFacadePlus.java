package com.naiterui.ehp.bs.patient.service.remote;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.api.UcUserSourceFacade;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.drstrong.health.user.dto.request.UcScanAccompanyRequest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/27 17:37
 */
@Component
@Slf4j
public class UcUserFacadePlus {
    @Autowired
    private UcUserFacade ucUserFacade;

    @Resource
    UcUserSourceFacade ucUserSourceFacade;


    public Long getUcUserIdByUnionId(String unionId, Integer accountType) {
        try {
            log.info("获取微信unionId：{}", unionId);
            //判断患者是否注册过
            log.info("根据unionId获取用户中心id  unionId：{}", unionId);
            Result<Long> result = ucUserFacade.getUcUserIdByUnionId(unionId, accountType);
            if (null != result && result.isSuccess()) {
                log.info("获取用户中心id resultCode:{}, msg:{}, date:{}", result.getCode(), result.getMsg(), result.getData());
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("getUcUserIdByUnionId失败", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

    }


    public String openId(Long userId, Integer accountType, Integer platformType) {
        Ensure.that(userId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(accountType).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(platformType).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<String> result = ucUserFacade.getOpenId(userId, accountType, platformType);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("查询患者OpenId失败, result:{}", result);
                return CharSequenceUtil.EMPTY;
            }
        } catch (Exception e) {
            log.error("查询患者OpenId失败", e);
            return CharSequenceUtil.EMPTY;
        }
    }

    public List<PatientPersonalDoctorDTO> selectPatientBindingByUcPatientIds(List<Long> ucPatientIds) {
        Ensure.that(ucPatientIds).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<List<PatientPersonalDoctorDTO>> result = ucUserFacade.selectPatientBindingByUcPatientIds(ucPatientIds);
            log.info("查询患者绑定医生selectPatientBindingByUcPatientIds:{}", result);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("查询患者绑定医生失败, result:{}", result);
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("查询患者绑定医生失败", e);
            return new ArrayList<>();
        }
    }

    public List<UcScanRecordResponse> queryReceiveScanRecordList(String unionid, List<Integer> sourceList) {
        log.info("查询患者接收的扫码来源的参数为unionid:{},sourceList:{}", unionid, sourceList);
        if (StrUtil.isBlank(unionid)) {
            return Lists.newArrayList();
        }
        try {
            UcScanAccompanyRequest request = UcScanAccompanyRequest.builder().sources(sourceList).unionId(unionid).build();
            Result<List<UcScanRecordResponse>> ucScanRecordResponseResult = ucUserSourceFacade.queryReceiveScanRecordList(request);
            return Optional.ofNullable(ucScanRecordResponseResult).map(Result::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("查询患者接收的扫码来源出错,异常为:", e);
        }
        return Lists.newArrayList();
    }

    public void patientCommonHandle(PatientCommonHandleReq req) {
        log.info("患者扫码公共处理参数为:{}", JSONUtil.toJsonStr(req));
        try {
            Result<Void> result = ucUserSourceFacade.patientCommonHandle(req);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("患者扫码公共处理接口调用失败,返回值为:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("患者扫码公共处理接口调用出错,异常为:", e);
        }
    }
}
