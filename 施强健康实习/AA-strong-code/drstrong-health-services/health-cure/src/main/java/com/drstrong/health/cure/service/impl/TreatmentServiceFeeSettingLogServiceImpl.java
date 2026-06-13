package com.drstrong.health.cure.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.dto.ConsultPayInfoDTO;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.TreatmentServiceFeeSettingLog;
import com.drstrong.health.cure.feign.pro.ProductFeignPro;
import com.drstrong.health.cure.feign.pro.RecommendFeignPro;
import com.drstrong.health.cure.feign.pro.UserFeignPro;
import com.drstrong.health.cure.mapper.TreatmentServiceFeeSettingLogMapper;
import com.drstrong.health.cure.service.ICureConsultOrderService;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.TreatmentServiceFeeSettingLogService;
import com.drstrong.health.product.model.response.product.ConsultFeeResponse;
import com.drstrong.health.product.model.response.product.StoreSkuInfoResponse;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 诊疗服务费设置记录表 服务实现类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-12-20
 */
@Service
@Slf4j
public class TreatmentServiceFeeSettingLogServiceImpl extends ServiceImpl<TreatmentServiceFeeSettingLogMapper, TreatmentServiceFeeSettingLog> implements TreatmentServiceFeeSettingLogService {

    @Resource
    private ICureConsultOrderService cureConsultOrderService;

    @Resource
    private ICureConsultService cureConsultService;

    @Resource
    private RecommendFeignPro recommendFeignPro;

    @Resource
    private UserFeignPro userFeignPro;

    @Resource
    private ProductFeignPro productFeignPro;

    @Override
    public List<TreatmentServiceFeeSettingLogResponse> queryTreatmentServiceFeeSettingLogs(TreatmentServiceFeeSettingLogRequest request) {
       List<TreatmentServiceFeeSettingLog> resultList = baseMapper.queryTreatmentServiceFeeSettingLogs(request);
        return BeanUtil.copyToList(resultList, TreatmentServiceFeeSettingLogResponse.class);
    }

    @Override
    public TreatmentServiceFeeSettingLogResponse selectByCureId(TreatmentServiceFeeSettingLogRequest request) {
        TreatmentServiceFeeSettingLogResponse response = new TreatmentServiceFeeSettingLogResponse();
        Pair<Integer, Long> pair = getFeeStatus(request.getConsultId());
        response.setPayAmount(pair.getRight());
        response.setPayAmountYuan(BigDecimalUtil.F2Y(response.getPayAmount()));
        response.setConsultId(request.getConsultId());
        response.setFeeStatus(pair.getLeft());
        return response;
    }

    @Deprecated
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Pair<Integer, Long> getFeeStatus(Long consultId){
        Integer feeStatus;
        Long fee;

        //当问诊自带问诊费的情况（cure_consult_order） =====================================
        Map<Long, ConsultPayInfoDTO> consultPayInfoMap = cureConsultOrderService.getConsultPayInfoMap(Collections.singletonList(consultId));
        ConsultPayInfoDTO consultPayInfoDTO =  consultPayInfoMap.get(consultId);
        //存在问诊订单切金额大于0
        if (Objects.nonNull(consultPayInfoDTO)
                && Objects.nonNull(consultPayInfoDTO.getShouldPayAmount())
               && consultPayInfoDTO.getShouldPayAmount().compareTo(0) > 0){
            feeStatus = Objects.equals(consultPayInfoDTO.getPayStatus(),2)?TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_PAY:TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_SET;
            fee = Long.valueOf(consultPayInfoDTO.getShouldPayAmount());
            return Pair.of(feeStatus,fee);
        }

        //当问诊属于免费问诊时 =====================================
        TreatmentServiceFeeSettingLogRequest request = new TreatmentServiceFeeSettingLogRequest();
        request.setConsultId(consultId);
        List<TreatmentServiceFeeSettingLog> resultList =  baseMapper.queryTreatmentServiceFeeSettingLogs(request);
        //不存在设置的问诊费用则返回
        if (CollectionUtils.isEmpty(resultList)){
            feeStatus = TreatmentServiceFeeSettingLogResponse.FEE_STATUS_NO_SET;
            fee = 0L;
            return Pair.of(feeStatus,fee);
        }
        if (resultList.size() > 1){
            log.error("当前 诊疗服务费设置记录表 存在重复 ！！！consultId:{}",consultId);
        }
        fee = resultList.get(0).getPayAmount();
        List<String> recommendSnList = resultList.stream().map(TreatmentServiceFeeSettingLog::getRecommendSn).collect(Collectors.toList());
        List<MedicationRecomBO>  medicationRecomBOList = recommendFeignPro.getRecomVOBySerialNumberList(recommendSnList);
        // 存在设置的问诊费且关联的处方已经支付了
        for (MedicationRecomBO medicationRecomBO : medicationRecomBOList) {
            if (Objects.equals(medicationRecomBO.getStatus(),1)){
                feeStatus = TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_PAY ;
                return Pair.of(feeStatus,fee);
            }
        }
        feeStatus = TreatmentServiceFeeSettingLogResponse.FEE_STATUS_HAD_SET;
        return Pair.of(feeStatus,fee);
    }

