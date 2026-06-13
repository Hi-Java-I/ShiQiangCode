package com.drstrong.health.cure.plus;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.cure.constants.ReserveCommonConstant;
import com.drstrong.health.message.model.request.TcccInspectionRequest;
import com.drstrong.health.message.remote.api.tccc.TcccCdrApi;
import com.drstrong.health.message.remote.api.tccc.TcccRecordApi;
import com.drstrong.health.message.remote.api.tccc.TcccServiceApi;
import com.drstrong.health.message.tccc.request.CdrUpdateRequest;
import com.drstrong.health.message.tccc.response.CdrVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * tccc相关feign 装饰类
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:12 2025/11/12
 * @description ：tccc相关feign 装饰类
 */
@Component
@Slf4j
public class TcccServiceFeignPlus {

    @Resource
    private TcccServiceApi tcccServiceApi;

    @Resource
    private TcccCdrApi tcccCdrApi;

    @Resource
    private TcccRecordApi tcccRecordApi;

    public CdrVO getCdrById(Long cdrId) {
        try {
            Result<CdrVO> result = tcccCdrApi.getCdrById(cdrId);
            if (!ReserveCommonConstant.ZERO_STRING.equals(result.getCode())) {
                log.error("根据cdrId查询通话记录失败，cdrId:{}, result:{}", cdrId, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("根据cdrId查询通话记录成功，cdrId:{}, result:{}", cdrId, result);
            return result.getData();
        }catch (Exception e) {
            log.error("根据cdrId查询通话记录错误，cdrId:{}, error:{}", cdrId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

    }

    public void hangUpPhone(String sessionId) {
        try {
            Result<Void> result = tcccServiceApi.hangUpCall(sessionId);
            if (!ReserveCommonConstant.ZERO_STRING.equals(result.getCode())) {
                log.error("挂断电话失败，sessionId:{}, result:{}", sessionId, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("挂断电话成功，sessionId:{}, result:{}", sessionId, result);
        }catch (Exception e) {
            log.error("挂断电话错误，sessionId:{}, error:{}", sessionId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

    }

    public Boolean updateCdr(CdrUpdateRequest cdrUpdateRequest) {
        try {
            Result<Boolean> result = tcccCdrApi.updateCdr(cdrUpdateRequest);
            if (!ReserveCommonConstant.ZERO_STRING.equals(result.getCode())) {
                log.error("更新tccc cdr失败：request:{}, result:{}", cdrUpdateRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("更新tccc cdr成功：request:{}, result:{}", cdrUpdateRequest, result);
            return result.getData();
        }catch (Exception e) {
            log.error("更新tccc cdr异常：request:{}, error:{}", cdrUpdateRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<CallDetailRecordVO> findConsultCallRecords(TcccInspectionRequest request) {
        List<CallDetailRecordVO> vo = new ArrayList<>();
        try {
            vo = tcccRecordApi.findConsultCallRecords(request);
        } catch (Exception e) {
            log.error("查询问诊通话记录异常：request:{}, error:{}", request, e);
            return Collections.emptyList();
        }
        return vo;
    }

    public List<CallDetailRecordVO> findConsultCallRecordListByBusinessIdList(TcccInspectionRequest request) {
        List<CallDetailRecordVO> vo = new ArrayList<>();
        try {
            vo = tcccRecordApi.findConsultCallRecordListByBusinessIdList(request);
        } catch (Exception e) {
            log.error("查询问诊通话记录异常：request:{}, error:{}", request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return vo;
    }

    public List<CallDetailRecordVO> findUserCallRecordList(TcccInspectionRequest request) {
        List<CallDetailRecordVO> vo = new ArrayList<>();
        try {
            vo = tcccRecordApi.findUserCallRecordList(request);
        } catch (Exception e) {
            log.error("查询问诊通话记录异常：request:{}, error:{}", request, e);
            return Collections.emptyList();
        }
        return vo;
    }

}
