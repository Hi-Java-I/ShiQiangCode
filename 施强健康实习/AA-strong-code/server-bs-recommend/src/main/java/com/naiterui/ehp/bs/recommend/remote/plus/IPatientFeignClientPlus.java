package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.util.ObjectUtil;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bo.PatientBO;
import com.naiterui.ehp.bs.recommend.remote.IPatientFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IPatientNewFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class IPatientFeignClientPlus {

    @Autowired
    private IPatientNewFeignClient iPatientNewFeignClient;

    @Autowired
    private IPatientFeignClient patientFeignClient;


    public List<PatientProfileCommonVO> listPatientProfileInfo(List<Long> patientProfileIds) {
        try {
            log.info("查询就诊人列表方法入参：{}", JSON.toJSONString(patientProfileIds));
            if (CollectionUtils.isEmpty(patientProfileIds)) {
                return Collections.emptyList();
            }
            Result<List<PatientProfileCommonVO>> result = iPatientNewFeignClient.listPatientProfileInfo(patientProfileIds);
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


    public PatientProfileCommonVO getBusinessPatientProfileInfo(PatientProfileBusinessDTO dto) {
        try {
            // 判断参数是否存在
            if (dto == null) {
                return new PatientProfileCommonVO();
            }
            log.info("获取业务关联就诊人信息参数, PatientProfileBusinessDTO={}", dto);
            Result<PatientProfileCommonVO> info = iPatientNewFeignClient.getBusinessPatientProfileInfo(dto);
            if (info == null || !info.isSuccess()) {
                return new PatientProfileCommonVO();
            }
            log.info("获取业务关联就诊人信息结果, result={}", dto);
            return info.getData();
        } catch (Exception e) {
            log.error("获取业务关联就诊人信息方法异常，error：{}", e.getMessage());
        }
        return new PatientProfileCommonVO();
    }

    public List<PatientProfileCommonVO> listPatientProfileInfoByUcPatientIds(List<Long> ids) {
        try {
            log.info("批量查询就诊人列表参数, ucPatients={}", ids);
            // 检验参数是否为空
            if(CollectionUtils.isEmpty(ids)){
                return Collections.emptyList();
            }
            Result<List<PatientProfileCommonVO>> result = iPatientNewFeignClient.listPatientProfileInfoByUcPatientIds(ids);
            log.info("批量查询就诊人列表结果, result={}", result);
            if (result == null || !result.isSuccess()) {
                return Collections.emptyList();
            }
            // 传入数据进行查询
            return result.getData();
        } catch (Exception e) {
            log.error("批量查询就诊人列表方法异常,error:{}", e.getMessage());
        }
        return Collections.emptyList();
    }

    public List<Long> listPatientProfileIds(PatientProfileSearchDTO dto) {
        // 检验参数是否为空
        if(dto == null){
            return null;
        }
        Result<List<Long>> listResult = iPatientNewFeignClient.searchPatientProfileIds(dto);
        if (listResult == null || !listResult.isSuccess()) {
            return null;
        }
        // 传入数据进行查询
        return listResult.getData();
    }

    public List<Long> listPatientProfileIds(Long ucPatientId, Long ucDoctorId, String patientProfileSearchKey) {
        try {
            log.info("根据搜索字段获取就诊人Ids, ucPatientId={}, ucDoctorId={}, patientProfileSearchKey={}", ucPatientId, ucDoctorId, patientProfileSearchKey);
            PatientProfileSearchDTO dto = new PatientProfileSearchDTO();
            dto.setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId).setPatientProfileSearchKey(patientProfileSearchKey);
            List<Long> result = listPatientProfileIds(dto);
            log.info("根据搜索字段获取就诊人Ids, result={}", result);
            return result;
        } catch (Exception e) {
            log.error("根据搜索字段获取就诊人Ids方法异常,error:{}", e.getMessage());
        }
        return Collections.emptyList();
    }



    public PatientBO getBaseInfo(Long patientId) {
        if (patientId == null || patientId <= 0) {
            return new PatientBO();
        }
        ResponseVO<PatientBO> baseInfo = patientFeignClient.getBaseInfo(patientId);
        if (baseInfo == null) {
            return new PatientBO();
        }
        return baseInfo.getData() == null ? new PatientBO() : baseInfo.getData().get(0);
    }


    public Patient getPatient(Long patientId) {
        try {
            log.info("查询患者信息参数, patientId={}", patientId);
            if (patientId == null || patientId <= 0) {
                return new Patient();
            }
            Patient baseInfo = patientFeignClient.getPatient(patientId);
            log.info("查询患者信息结果, result={}", baseInfo);
            return baseInfo == null ? new Patient() : baseInfo;
        } catch (Exception e) {
            log.error("查询患者信息方法异常, error:{}", e.getMessage());
        }
        return new Patient();
    }

    public List<PatientProfileCommonVO> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto) {
        try {
            log.info("批量查询就诊人列表公共方法入参：{}", JSON.toJSONString(dto));
            Result<List<PatientProfileCommonVO>> result = iPatientNewFeignClient.listPatientProfileCommonBatch(dto);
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

    public List<Long> searchPatientProfileIds(PatientProfileSearchDTO dto) {
        try {
            log.info("搜索就诊人 入参：{}", JSON.toJSONString(dto));
            Result<List<Long>> result = iPatientNewFeignClient.searchPatientProfileIds(dto);
            log.info("搜索就诊人 dto={}, 返参：{}", dto, JSON.toJSONString(result));
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("搜索就诊人 失败，dto={}, result={}", JSON.toJSONString(dto), JSON.toJSONString(result));
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("搜索就诊人 方法异常", e);
        }
        return Lists.newArrayList();
    }

    public void synPatientToProfileSelf(PatientProfileCommonDTO req) {
        try {
            log.info("患者完善信息 同步更新本人就诊人：{}", JSON.toJSONString(req));
            Result<Void> result = iPatientNewFeignClient.synPatientToProfileSelf(req);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("患者完善信息 同步更新本人就诊人，{}", JSON.toJSONString(req));
                throw new BusinessException("患者完善信息 同步更新本人就诊人失败");
            }
        } catch (Exception e) {
            log.error("患者完善信息 同步更新本人就诊人异常", e);
        }
    }
}
