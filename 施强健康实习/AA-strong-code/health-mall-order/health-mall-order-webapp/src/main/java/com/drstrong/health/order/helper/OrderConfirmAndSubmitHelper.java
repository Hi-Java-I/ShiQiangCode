package com.drstrong.health.order.helper;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.BdAccompanyExtInfoTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdShippingInfoParamVO;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;

import com.drstrong.health.common.vo.ShippingInfoResponseVO;
import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.drstrong.health.common.vo.prescription.TreatmentPlanInfoVO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderReceiverDO;
import com.drstrong.health.order.model.old.prescription.CartPrescriptionDTO;
import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.drstrong.health.order.remote.outer.B2cRemoteService;
import com.drstrong.health.order.remote.outer.plus.AdAssistantPlus;
import com.drstrong.health.order.remote.outer.plus.B2cRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.DoctorFacadePlus;
import com.drstrong.health.order.remote.outer.plus.RecommendRemotePlus;
import com.drstrong.health.order.service.IOrderReceiverService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.user.vo.ShippingInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.ehp.bp.bo.b2c.ShippingInfoBO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName: OrderConfirmAndSubmitHelper
 * @Author:fant
 * @Description: 订单确认跟提交公共的方法放置此处
 * @Date:Create in 10:00 2021/12/16
 * @version: v1.0
 */
@Slf4j
@Component
public class OrderConfirmAndSubmitHelper {

    @Resource
    private B2cRemoteService b2cRemoteService;

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private B2cRemotePlusService b2cRemotePlusService;

    @Resource
    private AdAssistantPlus adAssistantPlus;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    /**
     * 获取并设置收货人地址
     *
     * @param shippingInfoId 前端地址id
     * @param userId         用户id
     */
    public OrderAddressVO getAddress(CartPrescriptionDTO cartPrescriptionDTO, Long shippingInfoId, Long userId, String serialNumber, Integer whetherPartnerHospital, Long cooperationHospitalId) {
        ShippingInfoBO address = null;

        // 合作医院扫码进入下单，获取合作医院默认收货地址，如果查询到，就直接返回，否则走原来的逻辑
        address = getHospitalAddress(shippingInfoId, userId, cooperationHospitalId, whetherPartnerHospital);
        if (Objects.nonNull(address)){
            OrderAddressVO orderAddressVO = new OrderAddressVO();
            this.createOrderAddressByDTO(orderAddressVO, address);
            // 设置收货人姓名为患者姓名
            // 从治疗方案列表中，先过滤掉patientName为空的方案，再按创建时间取最新的，提取其患者姓名
            String receiverName = getReceiverName(cartPrescriptionDTO);
            orderAddressVO.setReceiverName(receiverName);

            return orderAddressVO;
        }

        //获取陪诊地址逻辑
        address = getAccompanyInfoAddress(shippingInfoId, userId, address, serialNumber);

        if (Objects.isNull(address)){
            address = b2cRemoteService.getAddress(userId, shippingInfoId);
            if (Objects.isNull(address)) {
                //获取患者最近一次购买时的地址
                OrderDO orderDO = orderService.findLastOrderByUserId(userId);
                if (Objects.isNull(orderDO)) {
                    return null;
                }
                OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSn(orderDO.getOrderSn());
                if (Objects.isNull(orderReceiverDO)) {
                    return null;
                }
                address = b2cRemoteService.getAddress(userId, orderReceiverDO.getShippingInfoId());
                if (Objects.isNull(address)) {
                    return null;
                }
            }
        }

        Long shippingInfoId1 = address.getShippingInfoId();

        log.info("getAddress shippingInfoId的值：{}", shippingInfoId1);
        //通过orderReceiverDO的shippingInfoId去远程查询p_shipping_info表里对应的add_source字段，
        // 通过该字段去判断是否是合作医院下单（添加地址来源 0患者 1BD 2合作医院）
        ShippingInfoResponseVO vo = b2cRemoteService.getShippingInfoResponseVO(shippingInfoId1).getData();
        log.info("getAddress 通过shippingInfoId查询收货地址：{}", vo);
        if(vo != null && vo.getAddSource() == 2){
            // 设置收货人姓名为患者姓名
            // 从治疗方案列表中，先过滤掉patientName为空的方案，再按创建时间取最新的，提取其患者姓名
            String receiverName = getReceiverName(cartPrescriptionDTO);
            address.setReceiver(receiverName);
        }


        OrderAddressVO orderAddressVO = new OrderAddressVO();
        this.createOrderAddressByDTO(orderAddressVO, address);
        log.info("getAddress orderAddressVO的值：{}", orderAddressVO);
        return orderAddressVO;
    }

