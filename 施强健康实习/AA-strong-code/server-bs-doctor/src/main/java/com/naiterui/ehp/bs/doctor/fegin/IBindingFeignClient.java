package com.naiterui.ehp.bs.doctor.fegin;

import cn.strong.common.base.Result;
import com.naiterui.ehp.bs.doctor.utils.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/huihui/bd")
@FeignClient(name = "binding", url = "${crm.baseUrl}", configuration = FeignConfig.class)
public interface IBindingFeignClient {

    @PostMapping("/manage/addDoctor")
    Result addDoctor(@RequestParam("bindUserId") Integer bindUserId,
                     @RequestParam("createdBy") Integer createdBy,
                     @RequestParam("ownerId") Integer ownerId,
                     @RequestParam("staffSn") String staffSn);

}
