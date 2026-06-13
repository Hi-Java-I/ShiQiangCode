package com.drstrong.health.cure.service.impl;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.constants.RedisConstant;
import com.drstrong.health.cure.dto.CureServicePackModelDTO;
import com.drstrong.health.cure.entity.servicepack.*;
import com.drstrong.health.cure.enums.CureServiceEnum;
import com.drstrong.health.cure.enums.ServiceTypeEnum;
import com.drstrong.health.cure.feign.PatientFeign;
import com.drstrong.health.cure.mapper.CureServicePackMapper;
import com.drstrong.health.cure.service.ICureServicePackService;
import com.drstrong.health.cure.vo.servicepack.CureDefaultServicePackVO;
import com.drstrong.health.cure.vo.servicepack.CureMyServicePackVO;
import com.drstrong.health.cure.vo.servicepack.CureReserveVO;
import com.drstrong.health.cure.vo.servicepack.CureServiceVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;


import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xialiang
 * @Description
 * @date Created in 10:00 2021/9/7
 */
@Service
@Slf4j
public class CureServicePackServiceImpl implements ICureServicePackService {
    @Autowired
    DoctorFacade doctorMsgFeign;
    @Autowired
    CureServicePackMapper cureServicePackMapper;
    @Autowired
    PatientFeign patientFeign;
    @Autowired
    RedisTemplate<String, String> redisTemplate;
    @Autowired
    UcUserFacade ucUserFacade;
    @Autowired
    ImServiceApi imServiceApi;

    /**
     * @param hospitalIdList
     * @param patientUserId
     * @return
     */
    @Override
    public CommonResponse<Map<Integer, List<CureServicePackModelDTO>>> checkServiceOn(List<Integer> hospitalIdList, Long patientUserId) {
        //医院id， list<服务包>
        Map<Integer, List<CureServicePackModelDTO>> result = new HashMap<>();
        try {
            if (CollectionUtils.isEmpty(hospitalIdList)) {
                return CommonResponse.success(result);
            }
            //查询患者已购买的服务
            List<CureServiceBought> myPacks = cureServicePackMapper.findMyPacksByHospitalsAndPatientId(hospitalIdList, patientUserId);
            //Map<packId, id>
            Set<Long> collect = myPacks.stream().map(CureServiceBought::getPackId).collect(Collectors.toSet());
            //查询医院所有的服务包
            List<CureServicePack> servicePacks = cureServicePackMapper.findServicePacks(hospitalIdList);
            //获取所有服务包，同时对比患者已购买的服务包，已购买的服务包需展示查看详情，未购买的展示去购买
            if (!CollectionUtils.isEmpty(servicePacks)) {
                for (CureServicePack model : servicePacks) {
                    if (result.get(model.getHospitalId()) == null) {
                        List<CureServicePackModelDTO> packList = new ArrayList<>();
                        result.put(model.getHospitalId(), packList);
                    }
                    CureServicePackModelDTO cureServicePackModelVO = new CureServicePackModelDTO();
                    BeanUtils.copyProperties(model, cureServicePackModelVO);
                    if (collect.contains(cureServicePackModelVO.getId())) {
                        cureServicePackModelVO.setPaid(BusinessConstant.ServicePackPaid.PAID);
                    } else {
                        cureServicePackModelVO.setPaid(BusinessConstant.ServicePackPaid.UNPAID);
                    }
                    result.get(model.getHospitalId()).add(cureServicePackModelVO);
                }
            }
        } catch (Exception e) {
            log.error("获取服务包失败");
            e.printStackTrace();
        }
        return CommonResponse.success(result);
    }

    @Override
    public CommonResponse<CureDefaultServicePackVO> getDefaultServicePack(Long packId) {
        //需要按存入顺序排序，所以用LinkedHashMap
        Map<String, List<CureServiceVO>> result = new LinkedHashMap<>();
        List<CureService> cureService = cureServicePackMapper.serviceDetail(packId);
        if (!CollectionUtils.isEmpty(cureService)) {
            for (CureService dict : cureService) {
                CureServiceVO cureServiceVO = new CureServiceVO();
                BeanUtils.copyProperties(dict, cureServiceVO);
                List<CureServiceVO> cureServiceVOS = result.computeIfAbsent(ServiceTypeEnum.getByValue(dict.getCategory()), k -> new ArrayList<>());
                cureServiceVOS.add(cureServiceVO);
            }
        }
        CureServicePack priceOfServicePack = cureServicePackMapper.getPriceOfServicePack(packId);
        CureDefaultServicePackVO build = CureDefaultServicePackVO.builder()
                .price(priceOfServicePack.getPrice())
                .validPeriod(priceOfServicePack.getValidPeriod())
                .serviceList(result)
                .servicePackId(packId)
                .build();
        return CommonResponse.success(build);
    }

    @Override
    public CommonResponse<CureMyServicePackVO> myServicePackage(Long packId, Long ucPatientId) {
        //需要按存入顺序排序，所以用LinkedHashMap
        Map<String, List<CureServiceVO>> result = new LinkedHashMap<>();
        List<CureServiceBought> cureServicePackBought = cureServicePackMapper.findMyPacksByPackIdAndPatientId(packId, ucPatientId);
        CureMyServicePackVO cureMyServicePackVO = CureMyServicePackVO.builder()
                .cureServiceVOS(result)
                .build();

        if (!CollectionUtils.isEmpty(cureServicePackBought)) {
            cureMyServicePackVO.setExpiredDate(cureServicePackBought.get(0).getExpiredDate());
            for (CureServiceBought dict : cureServicePackBought) {
                CureServiceVO cureServiceVO = new CureServiceVO();
                BeanUtils.copyProperties(dict, cureServiceVO);
                List<CureServiceVO> cureServiceVOS = result.computeIfAbsent(ServiceTypeEnum.getByValue(dict.getCategory()), k -> new ArrayList<>());
                cureServiceVOS.add(cureServiceVO);
            }
        }

        return CommonResponse.success(cureMyServicePackVO);
    }


