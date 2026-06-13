package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.exception.ParamValiateException;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.request.prescription.MallTreatmentPlanReq;
import com.drstrong.health.common.vo.prescription.TreatmentPlanFeeInfo;
import com.drstrong.health.common.vo.prescription.TreatmentPlanInfoVO;
import com.drstrong.health.order.model.request.recommend.RecommendStateRequest;
import com.drstrong.health.product.model.response.result.BusinessException;
import com.drstrong.health.common.request.prescription.MallPrescriptionReq;
import com.drstrong.health.common.response.prescription.MallPrescriptionResponse;
import com.drstrong.health.common.vo.prescription.MallPrescriptionInfoVO;
import com.drstrong.health.order.constants.enums.CartProductTypeEnum;
import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionBaseInfoDTO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.old.prescription.RecommendDetailVO;
import com.drstrong.health.order.model.old.prescription.request.QueryRecommendDetailRequest;
import com.drstrong.health.order.model.vo.HealthPrescriptionInfoVO;
import com.drstrong.health.order.model.vo.MallHealthPrescriptionVO;
import com.drstrong.health.order.remote.outer.PrescriptionRemoteService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.b2c.mall.MallPrescriptionCartVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomExtendBO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * @ClassName: PrescriptionRemotePlusService
 * @Author:fant
 * @Description: 处方远程接口Plus服务
 * @Date:Create in 17:26 2022/1/14
 * @version: v1.0
 */
@Slf4j
@Service
public class PrescriptionRemotePlusService {

    @Resource
    private PrescriptionRemoteService prescriptionRemoteService;

    /**
     * 根据健康辅助方id获取对应的健康辅助方信息
     *
     * @param healthIds
     * @return
     */
    public Map<Long, HealthPrescriptionInfoVO> getHealthInfo(Set<Long> healthIds) {
        log.info("PrescriptionRemotePlusService getHealthInfo healthIds:{}", healthIds);
        Map<Long, HealthPrescriptionInfoVO> resultMap = Maps.newHashMap();
        if (CollectionUtils.isEmpty(healthIds)) {
            return resultMap;
        }
        MallHealthPrescriptionVO healthPrescriptionResult = null;
        try {
            healthPrescriptionResult = prescriptionRemoteService.getInfo(healthIds);
        } catch (Exception e) {
            log.error("invoke B2cRemotePlusService.getHealthInfo an error occurred,param:{}", healthIds, e);
            throw new ParamValiateException("获取健康辅助方信息失败!");
        }
        if (null == healthPrescriptionResult) {
            log.info("PrescriptionRemotePlusService getHealthInfo result is null");
            return resultMap;
        }

        if (CollectionUtils.isEmpty(healthPrescriptionResult.getHealthPrescriptionInfoVOS())) {
            return resultMap;
        }
        resultMap = healthPrescriptionResult.getHealthPrescriptionInfoVOS().stream().collect(Collectors.toMap(HealthPrescriptionInfoVO::getPrescriptionId, hvo -> hvo, (k1, k2) -> k1));
        return resultMap;
    }

    /**
     * 获取处方信息
     *
     * @param prescriptionIds
     * @return
     */
    public Map<Long, MallPrescriptionDTO> getPrescriptionInfo(Set<Long> prescriptionIds) {
        log.info("PrescriptionRemotePlusService getPrescriptionInfo prescriptionIds:{}", prescriptionIds);
        Map<Long, MallPrescriptionDTO> resultMap = Maps.newHashMap();
        if (CollectionUtils.isEmpty(prescriptionIds)) {
            return resultMap;
        }
        List<MallPrescriptionDTO> resultList = null;
        try {
            resultList = prescriptionRemoteService.getChinesePrescription(prescriptionIds);
        } catch (Exception e) {
            log.error("invoke prescriptionRemoteService.getChinesePrescription an error occurred,param:{}", prescriptionIds, e);
            throw new ParamValiateException("获取处方信息失败!");
        }
        if (null == resultList) {
            log.info("PrescriptionRemotePlusService getPrescriptionInfo result is null");
            return resultMap;
        }

        if (CollectionUtils.isEmpty(resultList)) {
            return resultMap;
        }
        resultMap = resultList.stream().collect(Collectors.toMap(MallPrescriptionDTO::getPrescriptionId, hvo -> hvo, (k1, k2) -> k1));
        return resultMap;
    }

