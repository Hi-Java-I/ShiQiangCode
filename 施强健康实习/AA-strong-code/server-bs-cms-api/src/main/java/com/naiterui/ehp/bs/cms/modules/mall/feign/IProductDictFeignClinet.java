package com.naiterui.ehp.bs.cms.modules.mall.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.product.model.dto.DictDTO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * huangpeng
 * 2023/6/12 16:22
 */
@RequestMapping("/dict")
@FeignClient(name = ServiceNameConstants.PRODUCT, configuration = BusinessFeignClientsConfiguration.class)
public interface IProductDictFeignClinet {

    @GetMapping("/getDictByType")
    List<DictDTO> getDictByType(@RequestParam("dictType") String dictType);

}
