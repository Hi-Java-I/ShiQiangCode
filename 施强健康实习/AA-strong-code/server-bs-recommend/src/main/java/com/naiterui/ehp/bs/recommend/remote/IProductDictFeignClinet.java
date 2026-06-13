package com.naiterui.ehp.bs.recommend.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.product.model.dto.DictDTO;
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
@FeignClient(name = ServiceNameConstants.PRODUCT)
public interface IProductDictFeignClinet {

    @GetMapping("/getDictByType")
    List<DictDTO> getDictByType(@RequestParam("dictType") String dictType);

}