    /**
     * 获取治疗方案详情
     *
     * @param mallPrescriptionReqList
     * @return
     */
    public MallPrescriptionResponse getTreatmentPlanInfo(List<MallPrescriptionReq> mallPrescriptionReqList) {
        log.info("获取治疗方案信息 mallPrescriptionReqList:{}", JSON.toJSONString(mallPrescriptionReqList));
        try {
            return prescriptionRemoteService.getTreatmentPlanInfo(mallPrescriptionReqList);
        } catch (Exception e) {
            log.error("获取治疗方案信息,请求参数为:{},异常信息为:", JSONUtil.toJsonStr(mallPrescriptionReqList), e);
            throw new BusinessException("获取治疗方案信息异常");
        }
    }

    /**
     * 获取治疗方案详情V2
     *
     * @param mallTreatmentPlanReq
     * @return
     */
    public MallPrescriptionResponse getTreatmentPlanInfoV2(MallTreatmentPlanReq mallTreatmentPlanReq) {
        log.info("获取治疗方案信息 mallPrescriptionReqList:{}", JSON.toJSONString(mallTreatmentPlanReq));
        try {
            return prescriptionRemoteService.getTreatmentPlanInfoV2(mallTreatmentPlanReq);
        } catch (Exception e) {
            log.error("获取治疗方案信息,请求参数为:{},异常信息为:", JSONUtil.toJsonStr(mallTreatmentPlanReq), e);
            throw new BusinessException("获取治疗方案信息异常");
        }
    }

    /**
     * 获取治疗方案详情
     *
     * @param instanceSnList
     * @return
     */
    public List<TreatmentPlanFeeInfo> getTreatmentPlanFeeInfo(List<String> instanceSnList) {
        log.info("获取治疗方案信息 getTreatmentPlanFeeInfo:{}", JSON.toJSONString(instanceSnList));
        try {
            return prescriptionRemoteService.getTreatmentPlanFeeInfo(instanceSnList);
        } catch (Exception e) {
            log.error("获取治疗方案信息,请求参数为:{},异常信息为:", JSONUtil.toJsonStr(instanceSnList), e);
            throw new BusinessException("获取治疗方案信息异常");
        }
    }

    /**
     * 获取治疗方案详情
     *
     * @param doctorIds
     * @return
     */
    public List<String> getInstanceSnByDoctorId(List<Long> doctorIds) {
        log.info("获取治疗方案信息 getInstanceSnByDoctorId:{}", JSON.toJSONString(doctorIds));
        try {
            return prescriptionRemoteService.getInstanceSnByDoctorId(doctorIds);
        } catch (Exception e) {
            log.error("获取治疗方案信息,请求参数为:{},异常信息为:", JSONUtil.toJsonStr(doctorIds), e);
            throw new BusinessException("获取治疗方案信息异常");
        }
    }

    /**
     * 获取治疗方案处方详情信息
     *
     * @param orderShopCartDOList
     * @return
     */
    public List<TreatmentPlanInfoVO> getPrescriptionDeatil(List<OrderShopCartDO> orderShopCartDOList) {
        log.info("PrescriptionRemotePlusService getPrescriptionDeatilInfo orderShopCartDOList:{}", JSON.toJSONString(orderShopCartDOList));
        List<MallPrescriptionReq> mallPrescriptionReqList = Lists.newArrayList();
        orderShopCartDOList.stream().collect(Collectors.groupingBy(OrderShopCartDO::getBusinessType)).forEach((businessType, orderShopCartDOS) -> {
            mallPrescriptionReqList.add(MallPrescriptionReq.builder().prescriptionType(businessType).prescriptionIdList(orderShopCartDOS.stream().map(OrderShopCartDO::getBusinessId).collect(Collectors.toList())).build());
        });
        MallPrescriptionResponse prescriptionDetailInfo = prescriptionRemoteService.getTreatmentPlanInfo(mallPrescriptionReqList);
        if (Objects.isNull(prescriptionDetailInfo)) {
            throw new ParamValiateException("获取处方信息失败!");
        }
        List<TreatmentPlanInfoVO.PrescriptionDetailVO> prescriptionDetailVOList = prescriptionDetailInfo.getTreatmentPlanInfoVOList().stream().flatMap(s -> s.getPrescriptionDetailList().stream()).collect(Collectors.toList());
        for (TreatmentPlanInfoVO.PrescriptionDetailVO mallPrescriptionInfoVO : prescriptionDetailVOList) {
            if (mallPrescriptionInfoVO.getBuyFlag()) {
                throw new BusinessException("处方已购买,请联系医生重新开方");
            }
            if (mallPrescriptionInfoVO.getInvalidFlag()) {
                throw new BusinessException("处方已作废,请联系医生重新开方");
            }
            if (mallPrescriptionInfoVO.getExpireFlag()) {
                throw new BusinessException("处方已失效,请联系医生重新开方");
            }
        }
        return prescriptionDetailInfo.getTreatmentPlanInfoVOList();
    }

