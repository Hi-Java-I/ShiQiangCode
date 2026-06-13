package com.naiterui.ehp.bs.cms.modules.taxation.feign;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bs.cms.modules.taxation.param.ContractManagementParam;
import com.naiterui.ehp.bs.cms.modules.taxation.vo.ContractDetailVO;
import com.naiterui.ehp.bs.cms.modules.taxation.vo.ContractManagementVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/7
 */
@FeignClient(name = ServiceNameConstants.HEALTH_FINANCE, configuration = FeignConfiguration.class)
public interface ITaxationFeignClient {

    @PostMapping("/inner/finance/contract/management/list")
    Page<ContractManagementVO> contractManagementList(@RequestBody ContractManagementParam param);

    @PostMapping("/inner/finance/contract/management/info")
    ContractDetailVO contractManagementInfo(@RequestParam("id") Long id);
}
