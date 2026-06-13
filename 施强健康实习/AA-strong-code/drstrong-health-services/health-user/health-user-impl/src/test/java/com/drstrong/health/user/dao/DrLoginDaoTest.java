package com.drstrong.health.user.dao;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.user.entity.DrLoginEntity;
import com.drstrong.health.user.service.doctor.IDrLoginService;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@RunWith(SpringRunner.class)
public class DrLoginDaoTest {
    private static final String DATA_FORMAT = "YYYY-MM-dd HH:mm:ss";
    @Resource
    private DrLoginDao drLoginDao;

    @Resource
    private IDrLoginService drLoginService;

    DrLoginEntity drLoginEntity;

    private DateTime dateTime;

    @Before
    public void mockData() {
        // Arrange
        dateTime = DateUtil.parse("2022-03-15 17:44:35", DATA_FORMAT);
        drLoginEntity = new DrLoginEntity();
        drLoginEntity.setId(-1L);
        drLoginEntity.setPhoneNum("13000000000");
        drLoginEntity.setPassword("test_union_id");
        drLoginEntity.setInviterCode("SD");
        drLoginEntity.setType(0);
        drLoginEntity.setRelationId(1L);
        drLoginEntity.setSalt("test");
        drLoginEntity.setRecommCode("1231");
        drLoginEntity.setLastLoginTime(dateTime);
        drLoginEntity.setToken("sadsada");
        drLoginEntity.setDeviceSn("sdasd");
        drLoginEntity.setModel("iphone");
        drLoginEntity.setIp("127.0.0.1");
        drLoginEntity.setLoginAddr("zj");
        drLoginEntity.setLastPwdModify(dateTime);
        drLoginEntity.setCreatedBy("admin");
        drLoginEntity.setChangedBy("admin");
        drLoginEntity.setRegType(1);
        drLoginEntity.setEncryptMobile(drLoginEntity.getPhoneNum());
        drLoginEntity.setUcUserId(12123L);
        drLoginEntity.setChangedAt(dateTime);
        drLoginEntity.setCreatedAt(dateTime);

        // Act
        drLoginDao.insert(drLoginEntity);
    }

    @After
    public void delData() {
        // Act
        drLoginDao.deleteById(drLoginEntity.getId());
    }

    @Test
    public void testGetById_saveOrUpdate() {
        // Act
        DrLoginEntity result = drLoginDao.selectById(drLoginEntity.getId());

        // Assert
        assertEquals(result.getId(), drLoginEntity.getId());
        assertEquals(result.getPhoneNum(), drLoginEntity.getPhoneNum());
        assertEquals(result.getPassword(), drLoginEntity.getPassword());
        assertEquals(result.getInviterCode(), drLoginEntity.getInviterCode());
        assertEquals(result.getType(), drLoginEntity.getType());
        assertEquals(result.getRelationId(), drLoginEntity.getRelationId());
        assertEquals(result.getSalt(), drLoginEntity.getSalt());
        assertEquals(result.getRecommCode(), drLoginEntity.getRecommCode());
        assertEquals(result.getLastLoginTime(), drLoginEntity.getLastLoginTime());
        assertEquals(result.getToken(), drLoginEntity.getToken());
        assertEquals(result.getDeviceSn(), drLoginEntity.getDeviceSn());
        assertEquals(result.getModel(), drLoginEntity.getModel());
        assertEquals(result.getIp(), drLoginEntity.getIp());
        assertEquals(result.getLoginAddr(), drLoginEntity.getLoginAddr());
        assertEquals(result.getLastPwdModify(), drLoginEntity.getLastPwdModify());
        assertEquals(result.getCreatedBy(), drLoginEntity.getCreatedBy());
        assertEquals(result.getChangedBy(), drLoginEntity.getChangedBy());
        assertEquals(result.getRegType(), drLoginEntity.getRegType());
        assertEquals(result.getEncryptMobile(), drLoginEntity.getPhoneNum());
        assertEquals(result.getUcUserId(), drLoginEntity.getUcUserId());
        assertEquals(result.getChangedAt(), drLoginEntity.getChangedAt());
        assertEquals(result.getCreatedAt(), drLoginEntity.getCreatedAt());

        // Arrange
        result.setPhoneNum("17001010101");

        // Act
        drLoginService.saveOrUpdate(result);
        DrLoginEntity result2 = drLoginService.getById(result.getId());

        // Assert
        assertEquals(result.getPhoneNum(), result2.getEncryptMobile());
    }

    @Test
    public void test() {
        DrLoginEntity drLogin = drLoginService.getById(12);
        drLogin.setPhoneNum("17858661647");
        drLogin.setToken(CharSequenceUtil.EMPTY);
        drLogin.setChangedAt(new Date());
        drLoginService.saveOrUpdate(drLogin);
    }
}
