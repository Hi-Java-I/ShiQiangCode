/**
 *
 */
package com.naiterui.ehp.bs.doctor.controller.inner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IConsultSessionService;
import com.naiterui.ehp.bs.doctor.service.IDrMessageConsultChargeService;

/**
 * 内部服务聊天会话
 * @author guoyongxiang
 * @since 2.9.0
 */
@RestController
@RequestMapping("/inner/consult")
public class InnerConsultSessionController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InnerConsultSessionController.class);

    @Autowired
    private IConsultSessionService consultSessionService;

    @Autowired
    private IDrMessageConsultChargeService drMessageConsultChargeService;

    /**
     * 修改会话推药标识
     * InnerConsultSessionController.updateConsultSessionRecomFlag()
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     * @param consultSessionId
     * @return
     */
    @RequestMapping("updateSessionRecomFlag")
    @ResponseBody
    public ResponseVO<Void> updateSessionRecomFlag(Long consultSessionId) {
        this.consultSessionService.updateSessionRecomFlag(consultSessionId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 查询是否设置付费咨询
     * InnerConsultSessionController.checkIfNeedCharge()
     * @Author Ldl
     * @Date 2018年1月25日
     * @since 1.0.0
     * @param doctorId
     * @param patientId
     * @return
     */
    @RequestMapping("checkNeedCharge")
    @ResponseBody
    public ResponseVO<Integer> checkIfNeedCharge(Long doctorId, Long patientId) {
        LOGGER.info("checkIfNeedCharge 请求参数,doctorId:{},patientId:{}", doctorId, patientId);
        Integer charge = drMessageConsultChargeService.getChargeById(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, charge > 0 ? 1 : 0);
    }

    /**
     * 患者复诊标识刷新内部接口
     *
     * @param initFlag
     *
     * @return
     */
    @PostMapping("refreshRevist")
    public ResponseVO<Void> refreshRevist(boolean initFlag) {
        LOGGER.info("refreshRevist excuted; initFlag={}", initFlag);
        drMessageConsultChargeService.refreshRevist(initFlag);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 患者复诊标识刷新内部接口
     *
     * @param initFlag
     *
     * @return
     */
    @PostMapping("refreshSession")
    public ResponseVO<Void> refreshSession(boolean initFlag) {
        LOGGER.info("refreshSession excuted; initFlag={}", initFlag);
        drMessageConsultChargeService.refreshSession(initFlag);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

}
