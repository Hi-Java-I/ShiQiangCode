package com.naiterui.ehp.bs.patient.controller;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorParamVO;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;

import io.swagger.annotations.ApiOperation;

/**
 * 为第三方提供接口
 * @Description 概述
 * @author Amber E-mail:E-mail地址
 * @version 2015年11月13日 上午10:12:35 by Amber
 */
@Controller
@RequestMapping("patient")
public class ApiController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiController.class);

    @Autowired
    private IPatientService patientService;

    /**
     * B2C端根据患者unionId查询患者私人医生列表
     * @Description
     *              ApiController.myPrivateDoctor()
     * @Author linhf
     * @Date 2016年4月13日
     * @since 1.0.0
     * @param vo
     * @return
     */
    @RequestMapping("b2c/privateDoctor/my")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String myPrivateDoctors(DoctorParamVO vo) {
        LOGGER.info("B2C端根据患者unionId查询患者私人医生列表 请求参数：vo = [{}]", vo);
        try {
            // 参数校验
            if (null == vo || StringUtils.isEmpty(vo.getUnionId()) || StringUtils.isEmpty(vo.getSign())) {
                LOGGER.info("B2C端根据患者unionId查询患者私人医生列表 请求参数异常：vo = [{}]", vo);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            // 密钥校验
            String key = ConfigKeyUtil.getString(ConfigKeyUtil.BIND_PHONE_KEY);

            String param = "unionId=" + vo.getUnionId();

            // 如果page，num为空或<=0 那么默认查询全部
            if (vo.getPage() > 0) {
                param = param + "&page=" + vo.getPage();
            } else {
                vo.setPage(1);
            }

            if (vo.getNum() > 0) {
                param = param + "&num=" + vo.getNum();
            } else {
                vo.setNum(0);
            }

            String unionSign = MD5.md5(param + "&key=" + key);
            if (!vo.getSign().equals(unionSign)) {
                LOGGER.error("---------- patient private doctor ERROR ; illegal param : unionId {},sign {}", vo.getUnionId(), vo.getSign());
                return PublicService.returnValue(ExceptionCodes.ILLEGAL_REQUEST);
            }

            // 处理业务逻辑
            PageVO<DoctorVO> result = this.patientService.getMyPrivateDoctors(vo.getUnionId(), vo.getPage(), vo.getNum());
            LOGGER.info("---------- patient private doctor SUCCESS ; unionId {}, sign {}, page {}, num {}", vo.getUnionId(), vo.getSign(),
                        vo.getPage(), vo.getNum());
            return PublicService.returnValue(ExceptionCodes.SUCCESS, result);
        } catch (BusinessException e) {
            LOGGER.error("B2C端根据患者unionId查询患者私人医生列表接口业务异常 请求参数：vo = [{}] code = [{}]", vo, e.getCode(),e);
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("B2C端根据患者unionId查询患者私人医生列表接口异常 请求参数：vo = [{}]", vo, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "b2c/regPhone", method = RequestMethod.POST)
    public String getPatientPhone(String unionId) {
        try {
            // 参数校验
            if (StringUtils.isEmpty(unionId)) {
                LOGGER.error("------------ B2C reg phone ERROR unionId {}", unionId);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            Map<String, String> result = this.patientService.getPatientPhone(unionId);
            LOGGER.error("---------------B2C patient phone {}", result.get("phone"));
            return PublicService.returnValue(ExceptionCodes.SUCCESS, result);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("------------ B2C reg phone ERROR unionId {}", unionId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "phone/validate", method = RequestMethod.POST)
    public String validatePhone(String phone) {
        try {
            // 参数校验
            if (StringUtils.isEmpty(phone)) {
                // 日志记录
                LOGGER.error("---------- B2C validate phone params ERROR ; phoneNum {}", phone);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            // 手机号格式校验
            if (!StringUtil.isMobileNum(phone)) {
                // 手机号格式错误
                LOGGER.error("---------- B2C validate phone illegal : phoneNum {}", phone);
                return PublicService.returnValue(ExceptionCodes.SMS_PHONE_ERROR);
            }
            // 手机号已经绑定
            if (!this.patientService.unionValidate(phone)) {
                // 日志记录
                LOGGER.error("---------- B2C validate phone EXIST ; has binded : phoneNum {}", phone);
                return PublicService.returnValue(ExceptionCodes.PATIENT_PHONE_EXIST);
            } else {
                // 验证通过日志记录
                LOGGER.info("---------- B2C validate phone SUCCESS ; phoneNum {}", phone);
                return PublicService.returnValue(ExceptionCodes.SUCCESS);
            }
        } catch (Exception e) {
            LOGGER.error("---------- B2C validate phone ERROR ; phoneNum {}", phone, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "b2c/regCallback", method = RequestMethod.POST)
    public String regCallback(String unionId, String phone, String sign) {
        try {
            // 参数校验
            if (StringUtils.isEmpty(unionId) || StringUtils.isEmpty(phone) || StringUtils.isEmpty(sign)) {
                LOGGER.error("------------ B2C reg callback ERROR unionId {}, phone {}, sign {}", unionId, phone, sign);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }

            String key = ConfigKeyUtil.getString(ConfigKeyUtil.BIND_PHONE_KEY);
            String unionSign = MD5.md5("unionId=" + unionId + "&key=" + key);
            if (!sign.equals(unionSign)) {
                LOGGER.error("------------ B2C reg callback sign error。 unionId {}, phone {}, sign {}", unionId, phone, sign);
                return PublicService.returnValue(ExceptionCodes.ILLEGAL_REQUEST);
            }
            this.patientService.savePhone(unionId, phone);
            LOGGER.info("------------- B2C reg callback SUCCESS unionId {}, phone {}, sign {}", unionId, phone, sign);
            return PublicService.returnValue(ExceptionCodes.SUCCESS);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("------------- B2C reg callback ERROR unionId {}, phone {}, sign {}", unionId, phone, sign, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

}
