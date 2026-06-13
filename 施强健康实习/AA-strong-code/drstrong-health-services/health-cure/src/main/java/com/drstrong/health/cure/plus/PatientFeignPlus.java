package com.drstrong.health.cure.plus;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.cure.feign.PatientFeign;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/7 15:34
 */
@Component
@Slf4j
public class PatientFeignPlus {
    @Resource
    private PatientFeign patientFeign;

    @Resource
    private PatientFacade patientFacade;

    public Boolean sendMessageNew(TemplateMessageVO messageVo) {
        if (null == messageVo) {
            return false;
        }

        try {
            ResponseVO<Boolean> result = patientFeign.sendMessageNew(messageVo);
            return Optional.ofNullable(result).map(ResponseVO::getData).map(x -> x.get(0)).orElse(Boolean.FALSE);
        } catch (Exception e) {
            log.error("推送消息失败, param:{}", messageVo, e);
        }
        return false;
    }

    public PatientVO selectById(Long patientId) {
        try {
            Result<PatientVO> result = patientFacade.selectPatientById(patientId);
            log.info("获取患者信息入参：{}，返参：{}",patientId, JSON.toJSONString(result));
            if (result != null && result.isSuccess()) {
                return Objects.nonNull(result.getData()) ? result.getData() : null;
            }
        } catch (Exception e) {
            log.error("获取患者信息错误", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public PatientVO selectByUcUserId(Long ucPatientId) {
        try {
            Result<PatientVO> result = patientFacade.selectByUcUserId(ucPatientId);
            log.info("获取患者信息入参：{}，返参：{}", ucPatientId, JSON.toJSONString(result));
            if (result != null && result.isSuccess()) {
                return Objects.nonNull(result.getData()) ? result.getData() : null;
            }
        } catch (Exception e) {
            log.error("获取患者信息错误", e);
        }
        return null;
    }

    public void improveInformationNoBirthday(ImproveInformationRequest improveInformationRequest) {
        try {
            log.info("患者完善信息（无生日）入参：{}", JSON.toJSONString(improveInformationRequest));
            Result<Void> result = patientFacade.improveInformationNoBirthday(improveInformationRequest);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("患者完善信息（无生日）失败，{}", JSON.toJSONString(improveInformationRequest));
                throw new BusinessException("患者完善信息失败");
            }
        } catch (Exception e) {
            log.error("患者完善信息（无生日）错误", e);
        }
    }

    public List<PatientBacklogVO> queryPatientBacklogList(QueryPatientBacklogReq queryPatientBacklogReq) {
        try {
            log.info("查询患者待办列表入参：{}", JSON.toJSONString(queryPatientBacklogReq));
            Result<List<PatientBacklogVO>> result = patientFeign.queryPatientBacklogList(queryPatientBacklogReq);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("查询患者待办列表失败，{}", JSON.toJSONString(queryPatientBacklogReq));
                throw new BusinessException("查询患者待办列表失败");
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询患者待办列表错误", e);
        }
        return Lists.newArrayList();
    }

    /**
     * 获取客服电话
     *
     * @author liuqiuyi
     * @date 2025/10/24 16:49
     */
    public String getCustomerPhone() {
        try {
            Result<String> result = patientFeign.getMobile();
            if (ObjectUtil.isNull(result) || !result.isSuccess() || StrUtil.isBlank(result.getData())) {
                log.error("查询客服电话失败,接口返回值为:{},默认返回:{}", JSONUtil.toJsonStr(result), GlobalConstant.DEFAULT_CUSTOMER_PHONE);
                return GlobalConstant.DEFAULT_CUSTOMER_PHONE;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询客服电话失败", e);
            return GlobalConstant.DEFAULT_CUSTOMER_PHONE;
        }
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfo(PatientProfileBusinessDTO dto) {
        try {
            log.info("查询患者业务就诊人入参：{}", JSON.toJSONString(dto));
            Result<PatientProfileCommonVO> result = patientFeign.getBusinessPatientProfileInfo(dto);
            log.info("查询患者业务就诊人返参：{}", JSON.toJSONString(result));
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("查询患者业务就诊人失败，{}", JSON.toJSONString(dto));
                throw new BusinessException("查询患者业务就诊人失败");
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询患者业务就诊人异常", e);
        }
        return null;
    }

    public List<PatientProfileCommonVO> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto) {
        try {
            log.info("批量查询就诊人列表公共方法入参：{}", JSON.toJSONString(dto));
            Result<List<PatientProfileCommonVO>> result = patientFeign.listPatientProfileCommonBatch(dto);
            log.info("批量查询就诊人列表公共方法 dto={}, 返参：{}", dto, JSON.toJSONString(result));
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("批量查询就诊人列表公共方法失败，dto={}, result={}", JSON.toJSONString(dto), JSON.toJSONString(result));
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("批量查询就诊人列表公共方法异常", e);
        }
        return Lists.newArrayList();
    }

    public List<Long> searchPatientProfileIds(PatientProfileSearchDTO request) {
        try {
            log.info("搜索就诊人 入参：{}", JSON.toJSONString(request));
            Result<List<Long>> result = patientFeign.searchPatientProfileIds(request);
            log.info("搜索就诊人 request={}, 返参：{}", request, JSON.toJSONString(result));
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("搜索就诊人 失败，request={}, result={}", JSON.toJSONString(request), JSON.toJSONString(result));
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("搜索就诊人 异常", e);
        }
        return Lists.newArrayList();
    }

    public List<PatientProfileCommonVO> listPatientProfileInfo(List<Long> patientProfileIds) {
        try {
            log.info("批量查询就诊人列表公共方法入参：{}", JSON.toJSONString(patientProfileIds));
            if (patientProfileIds == null) {
                return Lists.newArrayList();
            }
            Result<List<PatientProfileCommonVO>> result = patientFeign.listPatientProfileInfo(patientProfileIds);
            log.info("批量查询就诊人列表公共方法返参：{}", JSON.toJSONString(result));
            if (result == null || !result.isSuccess()) {
                return Collections.emptyList();
            }
            return result.getData() == null ? Collections.emptyList() : result.getData();
        } catch (Exception e) {
            log.error("搜索就诊人 异常", e);
        }
        return Collections.emptyList();
    }


}
