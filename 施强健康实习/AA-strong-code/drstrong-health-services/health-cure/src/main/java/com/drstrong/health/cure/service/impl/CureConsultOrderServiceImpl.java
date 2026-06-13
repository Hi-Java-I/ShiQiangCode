package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.IPUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.bo.old.UnifiedOrderRequestBO;
import com.drstrong.health.cure.bo.old.UnifiedOrderResultBO;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.constants.old.BusiConstant;
import com.drstrong.health.cure.dto.ConsultOrderQueryDTO;
import com.drstrong.health.cure.dto.ConsultPayInfoDTO;
import com.drstrong.health.cure.dto.CureConsultOrderDTO;
import com.drstrong.health.cure.dto.OrderPayInfoDTO;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.entity.CureConsultOrderRelation;
import com.drstrong.health.cure.entity.ServicePayInfo;
import com.drstrong.health.cure.enums.ConsultSourceEnum;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.enums.CreatorTypeEnum;
import com.drstrong.health.cure.feign.NewPayFeign;
import com.drstrong.health.cure.feign.PatientFeign;
import com.drstrong.health.cure.feign.PayFeign;
import com.drstrong.health.cure.mapper.CureConsultOrderMapper;
import com.drstrong.health.cure.service.ICureConsultOrderRelationService;
import com.drstrong.health.cure.service.ICureConsultOrderService;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.IServicePayInfoService;
import com.drstrong.health.cure.util.PatientUtil;
import com.drstrong.health.cure.util.PayUtil;
import com.drstrong.health.cure.vo.OrderPayInfoVO;
import com.drstrong.health.cure.vo.consult.ConsultOrderListVO;
import com.drstrong.health.cure.vo.consult.ConsultOrderShareVO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.uaa.api.SessionFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.enums.AgencyEnum;
import com.drstrong.health.user.vo.BusinessUserVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 问诊订单 服务实现类
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
@Service
@Slf4j
public class CureConsultOrderServiceImpl extends ServiceImpl<CureConsultOrderMapper, CureConsultOrder> implements ICureConsultOrderService {

    @Autowired
    PayFeign payFeign;

    @Autowired
    NewPayFeign newPayFeign;

    @Autowired
    ICureConsultService consultService;

    @Autowired
    PatientFacade patientFacade;

    @Autowired
    DoctorFacade doctorFacade;

    @Value(("${ehp.domain.pay}"))
    private String gatewayDomain;

    @Autowired
    CureConsultOrderMapper cureConsultOrderMapper;

    @Autowired
    UcUserFacade ucUserFacade;

    @Autowired
    SessionFacade sessionFacade;

    @Autowired
    PatientFeign patientFeign;

    @Value("${useNingBoPay}")
    Boolean useNewPay;

    @Autowired
    private IServicePayInfoService iServicePayInfoService;

    @Autowired
    private ICureConsultOrderRelationService cureConsultOrderRelationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<UnifiedOrderResultBO> createConsultOrderAndPay(CureConsultOrderDTO cureConsultOrderDTO, HttpServletRequest request) {
        //先支付后绑定情况
        if (cureConsultOrderDTO.getConsultId() == 0 && Objects.nonNull(cureConsultOrderDTO.getConsultOrderRelationId())){
            return callBackBindPay(cureConsultOrderDTO, request);
        }
        Long consultId = cureConsultOrderDTO.getConsultId();

        CureConsult consult = consultService.getOne(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getId, consultId));
        if (consult == null) {
            return CommonResponse.fail("问诊不存在");
        }
        if (consult.getConsultStatus() == BusinessConstant.ConsultStatus.AUTO_CANCELED ||
                consult.getConsultStatus() == BusinessConstant.ConsultStatus.DOCTOR_CANCELED) {
            return CommonResponse.fail("订单已取消，无法支付");
        }
        Wrapper<CureConsultOrder> queryWrapper = Wrappers.<CureConsultOrder>lambdaQuery()
                .eq(CureConsultOrder::getConsultId, consultId)
                .eq(CureConsultOrder::getOrderType, 0)
                .orderByDesc(CureConsultOrder::getId)
                .last("limit 1");
        CureConsultOrder consultOrder = cureConsultOrderMapper.selectOne(queryWrapper);

