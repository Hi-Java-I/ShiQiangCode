package com.naiterui.ehp.bs.cms.modules.recommend.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctor.PartDoctorVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IDoctorFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/6/7 10:58
 */
@Component
@Slf4j
public class DoctorFacadePlus {

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    public List<Long> selectDoctorIdByDoctorName(String doctorName) {
        List<PartDoctorVO> doctorVOS = selectByDoctorName(doctorName, null);
        if (CollUtil.isNotEmpty(doctorVOS)) {
            return doctorVOS.stream().map(PartDoctorVO::getId).collect(Collectors.toList());
        } else {
            return Lists.newArrayList();
        }
    }


    public List<PartDoctorVO> selectByDoctorName(String doctorName, Long ucAssistantId) {
        if (CharSequenceUtil.isEmpty(doctorName)) {
            return Lists.newArrayList();
        }

        try {
            Result<List<PartDoctorVO>> result = doctorFacade.selectByDoctorName(doctorName, ucAssistantId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("模糊查询医生姓名失败 doctorName:{}, ucAssistantId:{} result:{}", doctorName, ucAssistantId, result);
            }
        } catch (Exception e) {
            log.error("模糊查询医生姓名失败 doctorName:{}, ucAssistantId:{}", doctorName, ucAssistantId, e);
        }

        return Lists.newArrayList();
    }

    public Long selectUcUserIdByDoctorId(Long doctorId) {
        if (ObjectUtil.isNull(doctorId)) {
            return null;
        }
        try {
            Result<Long> result = doctorFacade.selectUcUserIdByDoctorId(doctorId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("根据医生ID获取用户中心ID doctorId:{},result:{}", doctorId, result);
            }
        } catch (Exception e) {
            log.error("根据医生ID获取用户中心ID doctorId:{}", doctorId, e);
        }
        return null;
    }

    public void batchSendDoctorNotice(List<NoticePushMqRequest> noticePushMqRequest) {
        if (CollUtil.isEmpty(noticePushMqRequest)) {
            return;
        }
        try {
            log.info("开始发送医生通知，Param：{}", noticePushMqRequest);
            Result<Void> result = doctorFeignClient.batchSendDoctorNotice(noticePushMqRequest);
            if (null == result || !result.isSuccess()) {
                log.error("发送医生通知失败，Param：{}， result:{}", noticePushMqRequest, result);
            }
        } catch (Exception e) {
            log.error("发送医生通知失败，Param：{}", noticePushMqRequest, e);
        }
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

    public DoctorVO selectByDoctorId(Long doctorId) {
        if (ObjectUtil.isNull(doctorId)) {
            return null;
        }
        try {
            Result<DoctorVO> result = doctorFacade.selectById(doctorId);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:doctorFacade-selectById] doctorId :{},result:{}", doctorId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:doctorFacade-selectById]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
