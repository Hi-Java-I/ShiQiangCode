package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.dto.HospitalShippingAddressDTO;
import com.drstrong.health.order.model.request.DoctorQueryRequest;
import com.drstrong.health.order.remote.old.IDoctorFeignClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author huangpeng
 * @description DoctorRemotePlusService
 * @since 2024/2/28
 */
@Slf4j
@Service
public class DoctorRemotePlusService {

    @Resource
    private IDoctorFeignClient iDoctorFeignClient;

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
            ResponseVO<DoctorInfoVO> result = iDoctorFeignClient.getDoctorInfoByIds(doctorQueryRequest);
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

    /**
     * @title 根据医生姓名获取医生信息（精确查询）
     * @description
     * @author liuyi
     * @create 2024/8/26
     * @version 1.0
     * @param[1] name
     * @return List<DoctorInfoVO>
     */
    public List<DoctorInfoVO> getDoctorInfoByName(DoctorQueryRequest doctorQueryRequest) {
        if (StrUtil.isBlank(doctorQueryRequest.getName()) && doctorQueryRequest.getDoctorId() == null) {
            return Lists.newArrayList();
        }
        try {
            log.info("invoke iDoctorFeignClient.getDoctorInfoByName param:{}--{}", doctorQueryRequest.getName(), doctorQueryRequest.getDoctorId());
            ResponseVO<DoctorInfoVO> result = iDoctorFeignClient.getDoctorInfoByIdName(doctorQueryRequest);
            if (Objects.nonNull(result) && result.getCode() == 0 && CollectionUtil.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                log.info("invoke iDoctorFeignClient.getDoctorInfoByName result data is null");
            }
        } catch (Exception e) {
            log.error("invoke iDoctorFeignClient.getDoctorInfoByName error，Exception:", e);
        }
        return Lists.newArrayList();
    }

    /**
     * 根据医生ID查询 teamId
     *
     * @param doctorIds
     * @return
     */
    public Map<Long, Long> getTeamIdByDoctorId(Set<Long> doctorIds) {
        if (CollectionUtils.isEmpty(doctorIds)) {
            return Maps.newHashMap();
        }
        try {
            HashMap<Long, Long> result = Maps.newHashMap();
            log.info("invoke iDoctorFeignClient.getTeamIdByDoctorId param:{}", doctorIds);
            for (Long doctorId : doctorIds) {
                Long teamId = iDoctorFeignClient.getTeamIdByDoctorId(doctorId);
                result.put(doctorId, teamId);
            }
            return result;
        } catch (Exception e) {
            log.error("invoke iDoctorFeignClient.getTeamIdByDoctorId error,param:{}", doctorIds, e);
        }
        return Maps.newHashMap();
    }

    /**
     * 根据医生ID查询 teamId
     *
     * @param hospitalId
     * @return
     */
    public HospitalShippingAddressDTO getHospitalShippingAddress(Long hospitalId) {
        if (Objects.isNull(hospitalId)) {
            return null;
        }
        try {
            log.info("invoke iDoctorFeignClient.getHospitalShippingAddress param:{}", hospitalId);
            return iDoctorFeignClient.getHospitalShippingAddress(hospitalId);
        } catch (Exception e) {
            log.error("invoke iDoctorFeignClient.getHospitalShippingAddress error,param:{}", hospitalId, e);
        }
        return null;
    }
}
