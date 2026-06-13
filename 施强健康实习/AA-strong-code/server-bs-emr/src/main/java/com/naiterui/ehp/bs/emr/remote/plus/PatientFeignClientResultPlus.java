package com.naiterui.ehp.bs.emr.remote.plus;

import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.emr.remote.IPatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class PatientFeignClientResultPlus {

    @Resource
    private IPatientFeignClient patientFeignClient;

    public List<PatientProfileCommonVO> listPatientProfileInfo(List<Long> patientProfileIds) {
        try {
            log.info("批量查询就诊人 入参：{}", JSON.toJSONString(patientProfileIds));
            // 判断查询条件是否为空
            if(CollectionUtils.isEmpty(patientProfileIds)){
                return Collections.emptyList();
            }
            // 开始查询
            List<PatientProfileCommonVO> result = patientFeignClient.listPatientProfileInfoResponseVO(patientProfileIds);
            log.info("批量查询就诊人 dto={}, 返参：{}", patientProfileIds, JSON.toJSONString(result));
            // 判断查询出的数据是否null，或者查询失败
            if(CollectionUtils.isEmpty(result)){
                return Collections.emptyList();
            }
            // 返回查询结果
            return result;
        } catch (Exception e) {
            log.error("批量查询就诊人 方法异常", e);
        }
        return Collections.emptyList();
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfo(PatientProfileBusinessDTO dto) {
        try {
            log.info("后端查询业务关联就诊人 入参：{}", JSON.toJSONString(dto));
            // 检验参数是否为空
            if(dto == null){
                return new PatientProfileCommonVO();
            }
            // 传入数据进行查询
            PatientProfileCommonVO info = patientFeignClient.getBusinessPatientProfileInfoResponseVO(dto);
            log.info("后端查询业务关联就诊人 dto={}, 返参：{}", dto, JSON.toJSONString(info));
            if (info == null) {
                return new PatientProfileCommonVO();
            }
            return info;
        } catch (Exception e) {
            log.error("后端查询业务关联就诊人 方法异常", e);
        }
        return new PatientProfileCommonVO();

    }

    public List<PatientProfileCommonVO> listPatientProfileInfoByUcPatientIds(List<Long> ids) {
        try {
            log.info("批量查询关系为本人的就诊人信息 入参：{}", JSON.toJSONString(ids));
            // 检验参数是否为空
            if(CollectionUtils.isEmpty(ids)){
                return null;
            }
            // 传入数据进行查询
            List<PatientProfileCommonVO> result = patientFeignClient.listPatientProfileInfoByUcPatientIdsResponseVO(ids);
            log.info("批量查询关系为本人的就诊人信息 dto={}, 返参：{}", ids, JSON.toJSONString(result));
            if (CollectionUtils.isEmpty(result)) {
                return Collections.emptyList();
            }
            return result;
        } catch (Exception e) {
            log.error("批量查询关系为本人的就诊人信息 方法异常", e);
        }
        return Collections.emptyList();

    }

    public List<PatientProfileCommonVO> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto) {
        try {
            log.info("批量查询就诊人列表公共方法 入参：{}", JSON.toJSONString(dto));
            if (dto == null) {
                return Collections.emptyList();
            }
            List<PatientProfileCommonVO> patientProfileCommonVOS = patientFeignClient.listPatientProfileCommonBatchResponseVO(dto);
            log.info("批量查询就诊人列表公共方法 dto={}, 返参：{}", dto, JSON.toJSONString(patientProfileCommonVOS));
            if (CollectionUtils.isEmpty(patientProfileCommonVOS)) {
                return Collections.emptyList();
            }
            return patientProfileCommonVOS;
        } catch (Exception e) {
            log.error("批量查询就诊人列表公共方法 方法异常", e);
        }
        return Collections.emptyList();
    }


    public List<Long> searchPatientProfileIds(PatientProfileSearchDTO dto) {
        try {
            log.info("搜索就诊人 入参：{}", JSON.toJSONString(dto));
            List<Long> result = patientFeignClient.searchPatientProfileIdsResponseVO(dto);
            log.info("搜索就诊人 dto={}, 返参：{}", dto, JSON.toJSONString(result));
            if (CollectionUtils.isEmpty(result)) {
                return Lists.newArrayList();
            }
            return result;
        } catch (Exception e) {
            log.error("搜索就诊人 方法异常", e);
        }
        return Lists.newArrayList();
    }
}