    /**
     * 获取有效联合处方详情信息
     *x
     * @param orderShopCartDOList
     * @return
     */
    @Deprecated
    public List<MallPrescriptionInfoVO> getPrescriptionDeatilInfo(List<OrderShopCartDO> orderShopCartDOList) {
        log.info("PrescriptionRemotePlusService getPrescriptionDeatilInfo orderShopCartDOList:{}", JSON.toJSONString(orderShopCartDOList));
        MallPrescriptionResponse prescriptionDetailInfo = null;
        try {
            List<MallPrescriptionReq> mallPrescriptionReqList = Lists.newArrayList();
            orderShopCartDOList.stream().collect(Collectors.groupingBy(OrderShopCartDO::getBusinessType)).forEach((businessType, orderShopCartDOS) -> {
                mallPrescriptionReqList.add(MallPrescriptionReq.builder().prescriptionType(businessType).prescriptionIdList(orderShopCartDOS.stream().map(OrderShopCartDO::getBusinessId).collect(Collectors.toList())).build());
            });
            prescriptionDetailInfo = prescriptionRemoteService.getPrescriptionDetailInfo(mallPrescriptionReqList);
        } catch (Exception e) {
            log.error("invoke prescriptionRemoteService.getPrescriptionDeatilInfo an error occurred,param:{}", JSON.toJSONString(orderShopCartDOList), e);
            throw new ParamValiateException("获取处方信息失败!");
        }
        if (Objects.isNull(prescriptionDetailInfo)) {
            throw new ParamValiateException("获取处方信息失败!");
        }
        if (!prescriptionDetailInfo.getUniteFlag()) {
            throw new BusinessException("联合处方需一起购买");
        }
        if (CollectionUtils.isEmpty(prescriptionDetailInfo.getMallPrescriptionInfoVOList())) {
            throw new ParamValiateException("获取处方信息失败!");
        }
        for (MallPrescriptionInfoVO mallPrescriptionInfoVO : prescriptionDetailInfo.getMallPrescriptionInfoVOList()) {
            if (mallPrescriptionInfoVO.getBuyFlag()) {
                throw new BusinessException("处方已购买,请联系医生重新开方");
            }
            if (mallPrescriptionInfoVO.getInvalidFlag()) {
                throw new BusinessException("处方已作废,请联系医生重新开方");
            }
            if (mallPrescriptionInfoVO.getExpireFlag()) {
                throw new BusinessException("处方已失效,请联系医生重新开方");
            }
        }
        return prescriptionDetailInfo.getMallPrescriptionInfoVOList();
    }

    /**
     * 更新处方信息
     * <p/> 不包含健康辅助方
     * 废弃，使用com.drstrong.health.order.remote.outer.plus.PrescriptionRemotePlusService#updateRecommendStatus(java.util.Set, java.util.Set, java.lang.Integer)
     *
     * @param prescriptionIds
     * @param status
     */
    @Deprecated
    public void updatePrescription(Set<Long> prescriptionIds, Integer status) {
        log.info("PrescriptionRemotePlusService updatePrescription prescriptionIds:{}, status:{}", prescriptionIds, status);
        if (CollectionUtils.isEmpty(prescriptionIds)) {
            throw new BusinessException("处方id为空！");
        }
        try {
            prescriptionRemoteService.updatePrescription(prescriptionIds, status);
        } catch (Exception e) {
            log.error("PrescriptionRemotePlusService updatePrescription prescriptionIds:{}, status:{}", prescriptionIds, status, e);
            throw new BusinessException("更新处方信息失败!");
        }
    }

    /**
     * 更新健康辅助方信息
     * <p/> 不包含中西药处方
     * 废弃，使用com.drstrong.health.order.remote.outer.plus.PrescriptionRemotePlusService#updateRecommendStatus(java.util.Set, java.util.Set, java.lang.Integer)
     *
     * @param prescriptionIds
     * @param status
     */
    @Deprecated
    public void updateHealthPrescription(Set<Long> prescriptionIds, Integer status) {
        log.info("PrescriptionRemotePlusService updateHealthPrescription prescriptionIds:{}, status:{}", prescriptionIds, status);
        if (CollectionUtils.isEmpty(prescriptionIds)) {
            throw new BusinessException("健康辅助方id为空！");
        }
        try {
            prescriptionRemoteService.updateHealthPrescription(Lists.newArrayList(prescriptionIds), status);
        } catch (Exception e) {
            log.error("PrescriptionRemotePlusService updateHealthPrescription prescriptionIds:{}, status:{}", prescriptionIds, status, e);
            throw new BusinessException("更新健康辅助方信息失败!");
        }
    }

