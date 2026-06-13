package com.naiterui.ehp.bs.patient.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.common.utils.ListUtils;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.patient.feign.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/29 16:33
 */
@Component
@Slf4j
public class CureFeignClientPlus {

    @Resource
    private CureFeignClient cureFeignClient;

    public Long getUnFinishIdByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId) {
        try {
            log.info("调用待就诊预约单接口 ucPatientId：{}， ucDoctorId：{}， startTime：{}， endTime：{}", ucPatientId, ucDoctorId);
            Result<Long> result = cureFeignClient.getUnFinishIdByUcPatientIdAndUcDoctorId(ucPatientId, ucDoctorId);
            log.info("调用待就诊预约单接口结果 result:{}", JSON.toJSONString(result));
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("调用existByUcPatientIdAndUcDoctorIdAndDate查询复诊预约单失败 ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId, e);
        }
        return null;
    }

    public void setScanCache(Long reserveId) {
        try {
            Result<Void> result = cureFeignClient.setScanCache(reserveId);
            if (null == result || !result.isSuccess()) {
                log.error("设置患者扫码标记失败 reserveId:{} result:{}", reserveId, result);
            }
        } catch (Exception e) {
            log.error("设置患者扫码标记失败 reserveId:{}", reserveId, e);
        }
    }

    public Long getCureReserveId(Long ucPatientId, Long ucDoctorId) {
        try {
            CommonResponse<Long> result = cureFeignClient.getCureReserveId(ucPatientId, ucDoctorId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("查询复诊预约单失败 ucPatientId:{},ucDoctorId:{} result:{}", ucPatientId, ucDoctorId, result);
                return null;
            }
        } catch (Exception e) {
            log.error("查询复诊预约单失败 ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId, e);
            return null;
        }
    }

    public List<CureReserveWorkOrderDTO> queryList(CureReserveOrderNewRequest request) {
        try {
            Result<List<CureReserveWorkOrderDTO>> result = cureFeignClient.queryList(request);
            log.info("queryList result：{}", result);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recom服务调用异常:queryList]", e);
            return new ArrayList<>();
        }
    }

    public Map<Long, CureReserveInfoResponse> baseDetailToMap(List<Long> reserveIds) {
        if (CollectionUtil.isEmpty(reserveIds)) {
            return Maps.newHashMap();
        }
        try {
            Result<Map<Long, CureReserveInfoResponse>> result = cureFeignClient.baseDetailToMap(reserveIds);
            log.info("baseDetailToMap reserveIds:{},result:{}", reserveIds, result);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                return Maps.newHashMap();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:baseDetailToMap]", e);
            return Maps.newHashMap();
        }
    }

    public List<DoctorConsultationFeeConfigVo> getDoctorPhoneConfiguration(Set<Long> ucDoctorIds, Long ucPatientId , Integer configStatus) {
        if (CollectionUtil.isEmpty(ucDoctorIds)) {
            return ListUtils.newArrayList();
        }
        try {
            Result<List<DoctorConsultationFeeConfigVo>> result = cureFeignClient.getDoctorPhoneConfiguration(ucPatientId, ucDoctorIds, configStatus);
            log.info("cure服务调用:getDoctorPhoneConfiguration ucDoctorIds:{},ucPatientId:{},configStatus:{},result:{}", ucDoctorIds, ucPatientId, configStatus, result);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                return ListUtils.newArrayList();
            }
        }catch (Exception e) {
            log.error("[cure服务调用异常:getDoctorPhoneConfiguration]", e);
            return ListUtils.newArrayList();
        }
    }

    public List<DoctorConsultationFeeConfigVo> getDoctorVideoConfiguration(Set<Long> ucDoctorIds, Long ucPatientId , Integer configStatus) {
        if (CollectionUtil.isEmpty(ucDoctorIds)) {
            return ListUtils.newArrayList();
        }
        try {
            Result<List<DoctorConsultationFeeConfigVo>> result = cureFeignClient.getDoctorVideoConfiguration(ucPatientId, ucDoctorIds, configStatus);
            log.info("cure服务调用:getDoctorPhoneConfiguration ucDoctorIds:{},ucPatientId:{},configStatus:{},result:{}", ucDoctorIds, ucPatientId, configStatus, result);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                return ListUtils.newArrayList();
            }
        }catch (Exception e) {
            log.error("[cure服务调用异常:getDoctorPhoneConfiguration]", e);
            return ListUtils.newArrayList();
        }
    }
}
