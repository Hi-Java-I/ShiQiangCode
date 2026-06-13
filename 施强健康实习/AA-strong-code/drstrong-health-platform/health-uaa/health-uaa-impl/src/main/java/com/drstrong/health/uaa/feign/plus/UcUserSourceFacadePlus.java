package com.drstrong.health.uaa.feign.plus;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.user.api.UcUserSourceFacade;
import com.drstrong.health.user.dto.request.UcScanAccompanyRequest;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author liuqiuyi
 * @date 2025/3/4 21:09
 */
@Service
@Slf4j
public class UcUserSourceFacadePlus {

    @Resource
    UcUserSourceFacade ucUserSourceFacade;

    public UcScanRecordResponse queryLastScanRecord(String unionId, Integer source) {
        log.info("查询患者最后一次扫码来源的参数为unionId:{},source:{}", unionId, source);
        if (StrUtil.isBlank(unionId)) {
            return null;
        }
        try {
            Result<UcScanRecordResponse> ucScanRecordResponseResult = ucUserSourceFacade.queryLastScanRecord(unionId, source);
            if (Objects.isNull(ucScanRecordResponseResult) || !ucScanRecordResponseResult.isSuccess()) {
                log.error("查询患者最后一次扫码来源,接口返回失败,返回值为:{}", JSONUtil.toJsonStr(ucScanRecordResponseResult));
                return null;
            }
            UcScanRecordResponse scanRecordResponseResultData = ucScanRecordResponseResult.getData();
            log.info("查询患者最后一次扫码来源的结果为:{}", JSONUtil.toJsonStr(scanRecordResponseResultData));
            return scanRecordResponseResultData;
        } catch (Exception e) {
            log.error("查询患者最后一次扫码来源出错,异常为:", e);
        }
        return null;
    }


    public UcScanRecordResponse queryLastScanListRecord(String unionId, List<Integer> sources) {
        log.info("批量查询患者最后一次扫码来源的参数为unionId:{},sources:{}", unionId, sources);
        if (StrUtil.isBlank(unionId)) {
            return null;
        }
        try {
            Result<UcScanRecordResponse> ucScanRecordResponseResult = ucUserSourceFacade.queryLastScanListRecord(unionId, sources);
            if (Objects.isNull(ucScanRecordResponseResult) || !ucScanRecordResponseResult.isSuccess()) {
                log.error("批量查询患者最后一次扫码来源,接口返回失败,返回值为:{}", JSONUtil.toJsonStr(ucScanRecordResponseResult));
                return null;
            }
            UcScanRecordResponse scanRecordResponseResultData = ucScanRecordResponseResult.getData();
            log.info("批量查询患者最后一次扫码来源的结果为:{}", JSONUtil.toJsonStr(scanRecordResponseResultData));
            return scanRecordResponseResultData;
        } catch (Exception e) {
            log.error("批量查询患者最后一次扫码来源出错,异常为:", e);
        }
        return null;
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

    public List<UcScanRecordResponse> queryTodayScanRecord(String unionId) {
        log.info("查询患者今日扫码来源的参数为unionId:{}", unionId);
        if (StrUtil.isBlank(unionId)) {
            return Lists.newArrayList();
        }
        try {
            Result<List<UcScanRecordResponse>> ucScanRecordResponseResult = ucUserSourceFacade.queryTodayScanRecord(unionId);
            if (Objects.isNull(ucScanRecordResponseResult) || !ucScanRecordResponseResult.isSuccess()) {
                log.error("查询患者今日扫码来源,接口返回失败,返回值为:{}", JSONUtil.toJsonStr(ucScanRecordResponseResult));
                return Lists.newArrayList();
            }
            log.info("查询患者今日扫码来源的结果为:{}", JSONUtil.toJsonStr(ucScanRecordResponseResult));
            return Optional.ofNullable(ucScanRecordResponseResult).map(Result::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("查询患者今日扫码来源出错,异常为:", e);
        }
        return Lists.newArrayList();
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
}
