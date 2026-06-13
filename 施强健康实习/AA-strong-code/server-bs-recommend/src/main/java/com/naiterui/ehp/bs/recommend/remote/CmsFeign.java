package com.naiterui.ehp.bs.recommend.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;

//@FeignClient(name = "health-cms", url = "${ehp.domain.cmsapi}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.CMS, configuration = FeignConfiguration.class)
@Deprecated
public interface CmsFeign {
//已迁移到售后服务
//    @GetMapping("postsale/order/prescriplist")
//    List<OrderInfoVO> prescriptList(@RequestParam("recomId") Long recomId, @RequestParam("recomType") Integer recomType) ;

//已迁移到售后服务
//    @GetMapping("postsale/order/prescripsales")
//    List<PostSaleRelatedVO> prescripSalesList(@RequestParam("recomId") Long recomId, @RequestParam("recomType") Integer recomType) ;

    //已迁移到商品服务
//    @PostMapping("wms/medicine/sku/getskuNumber")
//    List<Map<Long,String>> getskuNumber(@RequestBody Set<Long> skuIds, @RequestParam("recomType")  Integer recomType) ;
}
