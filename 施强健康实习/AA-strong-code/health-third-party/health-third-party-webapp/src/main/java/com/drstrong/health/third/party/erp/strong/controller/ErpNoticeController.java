package com.drstrong.health.third.party.erp.strong.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.enums.OrgBusinessTypeEnum;
import com.drstrong.health.finance.model.request.OrgChangeRequest;
import com.drstrong.health.third.party.erp.strong.service.IErpNoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/7 20:21
 */
@RestController
@RequestMapping("/notice/erp")
@Slf4j
public class ErpNoticeController {

    @Resource
    private IErpNoticeService erpNoticeService;

    @RequestMapping("/employeeOrganization/change")
    public Result<Void> employeeOrganizationChange(@RequestBody OrgChangeRequest orgChangeRequest) {
        log.info("接收到中台组织架构变动事件，事件类型：{}-{}， 事件参数：{}", OrgBusinessTypeEnum.getDescriptionByValue(orgChangeRequest.getBusinessType()), orgChangeRequest.getBusinessType(), orgChangeRequest);
        erpNoticeService.employeeOrganizationChange(orgChangeRequest);
        return Result.success();
    }
}
