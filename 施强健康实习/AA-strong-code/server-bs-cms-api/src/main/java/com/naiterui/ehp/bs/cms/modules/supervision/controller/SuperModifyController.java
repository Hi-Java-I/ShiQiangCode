package com.naiterui.ehp.bs.cms.modules.supervision.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.supervision.service.SuperModifyService;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.DrugCategoryReq;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.RecordInfoBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/13
 * @Description:
 */
@Slf4j
@RestController
@RequestMapping("supervision")
public class SuperModifyController {
    @Autowired
    private SuperModifyService superModifyService;
    
    @SysLog("机构数据创建和修改操作")
    @GetMapping("/uploadUnitIndicators")
    public ResponseEntity uploadUnitIndicators() {
        return superModifyService.uploadUnitIndicators();
    }
    
    @SysLog("诊疗科室数据首次上传后，后续存在科室信息增加、修改操作后，需要及时上传")
    @GetMapping("/uploadDeptIndicators")
    public ResponseEntity uploadDeptIndicators() {
        return superModifyService.uploadDeptIndicators();
    }
    
    @SysLog("机构数据首次上传后，后续存在医疗人员信息增加、修改操作后")
    @GetMapping("/uploadDoctorIndicators")
    public ResponseEntity uploadDoctorIndicators(RecordInfoBO recordInfo) {
        return superModifyService.uploadDoctorIndicators(recordInfo);
    }
    
    @SysLog("向互联网医院监管平台推送医院允许开单的在线处方药品目录信息 使-用")
    @PostMapping("/uploadDrugCatalogue")
    public ResponseEntity uploadDrugCatalogue(@RequestBody List<DrugCategoryReq> list) {
        return superModifyService.uploadDrugCatalogue(list);
    }
    
    @SysLog("各互联网医院，线上处方配送药企（店）信息进行推送上传")
    @GetMapping("/uploadDistributionEnterprises")
    public ResponseEntity uploadDistributionEnterprises() {
        return superModifyService.uploadDistributionEnterprises();
    }
    
}