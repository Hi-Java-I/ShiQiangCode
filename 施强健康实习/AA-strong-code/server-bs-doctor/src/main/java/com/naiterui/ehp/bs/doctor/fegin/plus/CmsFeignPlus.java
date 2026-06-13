package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.response.BannerInfoResponse;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bs.doctor.fegin.ICmsFeignClient;
import com.naiterui.ehp.bs.doctor.reponse.CmsCityResponse;
import com.naiterui.ehp.bs.doctor.reponse.CmsHospitalResponse;
import com.naiterui.ehp.bs.doctor.request.CmsHospitalQuery;
import com.naiterui.ehp.bs.doctor.request.ModifyUnitRequest;
import com.naiterui.ehp.bs.doctor.vo.HospitalSourceVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author: wuhuan
 * @decription:
 * @date: 2024/12/6 14:14
 */
@Slf4j
@Component
public class CmsFeignPlus {


    @Resource
    private ICmsFeignClient iCmsFeignClient;


    /**
     * 获取医院号源信息
     * @param id
     * @return
     */
    public HospitalSourceVo queryByHospitalId(Long id) {
        try {
            log.info("调用CMS获取医院号源信息，Param:id：{}", id);
            HospitalSourceVo hospitalSourceVo = iCmsFeignClient.queryByHospitalId(id);
            log.warn("调用CMS获取医院号源信息，id：{}, hospitalResponse：{}", id, JSON.toJSONString(hospitalSourceVo));
            return hospitalSourceVo;
        } catch (Exception e) {
            log.error("调用CMS获取医院号源信息，id：{}，", id, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CmsHospitalResponse getHospitalById(Integer unitId) {
        try {
            log.info("CmsFeignPlus.getHospitalById：{}", unitId);
            return iCmsFeignClient.getHospitalById(unitId);
        } catch (Exception e) {
            log.error("CmsFeignPlus.getHospitalById", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Result modifyUnit(ModifyUnitRequest request) {
        try {
            log.info("调用CMS新增或修改医院信息，request：{}", JSONObject.toJSONString(request));
            return iCmsFeignClient.modifyUnit(request);
        } catch (Exception e) {
            log.error("调用CMS新增或修改医院信息，", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<CmsCityResponse> getCity() {
        try {
            return iCmsFeignClient.getCity();
        } catch (Exception e) {
            log.error("调用CMS获取省市区信息", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PageResult<CmsHospitalResponse> pageExistUnitByName(CmsHospitalQuery hospitalQuery) {
        try {
            log.info("CmsFeignPlus.pageExistUnitByName，request：{}", JSONObject.toJSONString(hospitalQuery));
            return iCmsFeignClient.pageExistUnitByName(hospitalQuery);
        } catch (Exception e) {
            log.error("CmsFeignPlus.pageExistUnitByName，", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<BannerInfoResponse> listByIds(List<Long> ids) {
        try {
            return iCmsFeignClient.listByIds(ids);
        } catch (Exception e) {
            log.error("CmsFeignPlus.listByIds,ids{}，", JSONObject.toJSONString(ids), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 获取医院号源信息
     * @param id
     * @return
     */
    public HospitalVO queryById(Long id) {
        try {
            HospitalVO hospitalSourceVo = iCmsFeignClient.queryById(id);
            log.warn("调用CMS获取医院信息，id：{}, hospitalResponse：{}", id, JSON.toJSONString(hospitalSourceVo));
            return hospitalSourceVo;
        } catch (Exception e) {
            log.error("调用CMS获取医院号源信息，id：{}，", id, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
