package com.naiterui.ehp.bs.patient.controller;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IDrStarInfoService;
import com.naiterui.ehp.bs.patient.service.IInitDataService;
import com.naiterui.ehp.bs.patient.service.IPatientDoctorService;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.vo.activity.ActMessageVO;
import com.naiterui.ehp.bs.patient.vo.common.InitDataVO;
import com.naiterui.ehp.bs.patient.vo.doctor.StarInfoVO;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.service.impl.WebAuthorizeApiServiceImpl;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class IndexController {

    private static final Logger LOGGER = LoggerFactory.getLogger(IndexController.class);

    @Autowired
    private IDrStarInfoService drStarInfoService;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private IInitDataService initDataService;

    @Autowired
    private IPatientDoctorService patientDoctorService;

    @Autowired
    private WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl;

    @Autowired
    private ICustomMsgApiService customMsgApiService;

    @Autowired
    private IPatientDao patientDao;
    
    /**
     * 首页数据
     * IndexController.index()
     * @Author YongYang
     * @Date 2016年7月21日
     * @since 1.0.0
     * @param patientId
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/index")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String index(Long patientId) {
        try {
            LOGGER.info("-----------IndexController Method Index PatientId：{}", patientId);
            if (patientId == null) {
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            Map<String, Object> data = new HashMap<>();
            List<StarInfoVO> starInfoVos = this.drStarInfoService.findDrStarInfo(1);
            data.put("infos", starInfoVos);
            List<BigInteger> num = this.patientService.getPersonalIds(patientId);
            Long firstDoctorId = this.patientDoctorService.getFirstDoctorByPatient(patientId);
            data.put("firstDoctorId", firstDoctorId);
            if (num == null || num.isEmpty()) {
                data.put("personal", 0);
            } else {
                data.put("personal", 1);
            }

            return PublicService.returnValue(ExceptionCodes.SUCCESS, data);
        } catch (Exception e) {
            e.printStackTrace();
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 获取系统时间和活动文案
     */
    @ResponseBody
    @RequestMapping(value = "/message")
    public ResponseVO<ActMessageVO> actMessage() {
        Long currentTime = System.currentTimeMillis();
        ActMessageVO messageVO = new ActMessageVO(currentTime, "");

        String startTime = ConfigUtil.getString("activity.remind.starttime");
        String endTime = ConfigUtil.getString("activity.remind.endtime");
        String current = DateUtil.getCurrentFormatDateTime();
        if (DateUtil.compareDate(current, startTime, DateUtil.DATE_TIME_FORMAT) == 1
                && DateUtil.compareDate(endTime, current, DateUtil.DATE_TIME_FORMAT) == 1) {
            messageVO.setContent(ConfigUtil.getString("activity.remind.info"));
        }
        return PublicService.returnResponseVO(messageVO);
    }

    /**
     * 启动初始化数据
     * IndexController.initData()
     * @Author YongYang
     * @Date 2016年7月21日
     * @since 1.0.0
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/initData")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String initData() {
        try {
            InitDataVO initDataVO = this.initDataService.getInitData();
            return PublicService.returnValue(ExceptionCodes.SUCCESS, initDataVO);
        } catch (Exception e) {
            e.printStackTrace();
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }
}