    @Override
    public CommonResponse<Integer> reserve(CureReserveVO cureReserveVO) {
        //预约入口为服务包，可以得到服务的id，所以直接查
        //fix 前端在提交时可以选择预约类型，用id查不准确
        //("预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约")
        String reserveServiceName = "";
        switch (cureReserveVO.getReserveType()){
            case 0:
                reserveServiceName = "门诊预约";
                break;
            case 1:
                reserveServiceName = "检查预约";
                break;
            case 2:
            default:
                reserveServiceName = "手术预约";
                break;
        }
        CureServiceBought cureServiceBought = cureServicePackMapper.getServiceForReserve(cureReserveVO.getId(),
                reserveServiceName,
                cureReserveVO.getUcPatientId());
        //先判断总次数是否为0,0表示无次数限制，不为0再判断剩余次数
        if (cureServiceBought.getQuantityOfService() != 0 &&
                cureServiceBought.getNumberOfTimesLeft() == 0) {
            log.info("预约失败，预约次数已用完:{}", cureReserveVO);
            return CommonResponse.fail("抱歉,您的预约次数已用完");
        }
        cureServiceBought.setNumberOfTimesLeft(cureServiceBought.getNumberOfTimesLeft() - 1);
        cureServicePackMapper.updateNumberOfTimesLeft(cureServiceBought);
        CureReserveOrder cureReserveOrder = new CureReserveOrder();
        BeanUtils.copyProperties(cureReserveVO, cureReserveOrder);
        Long sequence = redisTemplate.opsForValue().increment(RedisConstant.SERVICE_PACKAGE_RESERVE_PREFIX, 1);
        log.info("获取自增数成功：{}", sequence);
        //生成订单号并赋值
        cureReserveOrder.setReserveSn(CureReserveOrder.newReserveSn(sequence, cureReserveOrder.getReserveType()));
        cureReserveOrder.setIsDeleted(YesNoEnum.NO.getValue());
        cureReserveOrder.setCreatedBy(cureReserveVO.getUcPatientId());
        cureServicePackMapper.saveReserveInfo(cureReserveOrder);
        saveServiceUsageRecord(cureReserveOrder.getId(), cureReserveVO.getId(), CureServiceEnum.getReserveName(cureReserveVO.getReserveType()));
        // 往公众号发消息

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("patientId", cureReserveVO.getPatientId());
        paramMap.put("reserveId", cureReserveOrder.getReserveSn());
        paramMap.put("mobile", cureReserveVO.getMobile());
        paramMap.put("reserveDate", cureReserveVO.getReserveDate());
        paramMap.put("reserveStatus", "预约成功");
        //写死平台id 模板id
        patientFeign.messagePublishToWX(2, 9, JSON.toJSONString(paramMap));
        return CommonResponse.success();
    }

    @Override
    public Integer saveServiceUsageRecord(Long businessId, Long serviceBoughtId, CureServiceEnum cureServiceEnum) {
        CureServiceBought svcIdAndPackId = cureServicePackMapper.getSvcIdAndPackId(serviceBoughtId);
        CureServiceUsageRecord build = CureServiceUsageRecord.builder()
                .serviceBoughtId(serviceBoughtId)
                .serviceId(svcIdAndPackId.getServiceId())
                .packId(svcIdAndPackId.getPackId())
                .patientId(svcIdAndPackId.getPatientId())
                .ucPatientId(svcIdAndPackId.getUcPatientId())
                .serviceType(CureServiceUsageRecord.SERVICE_TYPE_CURE_RESERVE)
                .businessId(businessId == null ? 0 : businessId)
                .build();
        return cureServicePackMapper.saveServiceUsageRecord(build);
    }

    @Override
    public Long serviceIsAvailable(Long ucPatientId, Long ucDoctorId, Integer hospitalId, CureServiceEnum cureServiceEnum) {
        if (hospitalId == null) {
            if (ucDoctorId == null) {
                log.error("ucDoctorId and hospitalId both null, please check it");
                return 0L;
            }
            log.info("hospitalId is null, try to get it from uc, ucDoctorId is :{}", ucDoctorId);
            Result<BusinessUserVO> businessUserVOResult = ucUserFacade.ucId2User(UcUserIdDTO.builder()
                    .ucDoctorId(ucDoctorId).build());
            log.info("get hospitalId from uc success, res is :{}", businessUserVOResult);
            hospitalId = businessUserVOResult.getData().getDoctorVO().getHospitalId();
        }
        List<CureServiceBought> cureServiceBoughtList = cureServicePackMapper.serviceIsAvailable(ucPatientId, hospitalId, cureServiceEnum.getServiceName());
        log.info("serviceIsAvailable params,ucPatientId:{}, hospitalId:{},cureServiceEnum:{} \nresult:{}",
                ucPatientId,
                hospitalId,
                cureServiceEnum,
                cureServiceBoughtList);
        if (cureServiceBoughtList != null && !cureServiceBoughtList.isEmpty()) {
            for (CureServiceBought cureServiceBought : cureServiceBoughtList) {
                if (cureServiceBought.getQuantityOfService() == 0 ||
                        cureServiceBought.getNumberOfTimesLeft() > 0) {
                    //只要有任意一个服务包中的服务的剩余次数大于0，就使用该服务包 后续使用返回的id调用减次数方法(暂无)，再调用使用记录接口
                    return cureServiceBought.getId();
                }
            }
        }
        return 0L;
    }


}
