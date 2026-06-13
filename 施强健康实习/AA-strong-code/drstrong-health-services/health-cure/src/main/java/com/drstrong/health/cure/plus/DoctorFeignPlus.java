package com.drstrong.health.cure.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.doctor.DrOutpatientInfoListDTO;
import com.drstrong.health.common.dto.survey.BatchSurveySendDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorHospitalMappingRequest;
import com.drstrong.health.common.request.DoctorRequest;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;
import com.drstrong.health.common.vo.doctor.CooperationDoctorlVO;
import com.drstrong.health.common.vo.doctor.CooperationHospitalVO;
import com.drstrong.health.common.vo.doctor.DoctorCommonVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalMappingVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalNumberSourceVO;
import com.drstrong.health.common.vo.doctor.DoctorSurveyVO;
import com.drstrong.health.cure.feign.DoctorFeign;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class DoctorFeignPlus {


    @Resource
    private DoctorFeign doctorFeign;

    @Resource
    private DoctorFacade doctorFacade;

    public List<DrOutpatientInfoVO> commonListOutpatientInfo(DrOutpatientInfoListDTO dto) {
        try {
            log.info("[health-doctor] [commonListOutpatientInfo] [查询坐诊机构信息] [start] param:{}",dto);
            Result<List<DrOutpatientInfoVO>> response = doctorFeign.commonListOutpatientInfo(dto);
            if (null != response && response.isSuccess()) {
                log.info("[health-doctor] [commonListOutpatientInfo] [查询坐诊机构信息] [success] param:{} response:{}",dto,response);
                return response.getData();
            }
            log.warn("[health-doctor] [commonListOutpatientInfo] [查询坐诊机构信息] [error] param:{} response:{}",dto,response);
        } catch (Exception e) {
            log.error("[health-doctor] [commonListOutpatientInfo] [查询坐诊机构信息] [error] param:{},e:{}",dto,e);
        }
        return null;
    }

    public BatchSurveySendDTO batchSendSurvey(BatchSurveySendDTO batchSurveySendDTO) {
        try {
            log.info("[health-doctor] [batchSendSurvey] [发送量表] [start] param:{}",batchSurveySendDTO);
            Result<BatchSurveySendDTO>  response = doctorFeign.batchSendSurvey(batchSurveySendDTO);
            if (null != response && response.isSuccess()) {
                log.info("[health-doctor] [batchSendSurvey] [发送量表] [success] param:{} response:{}",batchSurveySendDTO,response);
                return response.getData();
            }
            log.warn("[health-doctor] [batchSendSurvey] [发送量表] [error] param:{} response:{}",batchSurveySendDTO,response);
        } catch (Exception e) {
            log.error("[health-doctor] [batchSendSurvey] [发送量表] [error] param:{},e:{}",batchSurveySendDTO,e);
        }
        return null;
    }

    public List<DoctorSurveyVO> getDoctorSurveyListByDoctorId(Long doctorId,  Integer defaultType,  Integer defaultValue,Integer onlyFirstCure) {
        try {
            log.info("[health-doctor] [getDoctorSurveyListByDoctorId] [获取医生设置的量表] [start] doctorId:{} defaultType:{} defaultValue:{} onlyFirstCure:{}",doctorId,defaultType,defaultValue,onlyFirstCure);
            Result<List<DoctorSurveyVO>>  response = doctorFeign.getDoctorSurveyListByDoctorIdV2(doctorId,defaultType,defaultValue,onlyFirstCure);
            if (null != response && response.isSuccess()) {
                log.info("[health-doctor] [getDoctorSurveyListByDoctorId] [获取医生设置的量表] [success] doctorId:{} defaultType:{} defaultValue:{} onlyFirstCure:{} response:{}",doctorId,defaultType,defaultValue,onlyFirstCure,response);
                return response.getData();
            }
            log.warn("[health-doctor] [getDoctorSurveyListByDoctorId] [获取医生设置的量表] [error] doctorId:{} defaultType:{} defaultValue:{} onlyFirstCure:{} response:{}",doctorId,defaultType,defaultValue,onlyFirstCure,response);
        } catch (Exception e) {
            log.error("[health-doctor] [getDoctorSurveyListByDoctorId] [获取医生设置的量表] [error] doctorId:{} defaultType:{} defaultValue:{} onlyFirstCure:{},e:{}",doctorId,defaultType,defaultValue,onlyFirstCure,e);
        }
        return null;
    }

    public DoctorVO getDoctorInfoByUcDoctorId(Long ucDoctorId) {
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }

    public void batchSendDoctorNotice(List<NoticePushMqRequest> noticePushMqRequest) {
        if (CollUtil.isEmpty(noticePushMqRequest)) {
            return;
        }

        try {
            log.info("开始发送医生通知，Param：{}", noticePushMqRequest);
            Result<Void> result = doctorFeign.batchSendDoctorNotice(noticePushMqRequest);
            if (null == result || !result.isSuccess()) {
                log.error("发送医生通知失败，Param：{}， result:{}", noticePushMqRequest, result);
            }
        } catch (Exception e) {
            log.error("发送医生通知失败，Param：{}", noticePushMqRequest, e);
        }
    }

    public boolean isOpenReserve(Long doctorId) {
        if (null == doctorId) {
            return false;
        }

        try {
            Result<Boolean> result = doctorFeign.isOpenReserve(doctorId);
            log.info("查询医生是否开启复诊预约：{}", JSON.toJSONString(result));
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("校验复诊预约开关失败，Param：{}", doctorId, e);
        }
        return false;
    }

    public DoctorHospitalNumberSourceVO queryHospitalNumberSourceSetting(Long ucDoctorId,Long doctorId, Long hospitalId) {
        try {
            log.info("远程调用doctor服务 queryHospitalNumberSourceSetting-ucDoctorId：{},doctorId:{}, hospitalId={}", ucDoctorId,doctorId, hospitalId);
            Result<DoctorHospitalNumberSourceVO> result = doctorFeign.queryHospitalNumberSourceSettingByHospitalId(hospitalId);
            log.info("远程调用doctor服务 queryHospitalNumberSourceSetting-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用doctor服务 queryHospitalNumberSourceSetting-ucDoctorId:{}, doctorId:{}", ucDoctorId,doctorId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public CooperationHospitalVO queryCooperationHospitalDepartment(Long hospitalId, Long doctorId) {
        try {
            log.info("远程调用doctor服务 queryCooperationHospitalDepartment-hospitalId：{},doctorId:{}", hospitalId,doctorId);
            Result<CooperationHospitalVO> result = doctorFeign.queryCooperationHospitalDepartment(hospitalId, doctorId);
            log.info("远程调用doctor服务 queryCooperationHospitalDepartment-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用doctor服务 queryCooperationHospitalDepartment-hospitalId:{}, doctorId:{}", hospitalId,doctorId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public String queryHospitalDoctorId(Long ucDoctorId, Long doctorId, Long hospitalId) {
        try {
            log.info("远程调用doctor服务 queryHospitalDoctorId-ucDoctorId：{},doctorId:{}", ucDoctorId,doctorId);
            Result<String> result = doctorFeign.queryHospitalDoctorIdByHospitalId(ucDoctorId, doctorId, hospitalId);
            log.info("远程调用doctor服务 queryHospitalDoctorId-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用doctor服务 queryCooperationHospitalDepartment-ucDoctorId:{}, doctorId:{}", ucDoctorId,doctorId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public List<CooperationHospitalVO> queryCooperationDepartmentList(Long hospitalId) {
        try {
            log.info("远程调用doctor服务 queryCooperationDepartmentList-hospitalId：{},doctorId:{}", hospitalId);
            Result<List<CooperationHospitalVO>> result = doctorFeign.queryCooperationDepartmentList(hospitalId);
            log.info("远程调用doctor服务 queryCooperationDepartmentList-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用doctor服务 queryCooperationDepartmentList-hospitalId:{}", hospitalId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public List<CooperationDoctorlVO> queryCooperationDoctorList(Long hospitalId,Long departmentId) {
        try {
            log.info("远程调用doctor服务 queryCooperationDoctorList-hospitalId：{},departmentId:{}", hospitalId);
            Result<List<CooperationDoctorlVO>> result = doctorFeign.queryCooperationDoctorList(hospitalId,departmentId);
            log.info("远程调用doctor服务 queryCooperationDoctorList-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用doctor服务 queryCooperationDoctorList-hospitalId:{},departmentId:{}", hospitalId,departmentId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public List<DoctorCommonVO> queryDoctorPage(DoctorRequest doctorRequest) {
        try {
            log.info("远程调用doctor服务 queryDoctorPage-doctorRequest：{}", JSON.toJSONString(doctorRequest));
            Result<PageResult<DoctorCommonVO>> result = doctorFeign.queryDoctorPage(doctorRequest);
            log.info("远程调用doctor服务 queryDoctorPage-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData().getList();
            }
        } catch (Exception e) {
            log.error("远程调用doctor服务 queryDoctorPage-doctorRequest:{}", JSON.toJSONString(doctorRequest), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public List<DoctorHospitalMappingVO> queryDoctorHospitalMapping(DoctorHospitalMappingRequest doctorRequest) {
        try {
            log.info("远程调用doctor服务 queryDoctorHospitalMapping-doctorRequest：{}", JSON.toJSONString(doctorRequest));
            Result<List<DoctorHospitalMappingVO>> result = doctorFeign.queryDoctorHospitalMapping(doctorRequest);
            log.info("远程调用doctor服务 queryDoctorHospitalMapping-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用doctor服务 queryDoctorHospitalMapping-doctorRequest:{}", JSON.toJSONString(doctorRequest), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public String getHospitalNameById(Long hospitalId) {
        try {
            log.info("远程调用doctor服务 getHospitalNameById-hospitalId：{}", hospitalId);
            Result<String> result = doctorFeign.getHospitalNameById(hospitalId);
            log.info("远程调用doctor服务 getHospitalNameById-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用doctor服务 getHospitalNameById-hospitalId:{}", hospitalId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public DoctorVO getDoctorInfoById(Long doctorId) {
        try {
            log.info("getDoctorInfoById request:{}", JSONObject.toJSONString(doctorId));
            Result<DoctorVO> result = doctorFacade.selectById(doctorId);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[user服务调用异常:selectById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 获取医生图文咨询文案
     *
     * @author liuqiuyi
     * @date 2025/10/24 14:46
     */
    public String queryDoctorConsultGuideContent(Long doctorId, Long ucDoctorId) {
        try {
            log.info("queryDoctorConsultGuideContent request:{},{}", doctorId, ucDoctorId);
            Result<String> result = doctorFeign.queryDoctorConsultGuideContent(doctorId, ucDoctorId);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("获取医生图文咨询文案失败,返回值为:{}", JSONUtil.toJsonStr(result));
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("获取医生图文咨询文案失败:", e);
            return null;
        }
    }

    public String queryDoctorPhoneConsultGuideContent(Long doctorId, Long ucDoctorId) {
        try {
            log.info("queryDoctorPhoneConsultGuideContent request:{},{}", doctorId, ucDoctorId);
            Result<String> result = doctorFeign.queryDoctorPhoneConsultGuideContent(doctorId, ucDoctorId);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("获取医生电话咨询文案失败,返回值为:{}", JSONUtil.toJsonStr(result));
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("获取医生电话咨询文案失败:", e);
            return null;
        }
    }

    public String queryDoctorVideoConsultGuideContent(Long doctorId, Long ucDoctorId) {
        try {
            log.info("queryDoctorVideoConsultGuideContent request:{},{}", doctorId, ucDoctorId);
            Result<String> result = doctorFeign.queryDoctorVideoConsultGuideContent(doctorId, ucDoctorId);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("获取医生视频咨询文案失败,返回值为:{}", JSONUtil.toJsonStr(result));
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("获取医生视频咨询文案异常,doctorId:{},ucDoctorId:{}", doctorId, ucDoctorId, e);
            return null;
        }
    }
}