        String orderNo = "";
        Integer price = consult.getPrice();
        if (consultOrder != null) {
            Integer payStatus = consultOrder.getPayStatus();
            if (payStatus == BusinessConstant.PayStatus.SUCCEED) {
                return CommonResponse.fail("订单已付款，无法支付");
            }
            if (payStatus == BusinessConstant.PayStatus.CANCELED) {
                return CommonResponse.fail("订单已取消，无法支付");
            }
            price = consultOrder.getShouldPayAmount() - consultOrder.getDiscountAmount();
            orderNo = consultOrder.getOrderNo();
        } else {
            CureConsultOrder newConsultOrder = new CureConsultOrder();
            newConsultOrder.setConsultId(consultId);
            newConsultOrder.setPayStatus(BusinessConstant.PayStatus.TO_BE_PAID);
            ResponseVO<Map<String, String>> orderSnResponseVO = payFeign.getOrderSn(BusiConstant.MESSAGE_CONSULT_ORDERSN);
            if (orderSnResponseVO.getCode() != 0) {
                throw new BusinessException("生成订单号失败");
            }
            orderNo = orderSnResponseVO.getData().get(0).get("orderSn");
            newConsultOrder.setOrderNo(orderNo);

            newConsultOrder.setShouldPayAmount(price);
            newConsultOrder.setCreatedBy(consult.getPatientId());
            newConsultOrder.setChangedBy(consult.getPatientId());
            this.save(newConsultOrder);
        }

        // 获取患者openId
        Result<String> openIdResult = sessionFacade.getSessionValue(AccountTypeEnum.PATIENT.getValue(),
                SessionConstants.CURRENT_OPEN_ID,
                request.getHeader(GlobalConstant.TOKEN_HEADER));
        if (!openIdResult.isSuccess() || StringUtils.isBlank(openIdResult.getData())) {
            throw new BusinessException("获取患者openId失败");
        }
        String appOpenId = openIdResult.getData();

        // 获取问诊的互联网医院属性
        Integer agencyId = consult.getAgencyId();

