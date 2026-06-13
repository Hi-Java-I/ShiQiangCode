
package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.bo.old.NewRefundRequestBO;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.entity.ReserveSourceRelation;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.feign.NewPayFeign;
import com.drstrong.health.cure.service.*;
import com.drstrong.health.cure.service.handler.ImMessageHandler;
import com.drstrong.health.cure.service.handler.UserHandler;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.enums.AgencyEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 初始化实现类
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-11
 */

@Service
@Slf4j
public class InitServiceImpl implements InitService {
    @Autowired
    private ICureConsultService cureConsultService;

    @Autowired
    ICureReserveOrderService cureReserveOrderService;

    @Autowired
    private UserHandler userHandler;

    @Autowired
    private ICureConsultOrderService iCureConsultOrderService;

    @Autowired
    ImServiceApi imServiceApi;

    @Value(("${ehp.domain.pay}"))
    private String gatewayDomain;

    @Autowired
    NewPayFeign newPayFeign;

    @Autowired
    ImMessageHandler messageHandler;
    @Autowired
    PatientFacade patientFacade;

    @Autowired
    RedisTemplate redisTemplate;

    @Autowired
    InitServiceImpl initServiceImpl;

    private static Set<String> refundOrderNos = new HashSet<>();

    @Autowired
    private IReserveSourceRelationService reserveSourceRelationService;

    @Override
    public CommonResponse reserveRelationInit() {
        log.info("reserveRelationInit 开始处理初始化数据");
        List<ReserveSourceRelation> selectSourceRelations = reserveSourceRelationService.list(Wrappers.<ReserveSourceRelation>emptyWrapper());
        List<Long> reserveIds = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(selectSourceRelations)) {
            reserveIds = selectSourceRelations.stream().map(ReserveSourceRelation::getReserveId).collect(Collectors.toList());
        }
        List<CureReserveOrder> reserves = cureReserveOrderService.list(Wrappers.<CureReserveOrder>lambdaQuery()
                .notIn(CollectionUtil.isNotEmpty(reserveIds), CureReserveOrder::getId, reserveIds)
                .eq(CureReserveOrder::getReserveType, 3)
                .select(CureReserveOrder::getId, CureReserveOrder::getReserveSn, CureReserveOrder::getBusinessId,
                        CureReserveOrder::getCreatedAt, CureReserveOrder::getCreatedBy, CureReserveOrder::getUpdateAt, CureReserveOrder::getUpdateBy));

