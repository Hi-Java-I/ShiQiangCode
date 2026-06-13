package com.naiterui.ehp.bs.doctor.controller;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IConsultSessionService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IPAService;
import com.naiterui.ehp.bs.doctor.vo.SessionParamVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/**
 * 医生端聊天会话controller

 * @since 2.0.0
 */
@RequestMapping("consult")
@Controller
public class ConsultSessionController {

    /**
     * 日志对象：<code>logger</code>
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultSessionController.class);

    @Autowired
    private IConsultSessionService consultSessionService;
    @Autowired
    private IPAService paService;
    @Autowired
    private IDoctorService doctorService;

    /**
     * 开启会话(IM端调用)
     * ConsultSessionController.openSession()

     * @Date 2016年2月27日
     * @since 2.0.0
     * @param paramVO 会话参数vo
     * @return
     */
    @RequestMapping("openSession")
    @ResponseBody
    public String openSession(SessionParamVO paramVO) {

        try {

            if (!paramVO.validate()) {
                LOGGER.error(" consult openSession ERROR ; illegal param : sessionParamVO {}", paramVO);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }

            // cost、costType
            Map<String, Object> resultMap = consultSessionService.addNewSession(paramVO);

            LOGGER.info(" consult openSession SUCCESS ; paramVO {}", paramVO.toString());
            return PublicService.returnValue(ExceptionCodes.SUCCESS, resultMap);

        } catch (BusinessException be) {
            LOGGER.error(" consult openSession ERROR ; service error : sessionParamVO {}", paramVO);
            return PublicService.returnValue(be.getCode(), be.getMessage(), null);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error(" consult openSession ERROR ; sessionParamVO {}", paramVO);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 结束回话（IM调用）
     * ConsultSessionController.closeSession()

     * @Date 2016年2月27日
     * @since 2.0.0
     * @param sessionId IM会话标识
     * @param endTime 结束时间
     * @param freeFlag 是否免单(0：免单,1：不免单)
     * @param isManual 是否手动关闭
     * @return
     */
    @RequestMapping("closeSession")
    @ResponseBody
    public String closeSession(String sessionId, Long endTime, Integer freeFlag, Boolean isManual, Boolean isDeletePatient) {

        try {

            LOGGER.info(" consult closeSession INFO : sessionId {},endTime {},freeFlag {}", sessionId, endTime, freeFlag);

            if (StringUtils.isEmpty(sessionId) || null == endTime || null == freeFlag) {
                LOGGER.error(" consult closeSession ERROR ; illegal param : sessionId {},endTime {},freeFlag {}", sessionId, endTime,
                             freeFlag);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            // payStatus
            Map<String, Object> resultMap = consultSessionService.updateSessionForClose(sessionId, endTime, freeFlag, isManual, isDeletePatient);
            LOGGER.info(" consult closeSession SUCCESS ; sessionId {},endTime {},freeFlag {}", sessionId, endTime, freeFlag);

            return PublicService.returnValue(ExceptionCodes.SUCCESS, resultMap);

        } catch (BusinessException be) {
            LOGGER.error(" consult closeSession ERROR ; service error : sessionId {},endTime {},freeFlag {}", sessionId, endTime, freeFlag);
            return PublicService.returnValue(be.getCode(), be.getMessage(), null);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error(" consult closeSession ERROR ; sessionId {},endTime {},freeFlag {}", sessionId, endTime, freeFlag);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }


}
