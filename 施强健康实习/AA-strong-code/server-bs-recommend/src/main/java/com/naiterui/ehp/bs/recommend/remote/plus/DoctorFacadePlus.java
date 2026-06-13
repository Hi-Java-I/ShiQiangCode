package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.DoctorCooperationStatusDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientCaseInfoRequest;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.order.model.request.DoctorQueryRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author zhangzhenwu
 */
@Component
@Slf4j
public class DoctorFacadePlus {

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private IDoctorFeignClient doctorFeignClient;


    public String updateByDoctorCooperationStatusDTO(DoctorCooperationStatusDTO dto) {
        try {
            log.info("updateByDoctorCooperationStatusDTO dto:{}", JSONObject.toJSONString(dto));
            return doctorFeignClient.updateByDoctorCooperationStatusDTO(dto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[doctor服务调用异常:updateByDoctorCooperationStatusDTO]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public DoctorVO selectByUcDoctorId(Long ucDoctorId) {
        DoctorVO doctorVO = new DoctorVO();
        try {
            log.info("selectByUcDoctorId param:{}", ucDoctorId);
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
            log.info("selectByUcDoctorId result:{}", result);
            doctorVO = result.getData();
        } catch (Exception e) {
            log.error("获取医生信息失败 e:{}", e.toString());
        }
        return doctorVO;
    }

    public Map<Long, DoctorVO> selectMapByUcDoctorIds(List<Long> ucDoctorIds) {
        try {
            log.info("selectMapByUcDoctorIds param:{}", ucDoctorIds);
            Result<Map<Long, DoctorVO>> result = doctorFacade.selectMapByUcUserIds(ucDoctorIds);
            if (result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取医生信息失败 e:{}", e.toString());
        }
        return Collections.emptyMap();
    }

    public DoctorVO selectByDoctorId(Long doctorId) {
        DoctorVO doctorVO = new DoctorVO();
        try {
            log.info("selectByDoctorId param:{}", doctorId);
            Result<DoctorVO> result = doctorFacade.selectById(doctorId);
            log.info("selectByDoctorId result:{}", result);
            doctorVO = result.getData();
        } catch (Exception e) {
            log.error("获取医生信息失败 e:{}", e);
        }
        return doctorVO;
    }

    public DoctorVO selectSingleByUcUserId(Long ucDoctorId) {
        DoctorVO doctorVO = new DoctorVO();
        try {
            log.info("selectSingleByUcUserId param:{}", ucDoctorId);
            Result<List<DoctorVO>> listResult = doctorFacade.selectByUcUserIds(Collections.singletonList(ucDoctorId));
            log.info("selectSingleByUcUserId result:{}", listResult);
            List<DoctorVO> data = listResult.getData();
            if (CollectionUtil.isEmpty(data)) {
                return doctorVO;
            }
            doctorVO = data.get(0);
        } catch (Exception e) {
            log.error("获取医生信息失败 e:{}", e);
        }
        return doctorVO;
    }

    public Long getTeamIdByDoctorId(Long doctorId) {
        Long teamId = 0L;
        try {
            log.info("getTeamIdByDoctorId param:{}", doctorId);
            teamId = doctorFeignClient.getTeamIdByDoctorId(doctorId);
            log.info("getTeamIdByDoctorId result:{}", teamId);
        } catch (Exception e) {
            log.error("获取医生团队id失败 e:{}", e);
        }
        return teamId;
    }

    public List<DoctorVO> selectByDoctorIdList(List<Long> doctorIds) {
        if (CollectionUtil.isEmpty(doctorIds)) {
            return Collections.emptyList();
        }
        try {
            Result<List<DoctorVO>> result = doctorFacade.selectByDoctorIdList(doctorIds);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:doctorFacade-selectByDoctorIdList] doctorIds :{},result:{}", doctorIds, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:doctorFacade-selectByDoctorIdList]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<DoctorVO> selectDoctorByIds(List<Long> doctorIds) {
        if (CollectionUtil.isEmpty(doctorIds)) {
            return Collections.emptyList();
        }
        try {
            Result<List<DoctorVO>> result = doctorFacade.selectByDoctorIdList(doctorIds);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:doctorFacade-selectDoctorByIds] doctorIds :{},result:{}", doctorIds, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:doctorFacade-selectDoctorByIds]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<DoctorVO> selectByDoctorUcIdList(List<Long> ucdoctorIds) {
        if (CollectionUtil.isEmpty(ucdoctorIds)) {
            return Collections.emptyList();
        }
        try {
            Result<List<DoctorVO>> result = doctorFacade.selectByUcUserIdsPost(ucdoctorIds);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:doctorFacade-selectByUcUserIdsPost] ucdoctorIds :{},result:{}", ucdoctorIds, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:doctorFacade-selectByUcUserIdsPost]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void batchSendDoctorNotice(List<NoticePushMqRequest> noticePushMqRequest) {
        if (CollUtil.isEmpty(noticePushMqRequest)) {
            return;
        }
        try {
            log.info("批量开始发送医生通知，Param：{}", JSONUtil.toJsonStr(noticePushMqRequest));
            Result<Void> result = doctorFeignClient.batchSendDoctorNotice(noticePushMqRequest);
            log.error("批量发送医生通知完成, result:{}", result);
        } catch (Exception e) {
            log.error("批量发送医生通知失败，Param：{}", noticePushMqRequest, e);
        }
    }

    /**
     * 根据医生IDs获取医生信息列表
     *
     * @param doctorIds
     * @return
     */
    public List<DoctorInfoVO> getDoctorInfoByIds(Set<Long> doctorIds) {
        if (CollectionUtils.isEmpty(doctorIds)) {
            return Lists.newArrayList();
        }
        try {
            log.info("invoke iDoctorFeignClient.getDoctorInfoByIds param:{}", doctorIds);
            DoctorQueryRequest doctorQueryRequest = new DoctorQueryRequest();
            doctorQueryRequest.setDoctorIds(doctorIds);
            ResponseVO<DoctorInfoVO> result = doctorFeignClient.getDoctorInfoByIds(doctorQueryRequest);
            if (Objects.nonNull(result) && result.getCode() == 0 && CollectionUtil.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                log.error("invoke iDoctorFeignClient.getDoctorInfoByIds error");
            }
        } catch (Exception e) {
            log.error("invoke iDoctorFeignClient.getDoctorInfoByIds error，Exception:{}", e);
        }
        return Lists.newArrayList();
    }

    public Map<String, Boolean> getMedicationAddedBoolNewByDoctor(Long doctorId) {
        try {
            log.info("getMedicationAddedBoolNew param:{}", doctorId);
            ResponseVO<Map<String, Boolean>> result = doctorFeignClient.getMedicationAddedBoolNewByDoctor(doctorId);
            return Optional.ofNullable(result)
                    .map(ResponseVO::getData)
                    .filter(CollectionUtil::isNotEmpty)
                    .map(data -> data.get(0))
                    .orElse(Collections.emptyMap());
        } catch (Exception e) {
            log.error("[Doctor服务调用异常:doctorFacade-getMedicationAddedBoolNew]", e);
            throw new BusinessException(e);
        }
    }

    public void whetherShareCase(PatientCaseInfoRequest request) {
        try {
            log.info("判断是否分享过病例并且插入数据，远程调用传参 param:{}", request);
            Result<Void> result = doctorFeignClient.whetherShareCase(request);
            log.info("判断是否分享过病例并且插入数据完成, result:{}", result);
        } catch (Exception e) {
            log.error("判断是否分享过病例并且插入数据失败，Param：{}", request, e);
        }
    }

    public Boolean isAutoXufang(Long ucDoctorId){
        log.info("isAutoXufang ucDoctorId:{}", ucDoctorId);
        try {
            ResponseVO<Boolean> result = doctorFeignClient.queryAuthXufang(ucDoctorId);
            log.info("isAutoXufang, result:{}", result);
            return Optional.ofNullable(result).map(ResponseVO::getData).filter(CollUtil::isNotEmpty).map(data -> data.get(0)).orElse(false);
        } catch (Exception e) {
            log.error("查询自动续方异常", e);
            throw new BusinessException("查询自动续方异常");
        }
    }
}