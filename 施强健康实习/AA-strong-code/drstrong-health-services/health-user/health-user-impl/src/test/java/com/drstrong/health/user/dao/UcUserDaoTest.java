package com.drstrong.health.user.dao;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.AccountStatusEnum;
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
public class UcUserDaoTest {
    private static final String DATA_FORMAT = "YYYY-MM-dd HH:mm:ss";
    @Resource
    private UcUserDao userDao;

    UcUserEntity ucUser;

    private DateTime dateTime;

    @Before
    public void mockData() {
        // Arrange
        dateTime = DateUtil.parse("2022-03-15 17:44:35", DATA_FORMAT);
        ucUser = new UcUserEntity();
        ucUser.setId(-1L);
        ucUser.setMobile("13000000000");
        ucUser.setUnionId("test_union_id");
        ucUser.setDelFlag(YesNoEnum.NO.getValue());
        ucUser.setHeadUrl("test");
        ucUser.setGender(0);
        ucUser.setNickname("test");
        ucUser.setAccountStatus(AccountStatusEnum.ENABLE.getValue());
        ucUser.setCreatedAt(dateTime);
        ucUser.setChangedAt(dateTime);
        ucUser.setCreatedBy(GlobalConstant.ADMIN.intValue());
        ucUser.setChangedBy(GlobalConstant.ADMIN.intValue());
        ucUser.setIdCard("310000190001010802");
        ucUser.setEncryptMobile(ucUser.getMobile());
        ucUser.setEncryptIdCard(ucUser.getIdCard());

        // Act
        userDao.insert(ucUser);
    }

    @After
    public void delData() {
        // Act
        userDao.deleteById(ucUser.getId());
    }

    @Test
    public void testSelectByMobile() {
        // Act
        UcUserEntity result1 = userDao.selectByMobile(this.ucUser.getMobile());

        // Assert
        assertEquals(ucUser.getMobile(), result1.getMobile());
        assertEquals(ucUser.getUnionId(), result1.getUnionId());
        assertEquals(ucUser.getDelFlag(), result1.getDelFlag());
        assertEquals(ucUser.getHeadUrl(), result1.getHeadUrl());
        assertEquals(ucUser.getGender(), result1.getGender());
        assertEquals(ucUser.getNickname(), result1.getNickname());
        assertEquals(ucUser.getAccountStatus(), result1.getAccountStatus());
        assertEquals(ucUser.getChangedBy(), result1.getChangedBy());
        assertEquals(ucUser.getCreatedBy(), result1.getCreatedBy());
        assertEquals(ucUser.getIdCard(), result1.getIdCard());
        assertEquals(ucUser.getIdCard(), result1.getEncryptIdCard());
        assertEquals(ucUser.getMobile(), result1.getEncryptMobile());
    }

    @Test
    public void testSelectIdByMobile() {
        // Act
        Long result = userDao.selectIdByMobile(this.ucUser.getMobile());

        // Assert
        assertEquals(result, ucUser.getId());
    }
}