    /**
     * 更新处方购买状态(兼容中西药处方+健康辅助方，远程接口中会更新子处方状态和父处方状态)
     *
     * @author liuqiuyi
     * @date 2025/8/11 17:27
     */
    public void updateRecommendStatus(Set<Long> recommendIds, Set<Long> healthRecommendIds, Integer recommendStatus) {
        RecommendStateRequest recommendStateRequest = RecommendStateRequest.builder()
                .recommendIds(recommendIds)
                .healthRecommendIds(healthRecommendIds)
                .recommendStatus(recommendStatus)
                .build();
        log.info("更新处方购买状态，参数为：{}", JSON.toJSONString(recommendStateRequest));
        ResponseVO<Boolean> resultVo = prescriptionRemoteService.updateRecommendStatus(recommendStateRequest);
        if (Objects.isNull(resultVo) || ObjectUtil.notEqual(0, resultVo.getCode())) {
            throw new BusinessException("更新健康辅助方信息失败!");
        }
    }

    /**
     * 根据处方ID查询处方详情
     * <p/> 包含中西药处方、健康辅助方
     * <p/> 如果存在中药处方，需要将处方药材详情的quantity字段乘10，转换成毫克（因为处方表中一直存的都是错的。。。）
     *
     * @author liuqiuyi
     * @date 2023/8/26 13:59
     */
    public RecommendDetailVO queryRecommendDetailByIds(QueryRecommendDetailRequest queryRecommendDetailRequest) {
        log.info("根据处方ID查询处方详情，请求参数为:{}", JSONUtil.toJsonStr(queryRecommendDetailRequest));
        try {
            RecommendDetailVO recommendDetailVO = prescriptionRemoteService.queryRecommendDetailByIds(queryRecommendDetailRequest);
            if (ObjectUtil.isNull(recommendDetailVO) || CollectionUtil.isEmpty(recommendDetailVO.getPrescriptionVOList())) {
                return recommendDetailVO;
            }
            // 将中药处方中的quantity字段*10，转成毫克，之前的老代码中一直都是错的，但是recommend接口影响有点多，不敢随意更改，只能在这里*10
            for (MallPrescriptionCartVO mallPrescriptionCartVO : recommendDetailVO.getPrescriptionVOList()) {
                mallPrescriptionCartVO.getMallPrescriptionVOs().forEach(mallPrescriptionVO -> {
                    if (Objects.equals(CartProductTypeEnum.CHINESE_MEDICINE.getCode(), mallPrescriptionVO.getRecomType())) {
                        mallPrescriptionVO.getPrescriptionDetailList().forEach(mallPrescriptionDetailVO -> mallPrescriptionDetailVO.setQuantity(mallPrescriptionDetailVO.getQuantity() * 10));
                    }
                });
            }
            return recommendDetailVO;
        } catch (Exception e) {
            log.error("根据处方ID查询处方详情出现异常，请求参数为：{},异常信息为：{}", JSONUtil.toJsonStr(queryRecommendDetailRequest), e);
            throw new BusinessException("获取处方出现异常，请联系管理员");
        }
    }

    public Map<Long, MedicationRecomExtendBO> queryRecomToMap(Set<Long> recomIds) {
        return listRecomByIds(recomIds).stream().collect(toMap(MedicationRecomExtendBO::getId, dto -> dto, (v1, v2) -> v1));
    }

    public List<MedicationRecomExtendBO> listRecomByIds(Set<Long> recomIds) {
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(recomIds)) {
            return Lists.newArrayList();
        }
        log.info("invoke recommendFeignClient.listRecom() param:{}", JSONUtil.toJsonStr(recomIds));
        try {
            return prescriptionRemoteService.listRecom(recomIds);
        } catch (Exception e) {
            log.error("调用处方服务异常,请求参数为:{}", JSONUtil.toJsonStr(recomIds), e);
            throw e;
        }
    }

    /**
     * 根据处方id或者编号，查询基本信息
     *
     * @author liuqiuyi
     * @date 2023/10/25 9:36
     */
    public List<MallPrescriptionBaseInfoDTO> queryRecommendBaseInfo(QueryRecommendDetailRequest queryRecommendDetailRequest) {
        log.info("根据处方ID查询处方基础信息，请求参数为:{}", JSONUtil.toJsonStr(queryRecommendDetailRequest));
        try {
            return prescriptionRemoteService.queryRecommendBaseInfo(queryRecommendDetailRequest);
        } catch (Exception e) {
            log.error("根据处方ID查询处方基础信息出现异常，请求参数为：{},异常信息为：{}", JSONUtil.toJsonStr(queryRecommendDetailRequest), e);
            throw new BusinessException("获取处方出现异常，请联系管理员");
        }
    }
}