    private static String getReceiverName(CartPrescriptionDTO cartPrescriptionDTO) {
        return Optional.ofNullable(cartPrescriptionDTO)
                .map(CartPrescriptionDTO
                        ::getTreatmentPlanInfoVOList)
                .filter(CollectionUtil::isNotEmpty)
                .flatMap(list -> list.stream()
                        // 先过滤：排除本身为null的方案，以及patientName为空的方案
                        .filter(plan -> plan != null && !plan.getPatientName().isEmpty())
                        // 再排序：按创建时间取最新（处理createTime为null的情况，视为最早）
                        .max(Comparator.comparing(
                                TreatmentPlanInfoVO::getCreateTime,
                                Comparator.nullsLast(Comparator.naturalOrder())
                        ))
                        // 提取患者姓名
                        .map(TreatmentPlanInfoVO::getPatientName)
                )
                // 若所有方案都被过滤
                .orElse(null);
    }


    private ShippingInfoBO getAccompanyInfoAddress(Long shippingInfoId, Long userId, ShippingInfoBO address, String serialNumber) {
        if (shippingInfoId == null) {
            BdAccompanyQueryRes accompanyRecordInfo = adAssistantPlus.getBdAccompanyByPrescriptionSn(serialNumber);
            if (Objects.nonNull(accompanyRecordInfo)) {
                List<Long> extIds = new ArrayList<>();
                BdAccompanyExtInfoVO addressInfo = accompanyRecordInfo.getBdAccompanyExtInfoVOList().stream()
                        .filter(x -> x.getExtInfoType().equals(BdAccompanyExtInfoTypeEnum.ADDRESS.getType()))
                        .findFirst().orElse(null);
                if (addressInfo != null) {
                    //同步地址
                    address = syncAddress(accompanyRecordInfo.getBdAccompanyExtInfoVOList(), userId);
                    extIds.add(addressInfo.getId());
                    adAssistantPlus.updateBdAccompanyExtInfoSyncStatusByIds(extIds);
                }
            }
        }
        return address;
    }

