package com.drstrong.health.user.cache;

import com.drstrong.health.user.domain.source.UcUserSourceInfo;
import com.drstrong.health.user.properties.usercenter.UcUserSourceProperties;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import static org.hibernate.validator.internal.util.Contracts.assertTrue;

@SpringBootTest
@RunWith(SpringRunner.class)
public class UcUserSourceCacheManagerTest {
    @Autowired
    private UcUserSourceCacheManager ucUserSourceCacheManager;
    @Autowired
    private UcUserSourceProperties ucUserSourceProperties;

    @Test
    public void test() {
        // Arrange
        UcUserSourceInfo ucUserSourceInfo = new UcUserSourceInfo();
        ucUserSourceInfo.setInviteeUnionId("123");
        ucUserSourceCacheManager.setInfo(ucUserSourceInfo);

        // Assert
        Long ttl = ucUserSourceCacheManager.ttl("123");

        assertTrue(ttl <= ucUserSourceProperties.getRegisterRecordExpire(), "");
    }
}
