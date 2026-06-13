package com.drstrong.health.user.remote;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessListDTO;
import com.drstrong.health.common.dto.patient.PatientProfileCommonDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.request.QueryDoctorRequest;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.RecommendDoctorResponse;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.feign.IPatientFeignClient;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/9 20:27
 */
@Component
@Slf4j
public class PatientRemotePlus {

    @Resource
    private IPatientFeignClient patientFeign;
    @Resource
    private PatientFacade patientFacade;

    public List<FullCourseRecordResponse> getByUcPatientIdList(List<Long> ucPatientIdList) {
        if (CollUtil.isEmpty(ucPatientIdList)) {
            return Lists.newArrayList();
        }

        try {
            Result<List<FullCourseRecordResponse>> result = patientFeign.getByUcPatientIdList(ucPatientIdList);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取全病程服务消息失败", e);
        }
        return Lists.newArrayList();
    }

    public String bindDoctorWithSource(BindDoctorRequest request) {
        log.info("医患绑定参数,param:{}", JSONUtil.toJsonStr(request));
        if (ObjectUtil.isNull(request)) {
            return StrUtil.EMPTY;
        }
        try {
            Result<String> result = patientFeign.bindDoctorWithSource(request);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("医患绑定失败", e);
        }
        return StrUtil.EMPTY;
    }


    public List<Long> selectUcUserIdByLikeName(String name) {
        try {
            Result<List<Long>> ucPatientIds = patientFacade.selectUcUserIdByLikeName(name);
            log.info("根据名称查询患者ucId：{}，name：{}", ucPatientIds, name);
            if (ucPatientIds.isSuccess()&& CollectionUtils.isNotEmpty(ucPatientIds.getData())){
                return ucPatientIds.getData();
            }
        } catch (Exception e) {
            log.error("根据名称获取患者信息错误", e);
        }
        return new ArrayList<>();
    }

    public List<PatientVO> selectByUcUserIdsWithBody(List<Long> ucPatientIdList) {
        if (CollUtil.isEmpty(ucPatientIdList)) {
            return Lists.newArrayList();
        }

        try {
            Result<List<PatientVO>> result = patientFacade.selectByUcUserIdsWithBody(ucPatientIdList);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取患者列表错误", e);
        }
        return Lists.newArrayList();
    }

