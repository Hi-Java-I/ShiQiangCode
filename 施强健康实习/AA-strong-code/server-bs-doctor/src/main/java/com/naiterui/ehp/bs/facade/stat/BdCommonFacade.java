package com.naiterui.ehp.bs.facade.stat;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BdCommonFacade {
    /**
     * 调用大数据接口对应的域名
     */
    @Value("${bigdata.stat.request.url}")
    public String reqDomain;

    /**
     * BD工作台1.3
     */
    @Value("${bd.workbench.app.appid}")
    public String appId;
}