        log.info("reserveRelationInit selectSourceRelations.size={}, to copy reserves.size={}", selectSourceRelations.size(), reserves.size());
        if (CollectionUtil.isNotEmpty(reserves)) {
            List<ReserveSourceRelation> reserveSourceRelations = new ArrayList<>();
            for (CureReserveOrder reserve : reserves) {
                ReserveSourceRelation reserveSourceRelation = new ReserveSourceRelation();
                reserveSourceRelation.setReserveId(reserve.getId()).setReserveSn(reserve.getReserveSn())
                        .setBusinessType(0).setBusinessId(reserve.getBusinessId().toString())
                        .setCreatedBy(reserve.getCreatedBy().toString()).setChangedBy(reserve.getUpdateBy().toString());
                reserveSourceRelations.add(reserveSourceRelation);
            }
            reserveSourceRelationService.saveBatch(reserveSourceRelations);
            log.info("reserveRelationInit 批量处理保存数据size={}", reserveSourceRelations.size());
            return CommonResponse.success(reserveSourceRelations.size());
        }
        return CommonResponse.success(0);
    }

    @Override
    public CommonResponse repairConsultInternetHospital(Long consultId, Date deadline, int limit) {
        String redisKey = "repairConsultInternetHospital";
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "1");
        redisTemplate.expire(redisKey, 10, TimeUnit.HOURS);
        if (absent == null || !absent) {
            return CommonResponse.fail("我还没处理完，你不要过来啊");
        }
        try {
            int times = 0;
            // 累计处理数
            int haveRepairCount = 0;
            long begin = System.currentTimeMillis();
            int total;

            LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                    .eq(CureConsult::getAgencyId, 0)
                    .eq(CureConsult::getOldPatientId, 0)
                    .gt(CureConsult::getPatientId, 0)
                    .le(CureConsult::getCreatedAt, deadline);
            if (consultId != null) {
                queryWrapper.eq(CureConsult::getId, consultId);
            }
            total = cureConsultService.count(queryWrapper);
            if (total == 0){
                return CommonResponse.fail("没有要处理的数据");
            }
            int totalTimes = total % limit == 0 ? total / limit : total / limit + 1;
            log.info("repairConsultInternetHospital共需要处理{}条数据，分{}次处理", total, totalTimes);

            queryWrapper.select(CureConsult::getId,CureConsult::getPatientId);
            queryWrapper.last("limit " + limit);
            for(;;){
                long thisBegin = System.currentTimeMillis();
                if (!redisTemplate.hasKey(redisKey)) {
                    // 手动控制循环结束
                    break;
                }
                if(times > totalTimes + 10){
                    // 防止死循环
                    break;
                }
                List<CureConsult> consultList = initServiceImpl.doUpdateConsult(queryWrapper);
                if (CollectionUtils.isEmpty(consultList)) {
                    break;
                }
                haveRepairCount += consultList.size();
                times++;
                log.info("repairConsultInternetHospital第{}次处理完成，本次处理{}条，累计处理{}条，还剩{}条，本次耗时{}s，累计耗时{}s", times, consultList.size(), haveRepairCount, total - haveRepairCount, (System.currentTimeMillis() - thisBegin)/1000, (System.currentTimeMillis() - begin)/1000 );
            }
            log.info("repairConsultInternetHospital处理完成，共{}条，总耗时{}s", total, (System.currentTimeMillis() - begin) / 1000);
            return CommonResponse.success(haveRepairCount);
        } finally {
            redisTemplate.delete(redisKey);
        }
    }

    /**
     * 修复数据，处理oldPatientId 和 agencyId 字段
     * @return
     */
    @Override
    public CommonResponse reserveCureRepair() {
        // 查询出所有agencyId=0  consult_source = 1 的数据
        log.info("reserveCureRepair 开始处理");
        List<CureConsult> list = cureConsultService.list(Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getAgencyId, 0)
                .eq(CureConsult::getConsultSource, 1)
                .eq(CureConsult::getOldPatientId, 0));
        if (CollectionUtil.isEmpty(list)) {
            log.info("reserveCureRepair 未查询出需要处理的数据");
            CommonResponse.success();
        }
        log.info("reserveCureRepair 查询出需要处理的数据总数量：{}， 开始循环处理", list.size());

        list.forEach(cureConsult -> {
            // 根据ucDoctorId查询agencyId
            DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(cureConsult.getDoctorId());
            Ensure.that(doctorVO).isNotNull().orThrowBusinessException("未查询到医生信息");
            cureConsult.setAgencyId(doctorVO.getAgencyId());
            cureConsult.setChangedBy(2L);

            // 根据 问诊id关联 预约记录  取第一个的patientId即可
            List<CureReserveOrder> reserveOrders = cureReserveOrderService.list(Wrappers.<CureReserveOrder>lambdaQuery()
                    .eq(CureReserveOrder::getBusinessId, cureConsult.getId()));
            if (CollectionUtil.isNotEmpty(reserveOrders)) {
                cureConsult.setOldPatientId(reserveOrders.get(0).getPatientId());
            }

            // 更新数据
            cureConsultService.updateById(cureConsult);
        });
        log.info("reserveCureRepair 已处理完成{}条数据", list.size());
        return CommonResponse.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<CureConsult> doUpdateConsult(LambdaQueryWrapper<CureConsult> queryWrapper) {
        List<CureConsult> consultList = cureConsultService.list(queryWrapper);
        if (CollectionUtils.isEmpty(consultList)) {
            return null;
        }
        Map<Long, PatientVO> patientVOMap = getPatientVOMap(consultList);
        for (CureConsult consult : consultList) {
            PatientVO patientVO = patientVOMap.get(consult.getPatientId());
            Long patientId = Optional.ofNullable(patientVO).map(PatientVO::getId).orElse(0L);
            Integer agencyId = Optional.ofNullable(patientVO).map(PatientVO::getAgencyId).orElse(2);
            consult.setOldPatientId(patientId);
            consult.setAgencyId(agencyId);
        }
        cureConsultService.updateBatchById(consultList);
        return consultList;
    }

    private Map<Long, PatientVO> getPatientVOMap(List<CureConsult> list) {
        Set<Long> ucPatientIds = list.stream().map(CureConsult::getPatientId).collect(Collectors.toSet());
        Result<List<PatientVO>> patientResult = patientFacade.selectByUcUserIdsPost(new ArrayList<>(ucPatientIds));
        List<PatientVO> patientVOList = Optional.ofNullable(patientResult).map(Result::getData).orElse(new ArrayList<>());
        return patientVOList.stream()
                .collect(Collectors.toMap(PatientVO::getUcUserId, Function.identity(), (v1, v2) -> AgencyEnum.isTongLu(v1.getAgencyId()) ? v1 : v2));
    }

    @Override
    public CommonResponse repairConsultData(Long consultId) {
        Date date = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000 - 1000 * 60);
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getConsultStatus, 1)
                .gt(CureConsult::getPatientId, 0L)
                .lt(CureConsult::getStartTime, date)
                .select(CureConsult::getId, CureConsult::getGroupId, CureConsult::getStartTime, CureConsult::getFree, CureConsult::getDoctorId);
        if (consultId != null) {
            queryWrapper.eq(CureConsult::getId, consultId);
        }

        // 查询异常问诊中的数据 1 问诊中 2 groupIdId != -666   3 当前时间-开始问诊时间 > 24.1小时
        List<CureConsult> list = cureConsultService.list(queryWrapper);
        log.info("repairConsultData需要处理得数据一共{}个", list.size());
        for (CureConsult consult : list) {

            // 更新问诊状态为【已结束】和问诊结束时间为开始时间+24小时
            handleCureConsult(consult);

            // 付费问诊，考虑处理退费问题
            try {
                handleRefundCharge(consult);
            } catch (Exception e) {
                log.error("repairConsultData退费异常",e);
            }
            try {
                // 发送问诊结束系统消息 根据groupId 查询最新的问诊记录，如果是当前问诊 则发送问诊结束消息 否则不发
                // handleSendMsg(consult);
            } catch (Exception e) {
                log.error("repairConsultData发送问诊结束系统消息", e);
            }
        }
        log.info("repairConsultData待退费refundOrderNos.size={}, refundOrderNos={}", refundOrderNos.size(), refundOrderNos);

        return CommonResponse.success("修复完毕");
    }

    @Override
    public CommonResponse refundConsultData(String orderNos) {
        if (!StringUtils.isEmpty(orderNos)) {
            String[] split = orderNos.split(",");
            List<String> orderNoList = Arrays.asList(split);
            for (String orderNo : orderNoList) {
                LambdaQueryWrapper<CureConsultOrder> eq = Wrappers.<CureConsultOrder>lambdaQuery().eq(CureConsultOrder::getOrderNo, orderNo);
                List<CureConsultOrder> list = iCureConsultOrderService.list(eq);
                if (!CollectionUtils.isEmpty(list)) {
                    CureConsultOrder consultOrder = list.get(0);
                    Integer refundFee = consultOrder.getShouldPayAmount() - consultOrder.getDiscountAmount();
                    try {
                        log.info("refundConsultData开始退费，orderNo=[{}] fee=[{}]", orderNo ,refundFee);
                        if (refundFee == 0) {
                            continue;
                        }
                        NewRefundRequestBO build = NewRefundRequestBO.builder()
                                .refundFee(refundFee)
                                .orderSn(orderNo)
                                .totalFee(refundFee)
                                .notifyBusinessWay(gatewayDomain + BusinessConstant.REFUND_PAY_CALLBACK)
                                .notifyType(2)
                                .build();
                        log.info("repairConsultData调用支付服务退费接口，参数：[{}]", build);
                        Result<Void> refundResponseVO = newPayFeign.refund(build);
                        log.info("repairConsultData调用支付服务退费接口，返回值：[{}]", refundResponseVO);
                        if (refundResponseVO != null && !refundResponseVO.isSuccess()) {
                            log.error("repairConsultData调用支付服务退费接口失败，CommonResponse:[{}]", refundResponseVO);
                        }else {
                            log.info("refundConsultData退费成功，orderNo=[{}] fee=[{}]", orderNo ,refundFee);
                        }
                    } catch (Exception e) {
                        log.error("repairConsultData退费异常23333", e);
                    }
                }

            }
        }
        return CommonResponse.success("成功");
    }



    private void handleCureConsult(CureConsult consult) {
        Date endTime = new Date(consult.getStartTime().getTime() + 24 * 60 * 60 * 1000);
        cureConsultService.update(Wrappers.<CureConsult>lambdaUpdate()
                .eq(CureConsult::getId, consult.getId())
                .set(CureConsult::getConsultStatus, 2)
                .set(CureConsult::getEndTime, endTime)
                .set(CureConsult::getChangedBy, 44420220120L));
    }

    private void handleRefundCharge(CureConsult consult) {
        if (consult.getFree() == 1) {
            Long startTime = consult.getStartTime().getTime();
            Long endTime = consult.getStartTime().getTime() + 24 * 60 * 60 * 1000;
            String groupId = consult.getGroupId();
            Long consultId = consult.getId();
            Boolean hasReply = true;
            //查询当前问诊，医生是否有给患者发送消息，一个群组只能有一个正在问诊的的数据
            log.info("repairConsultData调用im服务，查看医生是否响应患者，参数：groupId:[{}],consultStartTime:[{}]", groupId, consult.getStartTime());
            CommonResponse<Boolean> commonResponse = imServiceApi.doctorIsSendMsgWithTime(groupId, startTime, endTime);
            log.info("repairConsultData调用im服务，查看医生是否响应患者，返回值：[{}]", commonResponse);
            if (commonResponse.isSuccess()) {
                hasReply = commonResponse.getData();
            }else {
                log.error("repairConsultData调用im服务，查看医生是否响应患者失败");
            }
            if (Boolean.FALSE.equals(hasReply)) {
                List<CureConsultOrder> list = iCureConsultOrderService.list(Wrappers.<CureConsultOrder>lambdaQuery()
                        .eq(CureConsultOrder::getConsultId, consultId)
                        .eq(CureConsultOrder::getOrderType, 0)
                        .select(CureConsultOrder::getOrderNo, CureConsultOrder::getShouldPayAmount, CureConsultOrder::getDiscountAmount));
                if (!CollectionUtils.isEmpty(list)) {
                    CureConsultOrder consultOrder = list.get(0);
                    if (consultOrder != null) {
                        Integer orderPayFee = consultOrder.getShouldPayAmount() - consultOrder.getDiscountAmount();
                        try {
                            String orderNo = consultOrder.getOrderNo();
                            refund(orderNo, orderPayFee);
                        } catch (Exception e) {
                            log.error("repairConsultData退费异常2", e);
                        }
                    }
                }
            }
        }
    }

    private void refund(String orderNo, Integer refundFee) {
        log.info("repairConsultData退款金额refundFee：[{}]", refundFee);
        if (refundFee == null || refundFee == 0) {
            log.error("repairConsultData退费金额为空或0");
            return;
        }
        log.info("repairConsultData开始退费，添加到set待处理");
        refundOrderNos.add(orderNo);
    }

}

