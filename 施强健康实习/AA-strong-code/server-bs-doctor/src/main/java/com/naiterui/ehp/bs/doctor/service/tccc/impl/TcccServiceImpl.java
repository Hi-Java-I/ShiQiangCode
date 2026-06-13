package com.naiterui.ehp.bs.doctor.service.tccc.impl;

import cn.hutool.core.lang.UUID;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.message.tccc.request.ModifySeatRequest;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.message.tccc.response.TcccSeatVO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.fegin.plus.TcccServiceFeignPlus;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.tccc.TcccService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 虚拟电话service impl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:16 2025/11/10
 * @description ：虚拟电话service impl
 */
@Service
@Slf4j
public class TcccServiceImpl implements TcccService {

    public static final String TCCC_PHONE_PREFIX = "0086";

    @Resource
    private TcccServiceFeignPlus tcccServiceFeignPlus;

    @Resource
    private IDoctorService doctorService;


    @Override
    public TcccSeatVO getTcccInfo() {
        log.info("医生端获取tccc坐席信息,ucUserId:{}, role:{}", UserUtil.getUserId(), UserUtil.getRole());
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        TcccSeatVO tcccSeatVO = tcccServiceFeignPlus.getTcccSeatVO(UserUtil.getUserId(), AccountTypeEnum.DOCTOR.getValue());
        //坐席已注册，且电话不一致，则修改
        if (Objects.nonNull(tcccSeatVO) && !Objects.equals(doctor.getPhone(), tcccSeatVO.getSeatMobile())) {
            ModifySeatRequest modifySeatRequest = new ModifySeatRequest();
            modifySeatRequest.setName(doctor.getName());
            modifySeatRequest.setPhone(TCCC_PHONE_PREFIX + doctor.getPhone());
            modifySeatRequest.setEmail(tcccSeatVO.getSeatEmail());
            //默认不开启手机外呼、手机接听设置功能
            modifySeatRequest.setUseMobileAccept(0);
            modifySeatRequest.setUseMobileCallOut(Boolean.FALSE);
            tcccServiceFeignPlus.modifySeat(modifySeatRequest);
            tcccSeatVO.setSeatMobile(doctor.getPhone());
            return tcccSeatVO;
        }
        //坐席未注册
        if (Objects.isNull(tcccSeatVO)) {
            // 坐席未注册，则注册
            RegisterSeatRequest registerSeatRequest = new RegisterSeatRequest();
            registerSeatRequest.setName(doctor.getName());
            registerSeatRequest.setPhone(doctor.getPhone());
            registerSeatRequest.setUcUserId(doctor.getUcUserId());
            registerSeatRequest.setUserRole(AccountTypeEnum.DOCTOR.getValue());
            //注册时会根据erpId进行校验，且生成tccc的email，医生没有ERPID，所以使用ucUserId生成
            registerSeatRequest.setErpId("D"+doctor.getUcUserId());
            tcccServiceFeignPlus.registerSeat(registerSeatRequest);
            return tcccServiceFeignPlus.getTcccSeatVO(UserUtil.getUserId(), AccountTypeEnum.DOCTOR.getValue());
        }
        return tcccSeatVO;
    }
}
