package com.drstrong.health.assistant.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.cure.CureReserveDoctorNumDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ConsultFeeConfigServiceTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderCommonRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.request.cure.ReservedConfirmV2Request;
import com.drstrong.health.common.response.cure.*;
import com.drstrong.health.common.response.doctorassistant.CallInfoVO;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.common.vo.cure.ConsultReservationInfoVO;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.*;

/**
 * @ClassName: CureFeignPlus
 * @Author:fant
 * @Description: crue服务远程调用包装增强
 * @Date:Create in 14:33 2023/8/26
 */
@Component
@Slf4j
public class CureFeignPlus {


    @Resource
    private ICureFeignClient cureFeignClient;

    public List<CureConsultPatientDateVO> getYesterdayCureConsults(Set<Long> patientIdSet) {
        try {
            Result<List<CureConsultPatientDateVO>> cureResult = cureFeignClient.getYesterdayCureConsults(patientIdSet);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && CollectionUtils.isNotEmpty(cureResult.getData())) {
                return cureResult.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[cure服务调用异常:getYesterdayCureConsults]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<CureReserveWorkOrderDTO> getYesterdayCureReserves(Set<Long> patientIdSet) {
        try {
            log.info("cure服务调用getYesterdayCureReserves入参：{}", patientIdSet);
            Result<List<CureReserveWorkOrderDTO>> cureResult = cureFeignClient.getYesterdayCureReserves(patientIdSet);
            log.info("cure服务调用getYesterdayCureReserves返回结果：{}", cureResult);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && CollectionUtils.isNotEmpty(cureResult.getData())) {
                return cureResult.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[cure服务调用异常:getYesterdayCureReserves]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<CureReserveDoctorNumDTO> getTomorrowWaitForCureReserves(LocalDate localDate) {
        try {
            Result<List<CureReserveDoctorNumDTO>> cureResult = cureFeignClient.getTomorrowWaitForCureReserves(localDate);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && CollUtil.isNotEmpty(cureResult.getData())) {
                return cureResult.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getTomorrowWaitForCureReserves]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<CureReserveWorkOrderDTO> getYesterdayNotCompletedCureReserves(LocalDate localDate) {
        try {
            Result<List<CureReserveWorkOrderDTO>> cureResult = cureFeignClient.getYesterdayNotCompletedCureReserves(localDate);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && CollUtil.isNotEmpty(cureResult.getData())) {
                return cureResult.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getYesterdayNotCompletedCureReserves]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<CureReserveWorkOrderDTO> getUnconfirmedCureReservesByDate(LocalDate localDate) {
        try {
            Result<List<CureReserveWorkOrderDTO>> cureResult = cureFeignClient.getUnconfirmedCureReservesByDate(localDate);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && CollUtil.isNotEmpty(cureResult.getData())) {
                return cureResult.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getUnconfirmedCureReservesByDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<CureReserveWorkOrderDTO> getToConsultCureReservesByDate(LocalDate localDate) {
        try {
            Result<List<CureReserveWorkOrderDTO>> cureResult = cureFeignClient.getToConsultCureReservesByDate(localDate);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && CollUtil.isNotEmpty(cureResult.getData())) {
                return cureResult.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getToConsultCureReservesByDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<CureReserveWorkOrderDTO> getToConsultCureReservesByDoctorPatientAndDate(LocalDate localDate, Long ucDoctorId, Long ucPatientId) {
        try {
            Result<List<CureReserveWorkOrderDTO>> cureResult = cureFeignClient.getToConsultCureReservesByDoctorPatientAndDate(ucDoctorId, ucPatientId, localDate);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && CollUtil.isNotEmpty(cureResult.getData())) {
                return cureResult.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getToConsultCureReservesByDoctorPatientAndDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<CureReserveWorkOrderDTO> getContactedCureReservesByDate(LocalDate localDate) {
        try {
            Result<List<CureReserveWorkOrderDTO>> cureResult = cureFeignClient.getContactedCureReservesByDate(localDate);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && CollUtil.isNotEmpty(cureResult.getData())) {
                return cureResult.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getContactedCureReservesByDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Integer getReserveStateById(Long cureReserveId) {
        try {
            Result<Integer> cureResult = cureFeignClient.getReserveState(cureReserveId);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && cureResult.getData() != null) {
                return cureResult.getData();
            } else {
                return -1;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getReserveStateById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Boolean getSourceReserveByUcDoctorIdAndPatientId(Long ucPatientId, Long ucDoctorId) {
        try {
            Result<Boolean> result = cureFeignClient.getSourceReserveByUcDoctorIdAndPatientId(ucPatientId, ucDoctorId);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getSourceReserveByUcDoctorIdAndPatientId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureReserveInfoResponse baseDetail(Long reserveId) {
        try {
            Result<CureReserveInfoResponse> cureResult = cureFeignClient.baseDetail(reserveId);
            log.info("cureFeignClient.baseDetail(reserveId) reserveId={},result={}", reserveId, cureResult);
            if (cureResult.isSuccess()) {
                return cureResult.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:baseDetail]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PageResult<CureReserveInfoResponse> reserveList(CureReserveOrderNewRequest request) {
        try {
            Result<PageResult<CureReserveInfoResponse>> result = cureFeignClient.reserveList(request);
            log.info("cureFeignClient.reserveList(request) request={},result={}", request, result);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:reserveList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ReserveStatisticsResponse getLastDrReserveStatistics(Long ucDoctorId) {
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            CommonResponse<ReserveStatisticsResponse> response = cureFeignClient.getLastDrReserveStatistics(ucDoctorId);
            if (response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务查询最近的一条消息：明日预约复诊异常,ucDoctorId:{}, e:{}", ucDoctorId, e);
        }
        return null;
    }

    public Boolean existWriteOffRecord(Long workOrderId) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<Boolean> result = cureFeignClient.existWriteOffRecord(workOrderId);
            log.info("远程调用cure服务根据工单id查询是否存在核销记录结果：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务根据工单id查询是否存在核销记录异常,workOrderId:{}, e:{}", workOrderId, e);
        }
        return null;
    }

    public Boolean existReserveByUcUserIdAndTime(CureReserveOrderNewRequest request) {
        Ensure.that(request).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<Boolean> result = cureFeignClient.existReserveByUcUserIdAndTime(request);
            log.info("远程调用cure服务根据工单id查询是否存在新增预约单记录结果：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务根据工单id查询是否存在新增预约单记录,request:{}, e:{}", request, e);
        }
        return null;
    }

    public List<CureReserveInfoResponse> baseDetailList(CureReserveOrderNewRequest request) {
        Ensure.that(request).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<List<CureReserveInfoResponse>> result = cureFeignClient.baseDetailList(request);
            log.info("远程调用cure服务根据工单id集合查询记录结果：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务根据工单id集合查询记录结果,request:{}, e:{}", request, e);
        }
        return new ArrayList<>();
    }

    public Boolean reversedConfirmBatch(List<ReservedConfirmV2Request> cureReserveConfirmListRequest) {
        try {
            log.info("远程调用cure服务 确认复诊时间：{}", cureReserveConfirmListRequest);
            CommonResponse<Boolean> result = cureFeignClient.reversedConfirmBatch(cureReserveConfirmListRequest);
            log.info("远程调用cure服务 确认复诊时间成功：{}", cureReserveConfirmListRequest);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("远程调用cure服务 确认复诊时间失败,cureReserveConfirmListRequest:{}, e:{}", cureReserveConfirmListRequest, result.getMsg());
                throw new BusinessException(result.getMsg());
            }
        } catch (Exception e) {
            log.error("远程调用cure服务 确认复诊时间失败,cureReserveConfirmListRequest:{}, e:{}", cureReserveConfirmListRequest, e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<CureReserveWorkOrderDTO> getOfflineToConsultCureReservesByDate(LocalDate localDate) {
        Ensure.that(localDate).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<List<CureReserveWorkOrderDTO>> result = cureFeignClient.getOfflineToConsultCureReservesByDate(localDate);
            log.info("远程调用cure服务根据日期获取线下门诊待就诊的预约单：{} localDate:{}", result, localDate);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务根据日期获取线下门诊待就诊的预约单结果,localDate:{} , e:{}", localDate, e);
        }
        return new ArrayList<>();
    }

    public ConsultChargeGlobalVO selectConsultChargeGlobalVOById(Long ucDoctorId, Long doctorId) {
        try {
            Result<ConsultChargeGlobalVO> result = cureFeignClient.selectConsultChargeGlobalVOById(ucDoctorId, doctorId);
            log.info("远程调用cure服务 获取医生资费全局设置信息：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("远程调用cure服务 获取医生资费全局设置信息失败, ucDoctorId:{}, doctorId:{}, e:{}", ucDoctorId, doctorId, result.getMsg());
                throw new BusinessException(result.getMsg());
            }
        } catch (Exception e) {
            log.error("远程调用cure服务 获取医生资费全局设置信息失败, ucDoctorId:{}, doctorId:{}, e:{}", ucDoctorId, doctorId, e);
            throw new BusinessException(e.getMessage());
        }
    }

    public Integer getDoctorFeeOrDefault(Long ucDoctorId, Long ucPatientId) {
        try {
            Result<Integer> result = cureFeignClient.getDoctorFeeOrDefault(ucDoctorId, ucPatientId);
            log.info("远程调用cure服务 获取医生诊费或默认诊费：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("远程调用cure服务 获取医生诊费或默认诊费失败, ucDoctorId:{}, ucPatientId:{}, e:{}", ucDoctorId, ucPatientId, result.getMsg());
                throw new BusinessException(result.getMsg());
            }
        } catch (Exception e) {
            log.error("远程调用cure服务 获取医生诊费或默认诊费失败, ucDoctorId:{}, ucPatientId:{}, e:{}", ucDoctorId, ucPatientId, e.getMessage());
            throw new BusinessException(e.getMessage());
        }
    }

    public Map<Long, List<CureConsultFeeResponse>> getDoctorFeeListByUcIdNew(Long ucDoctorId, Long ucPatientId) {
        try {
            Result<Map<Long, List<CureConsultFeeResponse>>> result = cureFeignClient.getDoctorFeeListByUcIdNew(new CureChargeFeeRequest()
                    .setUcDoctorId(ucDoctorId).setUcPatientId(ucPatientId).setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue()));
            log.info("远程调用cure服务 获取医生诊费或默认诊费：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("远程调用cure服务 获取医生诊费或默认诊费失败, ucDoctorId:{}, ucPatientId:{}, e:{}", ucDoctorId, ucPatientId, result.getMsg());
                return Collections.emptyMap();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务 获取医生诊费或默认诊费失败, ucDoctorId:{}, ucPatientId:{}, e:{}", ucDoctorId, ucPatientId, e.getMessage());
            return Collections.emptyMap();
        }
    }

    public List<CureReserveDTO> listByReserveIdListOrSnList(CureReserveOrderCommonRequest cureReserveOrderCommonRequest) {
        if (Objects.isNull(cureReserveOrderCommonRequest) || CollectionUtils.isEmpty(cureReserveOrderCommonRequest.getReserveIdList()) || CollectionUtils.isEmpty(cureReserveOrderCommonRequest.getReserveSnList())) {
            return Lists.newArrayList();
        }
        try {
            Result<List<CureReserveDTO>> result = cureFeignClient.listByReserveIdListOrSnList(cureReserveOrderCommonRequest);
            log.info("远程调用cure服务 根据复诊预约单 id 批量查询:{}", result);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("远程调用cure服务 根据复诊预约单 id 批量查询失败, cureReserveOrderCommonRequest:{}, e:{}", cureReserveOrderCommonRequest, result.getMsg());
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务 根据复诊预约单 id 批量查询失败, cureReserveOrderCommonRequest:{}, e:{}", cureReserveOrderCommonRequest, e);
            return Lists.newArrayList();
        }
    }

    public Map<Long, CureReserveInfoResponse> baseDetailToMap(List<Long> reserveIds) {
        log.info("远程调用 cure 服务，查询复诊预约单Map reserveIds:{}", reserveIds);
        if (CollectionUtils.isEmpty(reserveIds)) {
            return Collections.emptyMap();
        }
        try {
            Result<Map<Long, CureReserveInfoResponse>> result = cureFeignClient.baseDetailToMap(reserveIds);
            if (result.isSuccess()) {
                log.info("远程调用cure服务 查询复诊预约单Map result:{}", result);
                return result.getData();
            } else {
                log.error("远程调用cure服务 查询复诊预约单Map reserveIds 批量查询失败, reserveIds:{}, e:{}", reserveIds, JSONUtil.toJsonStr(result));
                return Collections.emptyMap();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务 查询复诊预约单Map reserveIds 批量查询失败, reserveIds:{}, e:{}", reserveIds, e);
            return Collections.emptyMap();
        }
    }

    public List<CureReserveInfoResponse> getCureReserveListByCreateAndUcPatientId(LocalDateTime createTime, List<Long> ucPatientIds) {
        Ensure.that(createTime).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<List<CureReserveInfoResponse>> result = cureFeignClient.getCureReserveListByCreateAndUcPatientId(createTime, ucPatientIds);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务根据根据创建日期和医生列表获取预约单信息结果,createTime:{},ucPatientIds:{} e:{}", createTime, ucPatientIds, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new ArrayList<>();
    }

    public CureConsultPatientDateVO getOnlyConsultRecently(Long ucPatientId, Long ucDoctorId) {
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<CureConsultPatientDateVO> result = cureFeignClient.getOnlyConsultRecently(ucPatientId, ucDoctorId);
            log.info("远程调用cure服务查询最近一次的问诊信息结果：{}", result);
            if (result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务查询最近一次的问诊信息结果,ucPatientId:{},ucDoctorId:{} e:{}", ucPatientId, ucDoctorId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public CureReserveInfoResponse selectCureRecently(Long ucPatientId, Long ucDoctorId) {
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<CureReserveInfoResponse> result = cureFeignClient.selectCureRecently(ucPatientId, ucDoctorId);
            log.info("远程调用cure服务查询最近一次的预约单信息结果：{}", result);
            if (result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务查询最近一次的预约单信息结果,ucPatientId:{},ucDoctorId:{} e:{}", ucPatientId, ucDoctorId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public List<CureReserveWorkOrderDTO> queryList(CureReserveOrderNewRequest request) {
        Ensure.that(request).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<List<CureReserveWorkOrderDTO>> result = cureFeignClient.queryList(request);
            log.info("远程调用cure服务预约单列表通用查询接口记录结果：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务预约单列表通用查询接口记录结果,request:{}, e:{}", request, e);
        }
        return new ArrayList<>();
    }

    public void updateSendSmsStatus(Long reserveId, Integer sendSmsStatus) {
        try {
            Result<Void> result = cureFeignClient.updateSendSmsStatus(reserveId, sendSmsStatus);
            log.info("远程调用cure服务修改预约单待确认短信发送状态：{}", result);
            if (result.isSuccess()) {
                return;
            }
        } catch (Exception e) {
            log.error("远程调用cure服务修改预约单待确认短信发送状态", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return;
    }

    public Boolean checkLastConsultByGroupId(String groupId) {
        try {
            Result<Boolean> result = cureFeignClient.checkLastConsultByGroupId(groupId);
            log.info("远程调用cure服务根据群聊ID查询最近一次问诊：{}", result);
            if (!result.isSuccess()) {
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("远程调用cure服务根据群聊ID查询最近一次问诊异常", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureConsultVO doctorTeamStartConsult(Long ucDoctorId, Long ucPatientId) {
        try {
            Result<CureConsultVO> result = cureFeignClient.doctorTeamStartConsult(ucDoctorId, ucPatientId);
            log.info("医生团队接诊发起免费问诊：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("医生团队接诊发起免费问诊", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public List<GlobalConsultFeeResponse> queryGlobalConsultFee(Long ucDoctorId, Integer configStatus) {
        try {
            log.info("查询医生全局默认图文咨询费的参数为，ucDoctorId：{}，configStatus：{}", ucDoctorId, configStatus);
            Result<List<GlobalConsultFeeResponse>> result = cureFeignClient.queryGlobalConsultFee(ucDoctorId, configStatus);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("查询医生全局默认图文咨询费接口返回失败，返回值为：{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("查询医生全局默认图文咨询费接口异常", e);
        }
        return new ArrayList<>();
    }

    public List<GlobalConsultFeeResponse> queryAllGlobalConsultFee(Long ucDoctorId, Integer configStatus) {
        try {
            log.info("查询医生全局全部的咨询费的参数为，ucDoctorId：{}，configStatus：{}", ucDoctorId, configStatus);
            Result<List<GlobalConsultFeeResponse>> result = cureFeignClient.queryAllGlobalConsultFee(ucDoctorId, configStatus);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("查询医生全局全部的咨询费接口返回失败，返回值为：{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("查询医生全局全部的咨询费接口异常", e);
        }
        return new ArrayList<>();
    }

    public Integer getCureConsultStatusById(Long id) {
        try {
            Result<Integer> result = cureFeignClient.getConsultInfoByDoctorAndPatient(id);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("查询问诊状态接口返回失败，返回值为：{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("查询医生全局全部的咨询费接口异常", e);
        }
        return null;
    }

    public List<CureConsultVO> queryCureConsultInfoList(List<Long> cureConsultIdList) {
        try {
            log.info("查询问诊列表数据，cureConsultIdList：{}", cureConsultIdList);
            Result<List<CureConsultVO>> result = cureFeignClient.queryCureConsultInfoList(cureConsultIdList);
            if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
                log.info("查询问诊列表数据成功，返回值为：{}", JSONUtil.toJsonStr(result));
                return result.getData();
            } else {
                log.error("查询问诊列表数据失败，cureConsultIdList：{}", cureConsultIdList);
            }
        } catch (Exception e) {
            log.error("查询问诊列表数据异常", e);
        }
        return Lists.newArrayList();
    }

    public ConsultReservationInfoResponse getConsultReservationInfoByConsultId(Long consultId) {
        try {
            Result<ConsultReservationInfoResponse> result = cureFeignClient.getConsultReservationInfoByConsultId(consultId);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("查询电话问诊信息接口返回成功，返回值为：{}", JSONUtil.toJsonStr(result));
                return result.getData();
            } else {
                log.error("查询电话问诊信息接口返回失败，返回值为：{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("查询电话问诊信息接口异常", e);
        }
        return null;
    }

    public Map<Long, CallInfoVO> getCallInfoVOMap(List<Long> consultIdList) {
        if (CollectionUtil.isEmpty(consultIdList)) {
            return Maps.newHashMap();
        }
        try {
            log.info("查询电话咨询通话记录信息参数为：{}", consultIdList);
            Result<Map<Long, CallInfoVO>> result = cureFeignClient.getCallInfoVOMap(consultIdList);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("查询电话咨询通话记录返回成功，返回值为：{}", JSONUtil.toJsonStr(result));
                return result.getData();
            } else {
                log.error("查询电话咨询通话记录返回失败，返回值为：{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("查询电话咨询通话记录异常", e);
        }
        return Maps.newHashMap();
    }

    public List<ConsultReservationInfoVO> getByConsultIds(List<Long> consultIdList) {
        if (CollectionUtil.isEmpty(consultIdList)) {
            return Lists.newArrayList();
        }
        try {
            log.info("查询咨询记录信息参数为：{}", consultIdList);
            Result<List<ConsultReservationInfoVO>> result = cureFeignClient.getByConsultIds(consultIdList);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("查询咨询记录返回成功，返回值为：{}", JSONUtil.toJsonStr(result));
                return result.getData();
            } else {
                log.error("查询咨询记录返回失败，返回值为：{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("查询咨询记录异常", e);
        }
        return Lists.newArrayList();
    }
}