    @Override
    public void batchInsert(List<TreatmentServiceFeeSettingLogAddRequest> requestList) {
        List<TreatmentServiceFeeSettingLog> entityList = BeanUtil.copyToList(requestList, TreatmentServiceFeeSettingLog.class);
        saveBatch(entityList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(TreatmentServiceFeeSettingLogAddRequest request) {
        Assert.isTrue(Objects.nonNull(request.getSettingValue()) || Objects.nonNull(request.getPayAmount()) || Objects.nonNull(request.getPayAmountYuan()), () -> new BusinessException("金额不得为空"));
        TreatmentServiceFeeSettingLog serviceFeeSettingLog = this.baseMapper.selectOne(new LambdaQueryWrapper<TreatmentServiceFeeSettingLog>()
                .eq(StrUtil.isNotBlank(request.getRecommendSn()), TreatmentServiceFeeSettingLog::getRecommendSn, request.getRecommendSn())
                .eq(StrUtil.isNotBlank(request.getParentSn()), TreatmentServiceFeeSettingLog::getParentSn, request.getParentSn())
                .eq(TreatmentServiceFeeSettingLog::getDelFlag, DelFlagEnum.NO.getValue()));
        TreatmentServiceFeeSettingLog treatmentServiceFeeSettingLog = BeanUtil.copyProperties(request, TreatmentServiceFeeSettingLog.class);
        if (Objects.nonNull(serviceFeeSettingLog)) {
            //存在则更新
            treatmentServiceFeeSettingLog.setId(serviceFeeSettingLog.getId());
        }
        DoctorVO doctorVO = getDoctorVO(request);
        ConsultFeeResponse consultFeeResponse = getConsultFeeResponse(doctorVO);
        // 填充SKU信息和最终价格,供应链四期后,所有的虚拟商品全部从 product 中获取
        StoreSkuInfoResponse storeSkuInfoResponse = consultFeeResponse.getMallOrderConsultFee();
        if (Objects.nonNull(request.getSettingValue())) {
            treatmentServiceFeeSettingLog.setPayAmount(storeSkuInfoResponse.getPrice() * request.getSettingValue());
        } else {
            treatmentServiceFeeSettingLog.setPayAmount(Objects.nonNull(request.getPayAmount()) ? request.getPayAmount() : BigDecimalUtil.Y2F(request.getPayAmountYuan()));
            treatmentServiceFeeSettingLog.setSettingValue(treatmentServiceFeeSettingLog.getPayAmount() / storeSkuInfoResponse.getPrice());
        }
        treatmentServiceFeeSettingLog.setSkuCode(storeSkuInfoResponse.getSkuCode());
        treatmentServiceFeeSettingLog.setSkuId(storeSkuInfoResponse.getId());
        treatmentServiceFeeSettingLog.setFeeType(TreatmentServiceFeeSettingLog.FEE_TYPE_TREATMENT);
        saveOrUpdate(treatmentServiceFeeSettingLog);
    }

    @Override
    @Deprecated
    public Map<Long, TreatmentServiceFeeSettingLogResponse> getByRecommendIds(List<Long> recommendIds) {
        if (CollUtil.isEmpty(recommendIds)) {
            return Maps.newHashMap();
        }

        List<TreatmentServiceFeeSettingLog> resultList = this.list(new LambdaQueryWrapper<TreatmentServiceFeeSettingLog>()
                .eq(TreatmentServiceFeeSettingLog::getDelFlag, 0)
                .in(TreatmentServiceFeeSettingLog::getRecommendId, recommendIds)
        );

        return resultList.stream().map(x -> BeanUtil.toBean(x, TreatmentServiceFeeSettingLogResponse.class)).collect(Collectors.toMap(TreatmentServiceFeeSettingLogResponse::getRecommendId, v -> v, (v1, v2) -> v1));
    }

    @Override
    public List<TreatmentServiceFeeSettingLogResponse> getByRecommendIdAndRecomType(List<TreatmentServiceFeeSettingLogRequest> request) {
        if (CollUtil.isEmpty(request)) {
            return Collections.emptyList();
        }

        // 使用LambdaQueryWrapper创建查询条件
        LambdaQueryWrapper<TreatmentServiceFeeSettingLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TreatmentServiceFeeSettingLog::getDelFlag, 0);

        // 对每个request对象进行处理，构建AND条件
        for (TreatmentServiceFeeSettingLogRequest req : request) {
            queryWrapper.or().eq(TreatmentServiceFeeSettingLog::getRecommendId, req.getRecommendId())
                    .eq(TreatmentServiceFeeSettingLog::getRecomType, req.getRecomType());
        }
        List<TreatmentServiceFeeSettingLog> serviceFeeSettingLogs = this.list(queryWrapper);
        if (CollUtil.isNotEmpty(serviceFeeSettingLogs)) {
            return BeanUtil.copyToList(serviceFeeSettingLogs, TreatmentServiceFeeSettingLogResponse.class);
        }
        return Collections.emptyList();
    }

    private ConsultFeeResponse getConsultFeeResponse(DoctorVO doctorVO) {
        // 获取对应SKU
        ConsultFeeResponse consultFeeResponse = productFeignPro.queryConsultationFeeByAgencyId(doctorVO.getAgencyId());
        Assert.isTrue(Objects.nonNull(consultFeeResponse) && (Objects.nonNull(consultFeeResponse.getSku()) || Objects.nonNull(consultFeeResponse.getMallOrderConsultFee()) ),()->new BusinessException("获取SKU失败"));
        return consultFeeResponse;
    }

    private DoctorVO getDoctorVO(TreatmentServiceFeeSettingLogAddRequest request) {
        // 获取医生信息
        Long doctorUcId = Objects.nonNull(request.getUcDoctorId())? request.getUcDoctorId(): UserUtil.getUserId();
        DoctorVO doctorVO = userFeignPro.selectByUcUserId(doctorUcId);
        Assert.isTrue(Objects.nonNull(doctorVO),()->new BusinessException("获取医生信息失败"));
        Assert.isTrue(Objects.nonNull(doctorVO.getAgencyId()),()->new BusinessException("获取医生agencyId失败"));
        return doctorVO;
    }

    @Override
    public List<TreatmentServiceFeeSettingLogResponse> getByParentSnList(List<String> parentSnList) {
        if (CollectionUtils.isEmpty(parentSnList)) {
            return Lists.newArrayList();
        }
        List<TreatmentServiceFeeSettingLog> treatmentServiceFeeSettingLogs = this.baseMapper.selectList(new LambdaQueryWrapper<TreatmentServiceFeeSettingLog>()
                .in(TreatmentServiceFeeSettingLog::getParentSn, parentSnList)
                .eq(TreatmentServiceFeeSettingLog::getFeeType, TreatmentServiceFeeSettingLog.FEE_TYPE_TREATMENT)
                .eq(TreatmentServiceFeeSettingLog::getDelFlag, DelFlagEnum.NO.getValue()));
        return BeanUtil.copyToList(treatmentServiceFeeSettingLogs, TreatmentServiceFeeSettingLogResponse.class);
    }

}