    private ShippingInfoBO syncAddress(List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList, Long userId) {
        List<BdShippingInfoParamVO> addressInfos = bdAccompanyExtInfoVOList.stream()
                .filter(b -> BdAccompanyExtInfoTypeEnum.ADDRESS.getType().equals(b.getExtInfoType()))
                .map(BdAccompanyExtInfoVO::getShippingInfoParamVO)
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(addressInfos)) {
            Map<Long, List<ShippingInfoVO>> patientAddressMap = b2cRemotePlusService.getPatientAddressMap(Collections.singletonList(userId));
            List<ShippingInfoVO> shippingInfoVOS = patientAddressMap.getOrDefault(userId, new ArrayList<>());

            for (BdShippingInfoParamVO addressInfo : addressInfos) {
                boolean exists = isExists(addressInfo, shippingInfoVOS);
                // 不存在则新增地址
                if (!exists) {
                    BdShippingInfoParamVO newAddress = getBdShippingInfoParamVO(userId, addressInfo);

                    // 调用远程接口保存地址
                    ShippingInfoVO shippingInfoVO = b2cRemotePlusService.saveShippingInfo(newAddress);
                    if (Objects.isNull(shippingInfoVO)){
                        return null;
                    }
                    return BeanUtil.copyProperties(shippingInfoVO, ShippingInfoBO.class);
                } else {
                    ShippingInfoVO existsReturnVO = isExistsReturnVO(addressInfo, shippingInfoVOS);
                    return BeanUtil.copyProperties(existsReturnVO, ShippingInfoBO.class);
                }
            }
        }
        return null;
    }

    private static boolean isExists(BdShippingInfoParamVO tempAddress, List<ShippingInfoVO> shippingInfoVOS) {
        // 构造临时地址特征字符串（包含关键比对字段）
        String tempAddressFeature = tempAddress.getReceiver() + tempAddress.getPhone()
                + tempAddress.getProvince() + tempAddress.getCity()
                + tempAddress.getCounty() + tempAddress.getAddr();

        // 验证是否已存在相同地址
        boolean exists = shippingInfoVOS.stream()
                .map(existingAddress -> existingAddress.getReceiver() + existingAddress.getPhone()
                        + existingAddress.getProvince() + existingAddress.getCity()
                        + existingAddress.getCounty() + existingAddress.getAddr())
                .anyMatch(existingFeature -> existingFeature.equals(tempAddressFeature));
        return exists;
    }

    private static ShippingInfoVO isExistsReturnVO(BdShippingInfoParamVO tempAddress, List<ShippingInfoVO> shippingInfoVOS) {
        // 构造临时地址特征字符串（包含关键比对字段）
        String tempAddressFeature = tempAddress.getReceiver() + tempAddress.getPhone()
                + tempAddress.getProvince() + tempAddress.getCity()
                + tempAddress.getCounty() + tempAddress.getAddr();

        // 验证是否已存在相同地址
        return shippingInfoVOS.stream()
                .filter(existingAddress -> {
                            String existingFeature = existingAddress.getReceiver() + existingAddress.getPhone()
                                    + existingAddress.getProvince() + existingAddress.getCity()
                                    + existingAddress.getCounty() + existingAddress.getAddr();
                            return existingFeature.equals(tempAddressFeature);
                        }
                )
                .findFirst()
                .orElse(null);
    }

    private static BdShippingInfoParamVO getBdShippingInfoParamVO(Long userId, BdShippingInfoParamVO tempAddress) {
        BdShippingInfoParamVO newAddress = new BdShippingInfoParamVO();
        newAddress.setUcUserId(String.valueOf(userId));
        newAddress.setReceiver(tempAddress.getReceiver());
        newAddress.setPhone(tempAddress.getPhone());
        newAddress.setProvince(tempAddress.getProvince());
        newAddress.setCity(tempAddress.getCity());
        newAddress.setCounty(tempAddress.getCounty());
        newAddress.setAddr(tempAddress.getAddr());
        newAddress.setCityId(tempAddress.getCityId());
        newAddress.setZipcode(tempAddress.getZipcode());
        // 默认设置为非默认地址
        newAddress.setDefaultAddr(0);
        newAddress.setAddSource(1);
        return newAddress;
    }

    public void createOrderAddressByDTO(OrderAddressVO orderAddressVO, ShippingInfoBO address) {
        orderAddressVO.setShippingInfoId(address.getShippingInfoId());
        orderAddressVO.setReceiverName(address.getReceiver());
        orderAddressVO.setPhone(address.getPhone());
        orderAddressVO.setProvince(address.getProvince());
        orderAddressVO.setCity(address.getCity());
        orderAddressVO.setCounty(address.getCounty());
        orderAddressVO.setDetailAddress(address.getAddr());
        orderAddressVO.setCityId(address.getCityId());
        orderAddressVO.setPostCode(address.getZipcode());
        orderAddressVO.setFullAddressByVO(orderAddressVO);
    }


    private ShippingInfoBO getHospitalAddress(Long shippingInfoId, Long userId, Long cooperationHospitalId, Integer whetherPartnerHospital) {
        // 除了是合作医院进入下单，其他情况都返回null
        if (!YesNoEnum.YES.getValue().equals(whetherPartnerHospital) || Objects.isNull(cooperationHospitalId) || Objects.nonNull(shippingInfoId)) {
            return null;
        }
        // 查询配置地址
        return b2cRemotePlusService.getHospitalAddress(userId, cooperationHospitalId, 1);
    }

}
