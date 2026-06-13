/**
 *
 */
package com.naiterui.ehp.bs.doctor.controller;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IDrMessageConsultChargeService;
import com.naiterui.ehp.bs.doctor.utils.LimitValueConfig;
import com.naiterui.ehp.bs.doctor.vo.ConsultChargePatientGroupDetailVO;
import com.naiterui.ehp.bs.doctor.vo.LimitValueVO;
import com.naiterui.ehp.bs.doctor.vo.PatientGroupVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import springfox.documentation.annotations.ApiIgnore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 医生图文咨询收费控制层
 * @author guoyongxiang
 * @since 2.7.0
 */
@Api(tags = "messageCharge")
@RequestMapping("charge/consult")
@Controller
public class DrMessageConsultChargeController {

    @Autowired
    private IDrMessageConsultChargeService drMessageConsultChargeService;

    private static final Logger LOGGER = LoggerFactory.getLogger(DrMessageConsultChargeController.class);

    /**
     * 获取医生设置图文咨询费用信息接口
     * DrMessageConsultChargeController.getMessageConsultChargeInfo()
     * @Author xuchong
     * @Date 2017年4月2日
     * @since 2.7.0
     * @param doctorId
     * @param patientId
     * @return
     */
    @ApiIgnore
    @RequestMapping("info")
    @ResponseBody
    public String getMessageConsultChargeInfo(Long doctorId, Long patientId) {
        LOGGER.info("获取医生对患者设置图文咨询收费信息，参数：doctorId：{}; patientId:{}", doctorId, patientId);
        if (doctorId == null || patientId == null) {
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        Map<String, Object> retMap = new HashMap<>();
        try {
            // 获取医生对患者收费信息
            Integer price = this.drMessageConsultChargeService.getChargeById(doctorId, patientId);
            retMap.put("patientId", patientId);
            retMap.put("doctorId", doctorId);
            retMap.put("price", price);
        } catch (Exception e) {
            LOGGER.error("获取医生对患者设置图文咨询收费信息，参数：doctorId：{}; patientId:{}", doctorId, patientId);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS, retMap);
    }

    /**
     * 设置图文咨询收费价格
     * DrMessageConsultChargeController.setting()
     * @Author guoyongxiang
     * @Date 2017年4月2日
     * @since 2.7.0
     * @param doctorId
     * @param charge
     * @param selectedAll
     * @param groupIds
     * @param patientIds
     * @return
     */
    @ApiIgnore
    @ResponseBody
    @RequestMapping("setting")
    public String setting(Long doctorId, Integer charge, Integer selectedAll, String groupIds, String patientIds) {
        LOGGER.info("setting start. doctorId {}, charge {}, selectedAll {}, groupIds {}, patientIds {}", doctorId, charge, selectedAll, groupIds,
                patientIds);
        long start = System.currentTimeMillis();

        LimitValueVO limitValueVO = LimitValueConfig.getLimitConfig();
        Integer maxCharge = limitValueVO.getMessageChargeAmount().getMax();
        Integer minCharge = limitValueVO.getMessageChargeAmount().getMin();
        minCharge = minCharge == null ? 0 : minCharge;
        if (charge < minCharge || charge > maxCharge || selectedAll == null) {
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }


        //改为免费问诊清除会话通道 key
        if (charge == 0){
            try {
                drMessageConsultChargeService.deleteConsultAllowed(doctorId, selectedAll, groupIds, patientIds);
            } catch (BusinessException e) {
                LOGGER.error("清除会话通道 key 异常 doctorId {} , e {}", doctorId, e);
                return PublicService.returnValue(ExceptionCodes.FAILED);
            }
        }

        try {
            this.drMessageConsultChargeService.saveCharge(doctorId, charge, selectedAll, groupIds, patientIds);
        } catch (BusinessException e) {
            LOGGER.warn("设置患者图文咨询收费价格失败 doctorId {}, msg {} ", doctorId, e.getMessage());
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("设置患者图文咨询收费价格异常 doctorId {} , e {}", doctorId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        LOGGER.info("setting end. cost:{}. doctorId {}", System.currentTimeMillis() - start, doctorId);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * 根据医生ID获取患者分组
     * DrMessageConsultChargeController.getPatientGroups()
     * @Author guoyongxiang
     * @Date 2017年4月2日
     * @since 2.7.0
     * @param doctorId
     * @return
     */
    @ApiIgnore
    @ResponseBody
    @RequestMapping("patient/groups")
    public String getPatientGroups(Long doctorId) {
        LOGGER.info("getPatientGroups start. doctorId {}", doctorId);
        long start = System.currentTimeMillis();

        List<PatientGroupVo> groupVO = null;

        try {
            groupVO = this.drMessageConsultChargeService.getPatientGroups(doctorId);
        } catch (Exception e) {
            LOGGER.error("获取患者分组列表异常 doctorId {}", doctorId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        LOGGER.info("getPatientGroups end. cost:{}. doctorId {}", System.currentTimeMillis() - start, doctorId);
        return PublicService.returnValue(ExceptionCodes.SUCCESS, groupVO);
    }

    /**
     * 根据分组ID获取组内患者列表
     * DrMessageConsultChargeController.getPatients()
     *
     * @param groupId
     * @param doctorId
     * @return
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年4月2日
     * @since 2.7.0
     */
    @ApiOperation(value = "图文咨询患者分组详情", notes = "根据分组ID查询图文咨询患者分组详情列表", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "分组ID", required = true, dataType = "long", paramType = "query")})
    @ResponseBody
    @RequestMapping(value = "patients")
    public ResponseVO<List<ConsultChargePatientGroupDetailVO>> getPatients(Long groupId, Long doctorId, @RequestParam(required = false) Integer setStatus) throws Exception {
        LOGGER.info("getPatients start. groupId {}, doctorId {} setStatus：{}", groupId, doctorId, setStatus);
        if (groupId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        long start = System.currentTimeMillis();

        List<ConsultChargePatientGroupDetailVO> groupPatientVO = this.drMessageConsultChargeService.getPatientsByGroupId(groupId, doctorId, setStatus);

        LOGGER.info("getPatients end. cost:{}. doctorId {}", System.currentTimeMillis() - start, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, groupPatientVO);
    }
}
