package com.naiterui.ehp.bs.cms.modules.supervision.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.supervision.service.SuperOnceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description:
 */
@Slf4j
@RestController
@RequestMapping("supervision")
public class SuperOnceController {
    @Autowired
    private SuperOnceService superOnceService;
    
    @SysLog("机构诊疗业务备案接口")
    @GetMapping("/openOrganBusiness")
    public ResponseEntity openOrganBusiness() {
        return superOnceService.openOrganBusiness();
    }

    @SysLog("医师诊疗业务开通接口")
    @GetMapping("/openDoctorBusiness")
    public ResponseEntity openDoctorBusiness(String doctorID,String doctorName,String doctorCertID) {
        return superOnceService.openDoctorBusiness(doctorID, doctorName, doctorCertID);
    }

    @SysLog("诊疗科目开通备案接口")
    @GetMapping("/openOrganSubject")
    public ResponseEntity openOrganSubject() {
        return superOnceService.openOrganSubject();
    }

    @SysLog("药师诊疗业务开通接口")
    @GetMapping("/openPharmacistBusiness")
    public ResponseEntity openPharmacistBusiness(String doctorID,String doctorName,String doctorCertID) {
        return superOnceService.openPharmacistBusiness(doctorID,doctorName,doctorCertID);
    }

    @SysLog("互联网医院用户协议推送接口")
    @GetMapping("/pushUserAgreement")
    public ResponseEntity pushUserAgreement() {
        return superOnceService.pushUserAgreement();
    }
}