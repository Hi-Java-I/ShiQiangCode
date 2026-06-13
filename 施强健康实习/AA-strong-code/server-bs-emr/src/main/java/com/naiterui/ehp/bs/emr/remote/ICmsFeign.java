package com.naiterui.ehp.bs.emr.remote;

import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Set;

@FeignClient(name = "health-cms", configuration = FeignConfiguration.class)
public interface ICmsFeign {

    @PostMapping("wms/medicine/sku/getskuNumber")
    List<Map<Long,String>> getskuNumber(@RequestBody Set<Long> skuIds, @RequestParam("recomType")  Integer recomType) ;

    @GetMapping("/inner/hospital/get/id")
    HospitalVO queryById(@RequestParam("id") Long id);
}
