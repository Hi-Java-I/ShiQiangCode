package com.drstrong.health.user.remote;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.doctor.DoctorDetailsVO;
import com.drstrong.health.user.feign.CMSFeign;
import com.drstrong.health.user.vo.StatusVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Component
@Slf4j
public class CMSRemotePlus {

    @Resource
    private CMSFeign cmsFeign;


    public List<DoctorDetailsVO> details(List<Long> doctorIds){
        try {
            log.info("[CMS服务调用:details] 入参 doctorIds:{}", doctorIds);
            Result<List<DoctorDetailsVO>> result = cmsFeign.details(doctorIds);
            log.info("[CMS服务调用:details] 出参 result:{}", JSONObject.toJSONString(result));
            return Optional.ofNullable(result).map(Result::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("[CMS服务调用失败:details] e:", e);
            return Lists.newArrayList();
        }

    }

    public List<HospitalVO> queryHospitalConfigByIdsAndType(Set<Long> hospitalIds, String type) {
        try {
            Result<List<HospitalVO>> result = cmsFeign.queryHospitalConfigByIdsAndType(hospitalIds, type);
            log.info("根据医院查医院配置信息，入参：{} result：{} ", hospitalIds, JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("[cms服务调用异常:queryHospitalConfigByIdsAndType]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<StatusVO> getDoctorCareerTypeEnum() {
        try {
            Result<List<StatusVO>> result = cmsFeign.getDoctorCareerTypeEnum();
            if (ObjectUtil.isNotNull(result) && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                log.info("[cms服务调用:getDoctorCareerTypeEnum] result:{}", JSON.toJSONString(result));
                return result.getData();
            } else {
                log.info("[cms服务调用:getDoctorCareerTypeEnum] result:{}", JSON.toJSONString(result));
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("[cms服务调用异常:getDoctorCareerTypeEnum]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