    public PatientVO selectById(Long patientId) {
        try {
            Result<PatientVO> result = patientFacade.selectById(patientId);
            if (!result.isSuccess()) {
                log.error("根据id获取患者信息错误, id:{}, result:{}", patientId, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("根据id获取患者信息成功, id:{}, result:{}", patientId, result);
            return result.getData();
        }catch (Exception e) {
            log.error("根据id获取患者信息错误, id:{}, error:{}", patientId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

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

    public List<PatientVO> selectUcUserIdByLikeNameAndUcId(NameAndUcIdListResponse response) {
        try {
            Result<List<PatientVO>> ucPatientIds = patientFacade.selectUcUserIdByLikeNameAndUcId(response);
            log.info("根据名称和患者ucId查询患者ucId：{}，name：{} size:{}", ucPatientIds, response.getName(), response.getUcIdList().size());
            if (ucPatientIds.isSuccess() && CollectionUtils.isNotEmpty(ucPatientIds.getData())) {
                return ucPatientIds.getData();
            }
        } catch (Exception e) {
            log.error("根据名称和患者ucId查询患者错误", e);
        }
        return new ArrayList<>();
    }
    /**
     * 获取更年期推荐医生分页数据
     * @param request 查询参数
     * @return 推荐医生分页结果
     */
    public RecommendDoctorResponse getMenopauseDoctorList(QueryDoctorRequest request) {
        if (ObjectUtil.isNull(request)) {
            log.warn("更年期推荐医生查询参数为空");
            return new RecommendDoctorResponse(); // 或者 return null;
        }

        try {
            Result<RecommendDoctorResponse> response = patientFeign.getMenopauseDoctorList(request);
            if (response != null && response.isSuccess()) {
                return response.getData();
            } else {
                log.error("获取更年期推荐医生失败，响应: {}", response);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("远程调用更年期推荐医生失败, request: {}", request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PatientVO selectByUcUserId(Long ucPatientId) {
        try {
            Result<PatientVO> result = patientFacade.selectByUcUserId(ucPatientId);
            if (!result.isSuccess()) {
                log.error("根据ucId获取患者信息错误, id:{}, result:{}", ucPatientId, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("根据ucId获取患者信息成功, id:{}, result:{}", ucPatientId, result);
            return result.getData();
        }catch (Exception e) {
            log.error("根据ucId获取患者信息错误, id:{}, error:{}", ucPatientId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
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

    public void initPatientProfile(PatientProfileSaveOrUpdateMqMsg req) {
        try {
            log.info("初始化本人就诊人：{}", JSON.toJSONString(req));
            Result<Void> result = patientFeign.initPatientProfile(req);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("初始化本人就诊人，{}", JSON.toJSONString(req));
                throw new BusinessException("初始化本人就诊人失败");
            }
        } catch (Exception e) {
            log.error("初始化本人就诊人异常", e);
        }
    }

    public void updatePatientProfile(PatientProfileSaveOrUpdateMqMsg req) {
        try {
            log.info("实名认证后同步本人就诊人：{}", JSON.toJSONString(req));
            Result<Void> result = patientFeign.initPatientProfile(req);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("实名认证后同步本人就诊人，{}", JSON.toJSONString(req));
                throw new BusinessException("实名认证后同步本人就诊人失败");
            }
        } catch (Exception e) {
            log.error("实名认证后同步本人就诊人异常", e);
        }
    }

    public void synPatientToProfileSelf(PatientProfileCommonDTO req) {
        try {
            log.info("患者完善信息 同步更新本人就诊人：{}", JSON.toJSONString(req));
            Result<Void> result = patientFeign.synPatientToProfileSelf(req);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("患者完善信息 同步更新本人就诊人，{}", JSON.toJSONString(req));
                throw new BusinessException("患者完善信息 同步更新本人就诊人失败");
            }
        } catch (Exception e) {
            log.error("患者完善信息 同步更新本人就诊人异常", e);
        }
    }

    public List<PatientVO> selectPatientByPatientIds(List<Long> patientIdList) {
        if (CollUtil.isEmpty(patientIdList)) {
            return Lists.newArrayList();
        }

        try {
            Result<List<PatientVO>> result = patientFacade.selectPatientByPatientIds(patientIdList);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取患者列表错误", e);
        }
        return Lists.newArrayList();
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfo(PatientProfileBusinessDTO dto) {
        try {
            log.info("后端查询业务关联就诊人入参：{}", JSON.toJSONString(dto));
            Result<PatientProfileCommonVO> result = patientFeign.getBusinessPatientProfileInfo(dto);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("后端查询业务关联就诊人失败，{}", JSON.toJSONString(dto));
                throw new BusinessException("后端查询业务关联就诊人失败");
            }
            return result.getData();
        } catch (Exception e) {
            log.error("后端查询业务关联就诊人错误", e);
        }
        return null;
    }

    public List<PatientProfileCommonVO> listBusinessPatientProfile(PatientProfileBusinessListDTO dto) {
        try {
            log.info("查询业务关联就诊人列表入参：{}", JSON.toJSONString(dto));
            Result<List<PatientProfileCommonVO>> result = patientFeign.listBusinessPatientProfile(dto);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("查询业务关联就诊人列表失败，{}", JSON.toJSONString(dto));
                throw new BusinessException("查询业务关联就诊人列表失败");
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询业务关联就诊人列表错误", e);
        }
        return null;
    }

    public List<PatientProfileCommonVO> listPatientProfileInfo(List<Long> patientProfileIds) {
        try {
            log.info("查询就诊人列表方法入参：{}", JSON.toJSONString(patientProfileIds));
            if (cn.strong.common.utils.CollectionUtils.isEmpty(patientProfileIds)) {
                return Collections.emptyList();
            }
            Result<List<PatientProfileCommonVO>> result = patientFeign.listPatientProfileInfo(patientProfileIds);
            log.info("查询就诊人列表方法返回结果：{}", JSON.toJSONString(result));
            if (result == null || !result.isSuccess()) {
                return Collections.emptyList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询就诊人列表方法异常，error:{}", e.getMessage());
        }
        return Collections.emptyList();
    }
}
