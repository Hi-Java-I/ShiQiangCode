package com.drstrong.health.third.party.tax.service;

import com.drstrong.health.third.party.tax.linlong.dto.request.LinLongRequest;
import com.drstrong.health.third.party.tax.linlong.utils.LinLongRequestUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 15:17
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class LinLongRequestUtilsTest {

    @Resource
    private LinLongRequestUtils linLongRequestUtils;


    @Test
    public void test() {
        LinLongRequest linLongRequest = new LinLongRequest();
        linLongRequest.setUrl("http://linggongapi.linlongyun.site/park/query");
        linLongRequestUtils.execute(linLongRequest, true);
    }
}
