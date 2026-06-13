//package com.drstrong.health.eventcenter.feign.product;
//
//import com.drstrong.health.common.constant.ServiceNameConstants;
//import com.drstrong.health.product.mq.model.product.StoreChangeEvent;
//import com.yomahub.tlog.core.mq.TLogMqWrapBean;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
///**
// *
// * @author gujiadi@cnstrong.cn
// * @date 2022/8/3
// */
//@FeignClient(name = ServiceNameConstants.PRODUCT)
//public interface ProductFeignClient {
//
//    @PostMapping(value = "/inner/mq/product/storeChange")
//    void storeChange(@RequestBody TLogMqWrapBean<StoreChangeEvent> tLogMqWrapBean);
//}