        String ip = IPUtil.getIp(request);
        Integer origin = Integer.valueOf(request.getHeader(GlobalConstant.ORIGIN_HEADER));
        UnifiedOrderRequestBO build = UnifiedOrderRequestBO.builder()
                // 订单号
                .orderSn(orderNo)
                // 商品名称
                .body(orderNo)
                .userId(consult.getPatientId())
                // 用户OPEN id
                .openId(appOpenId)
                // 用户ip
                .ip(ip)
                // 订单金额
                .totalFee(price)
                // 订单来源
                .origin(origin)
                //小程序支付写死，后续app上线需要判断是从哪里调用的
                .originType(Objects.isNull(cureConsultOrderDTO.getOriginType()) ? UnifiedOrderRequestBO.ORIGIN_TYPE_MINI_PROGRAM : cureConsultOrderDTO.getOriginType())
                // 业务通知地址
                .notifyBusinessUrl(gatewayDomain + BusinessConstant.CONSULT_PAY_CALLBACK)
                // 订单类型
                .orderType(BusiConstant.MESSAGE_CONSULT_ORDERSN)
                //桐庐还是海南
                .agencyId(agencyId)
                .build();
        log.info("createConsultOrderAndPay：患者调用预支付，consultId：[{}]，支付参数：[{}]", consultId, build);
        if (Boolean.TRUE.equals(useNewPay)) {
            return CommonResponse.success(PayUtil.newPay(build, newPayFeign));
        } else {
            return CommonResponse.success(PayUtil.oldPay(build, payFeign));
        }
    }

    @Override
    public PageResult<ConsultOrderListVO> listConsultOrder(Integer current, Integer size, ConsultOrderQueryDTO queryDTO) {
        log.info("cms查询问诊订单，参数：[{}]", queryDTO);

        // 处理时间参数
        handleTimeParams(queryDTO);

        Page<CureConsult> page = new Page<>(current, size);
        IPage<ConsultOrderListVO> iPage = cureConsultOrderMapper.listConsultOrder(page, queryDTO);
        List<ConsultOrderListVO> records = iPage.getRecords();

        // 如果多个患者信息，默认取桐庐
        Map<String, ConsultOrderListVO> collect = records.stream().collect(Collectors.toMap(item -> item.getConsultId() + "_" + item.getUserId(),
                t -> t,
                (v1, v2) -> AgencyEnum.isTongLu(v1.getAgencyId()) ? v1 : v2
        ));

        List<ConsultOrderListVO> results = collect.values().stream().map(x -> {
            ConsultOrderListVO vo = new ConsultOrderListVO();
            BeanUtils.copyProperties(x, vo);
            //自动取消和医生手动取消映射成已取消
            if (vo.getOrderStatus() == BusinessConstant.ConsultStatus.AUTO_CANCELED || vo.getOrderStatus() == BusinessConstant.ConsultStatus.DOCTOR_CANCELED) {
                vo.setOrderStatus(5);
            }
            if (AgencyEnum.isTongLu(vo.getAgencyId())){
                vo.setNetHospitalName("桐庐施强互联网医院");
            }else {
                vo.setNetHospitalName("海南施强互联网医院");
            }
            vo.setConsultSourceString(ConsultSourceEnum.getStatusById(vo.getConsultSource()).getName());
            vo.setCreatorTypeString(CreatorTypeEnum.getStatusById(vo.getCreatorType()).getName());
            BigDecimal shouldPayAmount = vo.getShouldPayAmount();
            if (shouldPayAmount != null) {
                vo.setShouldPayAmount(shouldPayAmount.divide(new BigDecimal(100),2, BigDecimal.ROUND_HALF_UP));
            }
            BigDecimal discountAmount = vo.getDiscountAmount();
            if (discountAmount != null) {
                vo.setDiscountAmount(discountAmount.divide(new BigDecimal(100),2, BigDecimal.ROUND_HALF_UP));
            }
            return vo;
        }).collect(Collectors.toList());

        PageResult<ConsultOrderListVO> pageResult = new PageResult<>(results, (int) iPage.getTotal(), size, current);
        return pageResult;
    }

    private void handleTimeParams(ConsultOrderQueryDTO queryDTO) {
        String defaultBeginTime = "2019-01-01 00:00:00";
        String defaultEndTime = "2099-01-01 00:00:00";
        String  beginTimeSuffix = " 00:00:00";
        String endTimeSuffix = " 23:59:59";
        String createdStartTime = queryDTO.getCreatedStartTime();
        String createdEndTime = queryDTO.getCreatedEndTime();
        String payStartTime = queryDTO.getPayStartTime();
        String payEndTime = queryDTO.getPayEndTime();

        if (!StringUtils.isBlank(createdStartTime)) {
            queryDTO.setCreatedStartTime(createdStartTime + beginTimeSuffix);
        }else {
            queryDTO.setCreatedStartTime(defaultBeginTime);
        }
        if (!StringUtils.isBlank(createdEndTime)) {
            queryDTO.setCreatedEndTime(createdEndTime + endTimeSuffix);
        }else {
            queryDTO.setCreatedEndTime(defaultEndTime);
        }
        if (!StringUtils.isBlank(payStartTime)) {
            queryDTO.setPayStartTime(payStartTime + beginTimeSuffix);
        }else {
            queryDTO.setPayStartTime(defaultBeginTime);
        }
        if (!StringUtils.isBlank(payEndTime)) {
            queryDTO.setPayEndTime(payEndTime + endTimeSuffix);
        }else {
            queryDTO.setPayEndTime(defaultEndTime);
        }

        if (!StringUtils.isBlank(createdStartTime) || !StringUtils.isBlank(createdEndTime)) {
            queryDTO.setCreateTimeNotNUllFlag("yes");
        }
        if (!StringUtils.isBlank(payStartTime) || !StringUtils.isBlank(payEndTime)) {
            queryDTO.setPayTimeNotNUllFlag("yes");
        }
    }

    @Override
    public CommonResponse<ConsultOrderShareVO> createConsultOrderAndShare(CureConsultOrderDTO cureConsultOrderDTO) {
        if (Objects.equals(cureConsultOrderDTO.getConsultId(), CureConsultOrderDTO.DEFAULT_ID) && Objects.nonNull(cureConsultOrderDTO.getConsultOrderRelationId())){
            //构建问诊分享页详情
            return buildShareVO(cureConsultOrderDTO);
        }

        Long consultId = cureConsultOrderDTO.getConsultId();
        //查询问诊
        CureConsult consult = consultService.getOne(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getId, consultId));
        if (consult == null) {
            return CommonResponse.fail("问诊不存在");
        }
        CureConsultOrder newConsultOrder = getCureConsultOrder(consult, consultId);
        OrderPayInfoVO build = null;
        if (newConsultOrder.getPayStatus() == 1){
            OrderPayInfoDTO orderPayInfoDTO ;
            if (Boolean.TRUE.equals(useNewPay)) {
                orderPayInfoDTO= newPayFeign.getOrderPayInfo(newConsultOrder.getOrderNo()).getData();
                log.info("get orderPayInfoDTO from payment success, orderSn is :{}, orderPayInfoDTO is :{}", newConsultOrder.getOrderNo(), orderPayInfoDTO);
            }else {
                orderPayInfoDTO = payFeign.getOrderPayInfo(newConsultOrder.getOrderNo()).getData().get(0);
            }
            Long payerUserId = orderPayInfoDTO.getPayByUserId();
            Date payTime = orderPayInfoDTO.getPayTime();
            //调用用户中心接口获取用户信息
            String payerName;
            if (payerUserId != 0){
                //调用用户中心接口获取用户信息
                List<SimplePatientVO> data = ucUserFacade.ucId2Patient(payerUserId).getData();
                log.info("调用用户中心根据UCID获取patientId  result:{}", data);
                SimplePatientVO patientVO = PatientUtil.getLatestPatient(data);
                String nickName = StringUtils.isBlank(patientVO.getPatientNickName()) ? DesensitizedUtil.mobilePhone(patientVO.getMobile()) : patientVO.getPatientNickName();
                payerName = StringUtils.isBlank(patientVO.getPatientName()) ? nickName : patientVO.getPatientName();
            }else {
                payerName = "您的好友";
            }
            build = OrderPayInfoVO.builder()
                    .payBy(payerName)
                    .payTime(payTime)
                    .payWay(orderPayInfoDTO.getPayWay())
                    .build();
        }
        Long createdBy = newConsultOrder.getCreatedBy();
        Result<BusinessUserVO> businessUserVOResult = ucUserFacade.ucId2User(UcUserIdDTO.builder().ucPatientId(createdBy).build());
        log.info("ucUserFacade ucId2User success, result:{}", businessUserVOResult);
        SimplePatientVO patientVO = businessUserVOResult.getData().getPatientVOS().get(0);
        log.info("get user success, result:{}", patientVO);
        String nickName = StringUtils.isBlank(patientVO.getPatientNickName()) ? DesensitizedUtil.mobilePhone(patientVO.getMobile()) : patientVO.getPatientNickName();
        String patientName = StringUtils.isBlank(patientVO.getPatientName()) ? nickName : patientVO.getPatientName();
        ResponseVO<String> headUrlData = patientFeign.getHeadUrl(createdBy);
        log.info("get user head url success, result:{}", headUrlData);
        String headUrl = headUrlData.getData().get(0);
        long createTime = newConsultOrder.getCreatedAt() == null?System.currentTimeMillis():newConsultOrder.getCreatedAt().getTime();
        String consultTypeStr = ConsultTypeEnum.getNewDescByValue(consult.getConsultType());
        return CommonResponse.success(ConsultOrderShareVO.builder()
                .createdBy(patientName)
                .ucPatientId(createdBy)
                .headUrl(headUrl)
                .consultType(consultTypeStr)
                .timeLeft(((createTime + 60 * 60 * 1000) - System.currentTimeMillis())/ 1000)
                .orderNo(newConsultOrder.getOrderNo())
                .payStatus(newConsultOrder.getPayStatus())
                .createdAt(newConsultOrder.getCreatedAt() == null?new Date(System.currentTimeMillis()):newConsultOrder.getCreatedAt())
                .shouldPayAmount(newConsultOrder.getShouldPayAmount())
                .orderPayInfoVO(build)
                .build());
    }


    private CommonResponse<ConsultOrderShareVO> buildShareVO(CureConsultOrderDTO cureConsultOrderDTO){
        //查询临时表
        CureConsultOrderRelation consult = cureConsultOrderRelationService.getOne(Wrappers.<CureConsultOrderRelation>lambdaQuery().eq(CureConsultOrderRelation::getId, cureConsultOrderDTO.getConsultOrderRelationId()));
        if (Objects.isNull(consult)){
            log.error("未查询到临时表信息，param：{}", cureConsultOrderDTO);
            return CommonResponse.fail("问诊不存在");
        }
        OrderPayInfoVO build = null;
        if (consult.getPayStatus() == 1){
            OrderPayInfoDTO orderPayInfoDTO ;
            if (Boolean.TRUE.equals(useNewPay)) {
                orderPayInfoDTO= newPayFeign.getOrderPayInfo(consult.getOrderNo()).getData();
                log.info("get orderPayInfoDTO from payment success, orderSn is :{}, orderPayInfoDTO is :{}", consult.getOrderNo(), orderPayInfoDTO);
            }else {
                orderPayInfoDTO = payFeign.getOrderPayInfo(consult.getOrderNo()).getData().get(0);
            }
            Long payerUserId = orderPayInfoDTO.getPayByUserId();
            Date payTime = orderPayInfoDTO.getPayTime();
            //调用用户中心接口获取用户信息
            String payerName;
            if (payerUserId != 0){
                //调用用户中心接口获取用户信息
                List<SimplePatientVO> data = ucUserFacade.ucId2Patient(payerUserId).getData();
                log.info("调用用户中心根据UCID获取patientId  result:{}", data);
                SimplePatientVO patientVO = PatientUtil.getLatestPatient(data);
                String nickName = StringUtils.isBlank(patientVO.getPatientNickName()) ? DesensitizedUtil.mobilePhone(patientVO.getMobile()) : patientVO.getPatientNickName();
                payerName = StringUtils.isBlank(patientVO.getPatientName()) ? nickName : patientVO.getPatientName();
            }else {
                payerName = "您的好友";
            }
            build = OrderPayInfoVO.builder()
                    .payBy(payerName)
                    .payTime(payTime)
                    .payWay(orderPayInfoDTO.getPayWay())
                    .build();
        }
        Long createdBy = consult.getCreatedBy();
        Result<BusinessUserVO> businessUserVOResult = ucUserFacade.ucId2User(UcUserIdDTO.builder().ucPatientId(createdBy).build());
        log.info("ucUserFacade ucId2User success, result:{}", businessUserVOResult);
        SimplePatientVO patientVO = businessUserVOResult.getData().getPatientVOS().get(0);
        log.info("get user success, result:{}", patientVO);
        String nickName = StringUtils.isBlank(patientVO.getPatientNickName()) ? DesensitizedUtil.mobilePhone(patientVO.getMobile()) : patientVO.getPatientNickName();
        String patientName = StringUtils.isBlank(patientVO.getPatientName()) ? nickName : patientVO.getPatientName();
        ResponseVO<String> headUrlData = patientFeign.getHeadUrl(createdBy);
        log.info("get user head url success, result:{}", headUrlData);
        String headUrl = headUrlData.getData().get(0);
        long createTime = consult.getCreatedAt() == null?System.currentTimeMillis():consult.getCreatedAt().getTime();

        Integer payStatus = consult.getPayStatus();
        if (payStatus != BusinessConstant.PayStatus.SUCCEED){
            if ((createTime + 60 * 60 * 1000) - System.currentTimeMillis() < 0){
                //特殊处理，未支付且超时的，前端定义5为失效
                payStatus = 5;
            }
        }
        return CommonResponse.success(ConsultOrderShareVO.builder()
                .createdBy(patientName)
                .ucPatientId(createdBy)
                .headUrl(headUrl)
                .consultType(ConsultTypeEnum.IMAGE_TEXT.getNewDesc())
                .timeLeft(((createTime + 60 * 60 * 1000) - System.currentTimeMillis())/ 1000)
                .orderNo(consult.getOrderNo())
                .payStatus(payStatus)
                .createdAt(consult.getCreatedAt() == null?new Date(System.currentTimeMillis()):consult.getCreatedAt())
                .shouldPayAmount(consult.getShouldPayAmount())
                .orderPayInfoVO(build)
                .build());
    }



    @Override
    public CommonResponse<Object> pay(CureConsultOrderDTO cureConsultOrderDTO, HttpServletRequest request) {
        if (cureConsultOrderDTO.getConsultId() == 0 && Objects.nonNull(cureConsultOrderDTO.getConsultOrderRelationId())){
            return callBackBindPay(cureConsultOrderDTO, request);
        }

        Long consultId = cureConsultOrderDTO.getConsultId();
        //查询问诊
        CureConsult consult = consultService.getOne(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getId, consultId));
        CureConsultOrder consultOrder = getCureConsultOrder(consult, consultId);
        switch (consult.getConsultStatus()){
                //问诊中
            case BusinessConstant.ConsultStatus.CONSULTING:
                //待接诊
            case BusinessConstant.ConsultStatus.TO_BE_ACCEPTED:
                //已结束
            case BusinessConstant.ConsultStatus.FINISHED:
            case BusinessConstant.ConsultStatus.DOCTOR_FINISHED:
            case BusinessConstant.ConsultStatus.DOCTOR_REJECT_FINISHED:
            case BusinessConstant.ConsultStatus.DOCTOR_ACCEPT_TIMEOUT_FINISHED:
                return new CommonResponse<>(Integer.parseInt(ResultStatus.ERROR.getCode()), "订单已支付/已退款,无法支付");
                //自动取消
            case BusinessConstant.ConsultStatus.AUTO_CANCELED:
                //主动取消
            case BusinessConstant.ConsultStatus.DOCTOR_CANCELED:
                return new CommonResponse<>(Integer.parseInt(ResultStatus.ERROR.getCode()), "订单已取消,无法支付");
            //待支付
            case BusinessConstant.ConsultStatus.TO_BE_CONSULTED:
            default:
        }
        Integer price = consultOrder.getShouldPayAmount() - consultOrder.getDiscountAmount();
        String orderNo = consultOrder.getOrderNo();
        // 获取患者openId
        // fixme 暂时写死小程序,后续需要统一origin来选择传参
        Long patientId = consult.getPatientId();
        // 获取患者openId
        Result<String> openIdResult = sessionFacade.getSessionValue(AccountTypeEnum.PATIENT.getValue(),
                SessionConstants.CURRENT_OPEN_ID,
                request.getHeader(GlobalConstant.TOKEN_HEADER));
        if (!openIdResult.isSuccess() || StringUtils.isBlank(openIdResult.getData())) {
            throw new BusinessException("获取患者openId失败");
        }
        String appOpenId = openIdResult.getData();
        Long userId = UserUtil.getUserId();
        log.info("获取到的支付者信息：openId：{}， userId：{}", appOpenId, userId);

        // 获取问诊的互联网医院属性
        Integer agencyId = consult.getAgencyId();

        String ip = IPUtil.getIp(request);
        Integer origin = Integer.valueOf(request.getHeader(GlobalConstant.ORIGIN_HEADER));
        UnifiedOrderRequestBO build = UnifiedOrderRequestBO.builder()
                // 订单号
                .orderSn(orderNo)
                //支付者用户中心id
                .userId(userId)
                // 商品名称
                .body(orderNo)
                // 用户OPEN id
                .openId(appOpenId)
                // 用户ip
                .ip(ip)
                // 订单金额
                .totalFee(price)
                // 订单来源
                .origin(origin)
                //小程序支付写死，后续app上线需要判断是从哪里调用的 fixme
                .originType(UnifiedOrderRequestBO.ORIGIN_TYPE_MINI_PROGRAM)
                // 业务通知地址
                .notifyBusinessUrl(gatewayDomain + BusinessConstant.CONSULT_PAY_CALLBACK)
                // 订单类型
                .orderType(BusiConstant.MESSAGE_CONSULT_ORDERSN)
                //桐庐还是海南
                .agencyId(agencyId)
                .build();
        log.info("createConsultOrderAndPay：患者调用预支付，consultId：[{}]，支付参数：[{}]", consultId, build);
        if (Boolean.TRUE.equals(useNewPay)) {
            return CommonResponse.success(PayUtil.newPay(build, newPayFeign));
        } else {
            return CommonResponse.success(PayUtil.oldPay(build, payFeign));
        }
    }


    /**
     * 先支付后绑定情况返回支付信息
     * @param cureConsultOrderDTO
     * @param request
     * @return
     */
    private CommonResponse callBackBindPay(CureConsultOrderDTO cureConsultOrderDTO, HttpServletRequest request){
        CureConsultOrderRelation consult = cureConsultOrderRelationService.getOne(Wrappers.<CureConsultOrderRelation>lambdaQuery().eq(CureConsultOrderRelation::getId, cureConsultOrderDTO.getConsultOrderRelationId()));
        if (Objects.isNull(consult)){
            log.error("未查询到临时表信息，param：{}", cureConsultOrderDTO);
            return new CommonResponse<>(Integer.parseInt(ResultStatus.ERROR.getCode()), "订单已支付/已退款,无法支付");
        }
        if (Objects.equals(consult.getPayStatus(), BusinessConstant.PayStatus.SUCCEED)){
            log.error("订单已支付！param：{}", cureConsultOrderDTO);
            return new CommonResponse<>(Integer.parseInt(ResultStatus.ERROR.getCode()), "订单已支付/已退款,无法支付");
        }

        //校验医患绑定
        PatientPersonalDoctorDTO patientPersonalDoctorDTO = patientFacade.selectDoctorAndPatientRelation(consult.getPatientId(), consult.getDoctorId());
        if (Objects.nonNull(patientPersonalDoctorDTO)){
            log.error("先支付后绑定时已存在医患关系！param：{}", cureConsultOrderDTO);
            return new CommonResponse<>(Integer.parseInt(ResultStatus.ERROR.getCode()), "订单已支付/已退款,无法支付");
        }

        Integer price = consult.getShouldPayAmount() - consult.getDiscountAmount();
        String orderNo = consult.getOrderNo();
        // 获取患者openId
        Result<String> openIdResult = sessionFacade.getSessionValue(AccountTypeEnum.PATIENT.getValue(),
                SessionConstants.CURRENT_OPEN_ID,
                request.getHeader(GlobalConstant.TOKEN_HEADER));
        if (!openIdResult.isSuccess() || StringUtils.isBlank(openIdResult.getData())) {
            throw new BusinessException("获取患者openId失败");
        }
        String appOpenId = openIdResult.getData();
        Long userId = UserUtil.getUserId();
        log.info("获取到的支付者信息：openId：{}， userId：{}", appOpenId, userId);

        // 获取问诊的互联网医院属性
        Integer agencyId = consult.getAgencyId();

        String ip = IPUtil.getIp(request);
        Integer origin = Integer.valueOf(request.getHeader(GlobalConstant.ORIGIN_HEADER));
        UnifiedOrderRequestBO build = UnifiedOrderRequestBO.builder()
                // 订单号
                .orderSn(orderNo)
                //支付者用户中心id
                .userId(userId)
                // 商品名称
                .body(orderNo)
                // 用户OPEN id
                .openId(appOpenId)
                // 用户ip
                .ip(ip)
                // 订单金额
                .totalFee(price)
                // 订单来源
                .origin(origin)
                //小程序支付写死，后续app上线需要判断是从哪里调用的
                .originType(Objects.isNull(cureConsultOrderDTO.getOriginType()) ?
                        UnifiedOrderRequestBO.ORIGIN_TYPE_MINI_PROGRAM : cureConsultOrderDTO.getOriginType())
                // 业务通知地址
                .notifyBusinessUrl(gatewayDomain + BusinessConstant.CONSULT_PAY_CALLBACK_BIND)
                // 订单类型
                .orderType(BusiConstant.MESSAGE_CONSULT_ORDERSN)
                //桐庐还是海南
                .agencyId(agencyId)
                .build();
        log.info("createConsultOrderAndPay：患者调用预支付，cureConsultOrderRelationId：[{}]，支付参数：[{}]", cureConsultOrderDTO.getConsultOrderRelationId(), build);
        if (Boolean.TRUE.equals(useNewPay)) {
            return CommonResponse.success(PayUtil.newPay(build, newPayFeign));
        } else {
            return CommonResponse.success(PayUtil.oldPay(build, payFeign));
        }
    }

    private CureConsultOrder getCureConsultOrder(CureConsult consult, Long consultId){
        Wrapper<CureConsultOrder> queryWrapper = Wrappers.<CureConsultOrder>lambdaQuery()
                .eq(CureConsultOrder::getConsultId, consultId)
                .eq(CureConsultOrder::getOrderType, 0)
                .orderByDesc(CureConsultOrder::getId)
                .last("limit 1");
        CureConsultOrder consultOrder = cureConsultOrderMapper.selectOne(queryWrapper);
        if (consultOrder != null){
            log.info("get old consult order success");
            return consultOrder;
        }
        CureConsultOrder newConsultOrder = new CureConsultOrder();
        newConsultOrder.setConsultId(consultId);
        newConsultOrder.setPayStatus(BusinessConstant.PayStatus.TO_BE_PAID);
        ResponseVO<Map<String, String>> orderSnResponseVO = payFeign.getOrderSn(BusiConstant.MESSAGE_CONSULT_ORDERSN);
        if (orderSnResponseVO.getCode() != 0) {
            throw new BusinessException("生成订单号失败");
        }
        String orderNo = orderSnResponseVO.getData().get(0).get("orderSn");
        newConsultOrder.setOrderNo(orderNo);
        Integer price = consult.getPrice();
        newConsultOrder.setShouldPayAmount(price);
        newConsultOrder.setCreatedBy(consult.getPatientId());
        newConsultOrder.setChangedBy(consult.getPatientId());
        this.save(newConsultOrder);
        return newConsultOrder;
    }

    @Override
    public Map<Long, ConsultPayInfoDTO> getConsultPayInfoMap(List<Long> consultIds) {
        Map<Long, ConsultPayInfoDTO> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(consultIds)) {
            return resultMap;
        }
        Wrapper<CureConsultOrder> orderQueryWrapper = Wrappers.<CureConsultOrder>lambdaQuery()
                .in(CureConsultOrder::getConsultId, consultIds)
                .eq(CureConsultOrder::getOrderType, 0);
        List<CureConsultOrder> consultOrders = this.list(orderQueryWrapper);
        if (CollUtil.isEmpty(consultOrders)) {
            return resultMap;
        }
        List<String> orderNos = consultOrders.stream().map(CureConsultOrder::getOrderNo).collect(Collectors.toList());
        Wrapper<ServicePayInfo> payQueryWrapper = Wrappers.<ServicePayInfo>lambdaQuery()
                .in(ServicePayInfo::getOrderSn, orderNos);
        List<ServicePayInfo> servicePayInfos = iServicePayInfoService.list(payQueryWrapper);
        if (CollUtil.isEmpty(servicePayInfos)) {
            return resultMap;
        }

        Map<String, ServicePayInfo> servicePayInfoMap = servicePayInfos.stream().collect(Collectors.toMap(ServicePayInfo::getOrderSn, Function.identity()));
