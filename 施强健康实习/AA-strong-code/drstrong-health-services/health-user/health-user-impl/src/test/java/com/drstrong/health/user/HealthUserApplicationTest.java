package com.drstrong.health.user;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.http.HttpUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.entity.UcPatientAccountTypeInfoEntity;
import com.drstrong.health.user.service.ucenter.IUcPatientAccountTypeInfoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class HealthUserApplicationTest {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private IUcPatientAccountTypeInfoService ucPatientAccountTypeInfoService;

    @Test
    public void testPatientAccountType() {
        UcPatientAccountTypeInfoEntity entity = new UcPatientAccountTypeInfoEntity();
        entity.setUcUserId(1L).setAccountType(1).setPlatformId("9").setId(6L);
        boolean b = ucPatientAccountTypeInfoService.saveOrUpdate(entity);
        /*boolean c = ucPatientAccountTypeInfoService.saveOrUpdate(entity, new LambdaQueryWrapper<UcPatientAccountTypeInfoEntity>()
                .eq(UcPatientAccountTypeInfoEntity::getUcUserId, entity.getUcUserId())
                .eq(UcPatientAccountTypeInfoEntity::getAccountType, entity.getAccountType())
                .eq(UcPatientAccountTypeInfoEntity::getPlatformId, entity.getPlatformId())
        //        .set(UcPatientAccountTypeInfoEntity::getChangedBy, 1L)
        );*/
        System.out.println(b);
    }

    @Test
    public void testGetUnionId() {
        String result = HttpUtil.get("http://www.baidu.com", CharsetUtil.CHARSET_UTF_8);
        System.out.println(result);
    }

    @Test
    public void testRedis() {
        boolean flag = redisUtils.set("test", "marszhang");
        System.out.println("flag = " + flag);

        Object test = redisUtils.get("test");
        System.out.println(test);
    }

}
