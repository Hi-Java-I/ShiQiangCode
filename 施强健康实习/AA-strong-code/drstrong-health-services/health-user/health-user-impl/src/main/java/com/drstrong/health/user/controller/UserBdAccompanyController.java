package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.drstrong.health.user.handler.CommonBdAccompanyDealHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/user/accompany")
public class UserBdAccompanyController {

    @Resource
    private CommonBdAccompanyDealHandler commonBdAccompanyDealHandler;

    /**
     * 根据手机号和医生id获取患者陪诊信息填充患者实名信息
     *
     * @param req
     * @return
     */
    @PostMapping("/getPatientAccompanyInfo")
    public BdAccompanyQueryRes getPatientAccompanyInfo(@RequestBody BdAccompanyQueryReq req) {
        return commonBdAccompanyDealHandler.getPatientAccompanyInfo(req);
    }

    /**
     * 【患者小程序端】获取陪诊信息
     *
     * @param req
     * @return
     */
    @PostMapping("/getPatientAccompanyInfoFromMini")
    public Result<BdAccompanyQueryRes> getPatientAccompanyInfoFromMini(@RequestBody BdAccompanyQueryReq req) {
        return commonBdAccompanyDealHandler.getPatientAccompanyInfoFromMini(req, UserUtil.getUserId());
    }

    /**
     * 确认预病历同步备注信息
     *
     * @param bdAccompanyExtInfoVOList
     * @return
     */
    @PostMapping("/syncRemarkFromRecom")
    public Result<Void> syncRemarkFromRecom(@RequestBody List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList) {
        return commonBdAccompanyDealHandler.syncRemarkFromRecom(bdAccompanyExtInfoVOList);
    }
}