/*        consultOrders.forEach(cureConsultOrder -> {
            Long consultId = cureConsultOrder.getConsultId();
            String orderNo = cureConsultOrder.getOrderNo();

            ConsultPayInfoDTO consultPayInfoDTO = new ConsultPayInfoDTO();
            consultPayInfoDTO.setConsultId(consultId);
            consultPayInfoDTO.setOrderNo(orderNo);
            consultPayInfoDTO.setShouldPayAmount(cureConsultOrder.getShouldPayAmount());
            consultPayInfoDTO.setPayStatus(Optional.ofNullable(servicePayInfoMap.get(orderNo)).map(ServicePayInfo::getStatus).orElse(1));
            resultMap.put(consultId, consultPayInfoDTO);
        });*/
        consultOrders.stream().collect(Collectors.groupingBy(CureConsultOrder::getConsultId)).forEach((k, v) -> {
            CureConsultOrder cureConsultOrder = v.stream().sorted(Comparator.comparing(CureConsultOrder::getId)).collect(Collectors.toList()).iterator().next();
            Long consultId = cureConsultOrder.getConsultId();
            String orderNo = cureConsultOrder.getOrderNo();

            ConsultPayInfoDTO consultPayInfoDTO = new ConsultPayInfoDTO();
            consultPayInfoDTO.setConsultId(consultId);
            consultPayInfoDTO.setOrderNo(orderNo);
            consultPayInfoDTO.setShouldPayAmount(cureConsultOrder.getShouldPayAmount());
            consultPayInfoDTO.setPayStatus(Optional.ofNullable(servicePayInfoMap.get(orderNo)).map(ServicePayInfo::getStatus).orElse(1));
            resultMap.put(consultId, consultPayInfoDTO);
        });

        return resultMap;
    }

    @Override
    public CureConsultOrder selectByConsultId(Long consultId) {
        if (null == consultId) {
            return null;
        }
        Wrapper<CureConsultOrder> queryWrapper = Wrappers.<CureConsultOrder>lambdaQuery()
                .eq(CureConsultOrder::getConsultId, consultId)
                .eq(CureConsultOrder::getOrderType, 0)
                .orderByDesc(CureConsultOrder::getId)
                .last("limit 1");
        return cureConsultOrderMapper.selectOne(queryWrapper);
    }

    @Override
    public List<CureConsultOrder> selectByCreateTimeAndType(Date startTime, Date endTime, Integer orderType) {
        Wrapper<CureConsultOrder> queryWrapper = Wrappers.<CureConsultOrder>lambdaQuery().between(CureConsultOrder::getCreatedAt, startTime, endTime).eq(CureConsultOrder::getOrderType, orderType);
        return list(queryWrapper);
    }

    /**
     * 根据咨询id查询问诊订单
     *
     * @param consultId
     * @param orderType
     * @param payStatus
     * @author liuqiuyi
     * @date 2025/11/3 19:13
     */
    @Override
    public List<CureConsultOrder> queryByConsultIdAndOrderTypeAndPayStatus(Long consultId, Integer orderType, Integer payStatus) {
        return lambdaQuery().eq(CureConsultOrder::getConsultId, consultId)
                .eq(CureConsultOrder::getOrderType, orderType)
                .eq(ObjectUtil.isNotNull(payStatus), CureConsultOrder::getPayStatus, payStatus)
                .eq(CureConsultOrder::getDeleteFlag, DelFlagEnum.NO.getValue())
                .list();
    }
}
