package com.drstrong.health.user.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.BdAccompanyExtInfoTypeEnum;
import com.drstrong.health.common.enums.BdAccompanySourceEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.*;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.remote.AssistantRemotePlus;
import com.drstrong.health.user.remote.B2cRemotePlus;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.vo.ShippingInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
@Slf4j
public class CommonBdAccompanyDealHandlerTest {

    @Resource
    private AssistantRemotePlus assistantRemotePlus;

    @Resource
    private IUcUserService ucUserService;

    @Resource
    private B2cRemotePlus b2cRemotePlus;

    @Test
    public void runTest(){
        PatientCommonHandleReq req = new PatientCommonHandleReq();
        req.setPhone("15579885028");
        req.setPatientUcUserId(6298269L);
        req.setScanTime(DateUtil.parse("2025-04-28 12:00:00", "yyyy-MM-dd HH:mm:ss"));
//        req.setDoctorId(1003926L);
        Result<Void> voidResult = patientCommonHandle(req);


    }
    public Result<Void> patientCommonHandle(PatientCommonHandleReq req) {
        log.info("患者端-bd陪诊来源公共处理入参：{}", JSONObject.toJSONString(req));
        Ensure.that(req).isNotNull().orThrowBusinessException("入参不能为空");
        Ensure.that(req.getPhone()).isNotNullOrEmpty().orThrowBusinessException("手机号不能为空");
        Ensure.that(req.getPatientUcUserId()).isNotNull().orThrowBusinessException("患者ucid不能为空");

        UcUserEntity user = ucUserService.getById(req.getPatientUcUserId());

        //1. 根据手机号查询就诊列表中患者信息
        BdAccompanyQueryReq bdAccompanyQueryReq = new BdAccompanyQueryReq();
        bdAccompanyQueryReq.setPhone(req.getPhone());
        bdAccompanyQueryReq.setStartDate(DateUtil.beginOfDay(req.getScanTime()).toDateStr());
        bdAccompanyQueryReq.setEndDate(DateUtil.endOfDay(req.getScanTime()).toDateStr());
//        bdAccompanyQueryReq.setDoctorId(req.getDoctorId());
        BdAccompanyQueryRes bdAccompanyQueryRes = assistantRemotePlus.findBdAccompanyOneByPhone(bdAccompanyQueryReq);
        if (Objects.isNull(bdAccompanyQueryRes)) {
            //新增患者到陪诊列表
            log.info("患者端-bd陪诊来源公共处理：新增患者到陪诊列表");
//            addBdAccompanyPatient(req, user);
        } else {
            //更新患者信息
            log.info("患者端-bd陪诊来源公共处理：更新患者信息");
//            updateBdAccompanyPatient(bdAccompanyQueryRes, user);

            //同步备注、地址信息
            log.info("患者端-bd陪诊来源公共处理：同步备注、地址信息");
            List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList = bdAccompanyQueryRes.getBdAccompanyExtInfoVOList();

            //同步备注
//            syncRemark(bdAccompanyExtInfoVOList);

            //同步地址信息
            syncAddress(bdAccompanyExtInfoVOList, user);


        }


        return null;
    }

    private void syncAddress(List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList, UcUserEntity user) {
        List<BdShippingInfoParamVO> addressInfos = bdAccompanyExtInfoVOList.stream()
                .filter(b -> BdAccompanyExtInfoTypeEnum.ADDRESS.getType().equals(b.getExtInfoType()))
                .map(BdAccompanyExtInfoVO::getShippingInfoParamVO)
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(addressInfos)) {
            Map<Long, List<ShippingInfoVO>> patientAddressMap = b2cRemotePlus.getPatientAddressMap(Collections.singletonList(user.getId()));
            List<ShippingInfoVO> shippingInfoVOS =  patientAddressMap.getOrDefault(user.getId(), new ArrayList<>());
            addressInfos.forEach(tempAddress -> {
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

                // 不存在则新增地址
                if (!exists) {
                    BdShippingInfoParamVO newAddress = getBdShippingInfoParamVO(user, tempAddress);

                    // 调用远程接口保存地址（需要实现具体的地址保存逻辑）
                    b2cRemotePlus.saveShippingInfo(newAddress);
                }
            });
        }
    }

    private static BdShippingInfoParamVO getBdShippingInfoParamVO(UcUserEntity user, BdShippingInfoParamVO tempAddress) {
        BdShippingInfoParamVO newAddress = new BdShippingInfoParamVO();
        newAddress.setUcUserId(String.valueOf(user.getId()));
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
        return newAddress;
    }

    private void syncRemark(List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList) {
        BdAccompanyExtInfoVO remarkInfo = bdAccompanyExtInfoVOList.stream()
                .filter(b -> BdAccompanyExtInfoTypeEnum.SYNERGY_REMARK.getType().equals(b.getExtInfoType()))
                .findFirst()
                .orElse(null);
        if (Objects.nonNull(remarkInfo)) {
            BdUserRemarkUpdateRequest synergyRemark = remarkInfo.getSynergyRemark();
            assistantRemotePlus.syncRemark(synergyRemark);
        }
    }

    private void updateBdAccompanyPatient(BdAccompanyQueryRes bdAccompanyQueryRes, UcUserEntity user) {
        BdAccompanyUpdateReq bdAccompanyUpdateReq = new BdAccompanyUpdateReq();
        bdAccompanyUpdateReq.setId(bdAccompanyQueryRes.getId());
        bdAccompanyUpdateReq.setPatientUcUserId(user.getId());
        assistantRemotePlus.updateBdAccompany(bdAccompanyUpdateReq);
    }

    private void addBdAccompanyPatient(PatientCommonHandleReq req, UcUserEntity user) {
        BdAccompanySaveReq bdAccompanySaveReq = new BdAccompanySaveReq();
        bdAccompanySaveReq.setPhone(req.getPhone());
        bdAccompanySaveReq.setVisitTime(new Date());
//        bdAccompanySaveReq.setDoctorId(req.getDoctorId());
        bdAccompanySaveReq.setScanTime(req.getScanTime());
        bdAccompanySaveReq.setSaveType(BdAccompanySourceEnum.SCAN_INPUT.getCode());
        //患者平台信息
        bdAccompanySaveReq.setPatientUcUserId(user.getId());
        bdAccompanySaveReq.setPatientName(user.getRealName());
        bdAccompanySaveReq.setAge(user.getAge());
        bdAccompanySaveReq.setGender(user.getGender());
        bdAccompanySaveReq.setIdCard(user.getIdCard());
        assistantRemotePlus.scanAddBdAccompany(bdAccompanySaveReq);
    }

}