package com.drstrong.health.uaa.mapper;

import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.uaa.domain.UcUser;
import com.drstrong.health.user.enums.AccountStatusEnum;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@RunWith(SpringRunner.class)
public class UcUserMapperTest {
    @Resource
    private UcUserMapper ucUserMapper;

    private UcUser ucUser;

    @Before
    public void mockData() {
        // Arrange
        ucUser = new UcUser();
        ucUser.setId(-1L);
        ucUser.setMobile("13000000000");
        ucUser.setUnionId("test_union_id");
        ucUser.setDelFlag(YesNoEnum.NO.getValue());
        ucUser.setHeadUrl("test");
        ucUser.setGender(0);
        ucUser.setNickname("test");
        ucUser.setAccountStatus(AccountStatusEnum.ENABLE.getValue());
        ucUser.setCreatedAt(LocalDateTime.now());
        ucUser.setChangedAt(LocalDateTime.now());
        ucUser.setCreatedBy(GlobalConstant.ADMIN);
        ucUser.setChangedBy(GlobalConstant.ADMIN);
        ucUser.setIdCard("310000190001010802");
        ucUser.setEncryptMobile(ucUser.getMobile());
        ucUser.setEncryptIdCard(ucUser.getIdCard());

        // Act
        ucUserMapper.insert(ucUser);
    }

    @After
    public void delData() {
        // Act
        ucUserMapper.deleteById(ucUser.getId());
    }

    @Test
    public void testSelectByMobile() {
        // Arrange
        String mobile = ucUser.getMobile();

        // Act
        UcUser result1 = ucUserMapper.selectByMobile(mobile);

        // Assert
        assertEquals(this.ucUser.getMobile(), result1.getMobile());
        assertEquals(this.ucUser.getUnionId(), result1.getUnionId());
        assertEquals(this.ucUser.getDelFlag(), result1.getDelFlag());
        assertEquals(this.ucUser.getHeadUrl(), result1.getHeadUrl());
        assertEquals(this.ucUser.getGender(), result1.getGender());
        assertEquals(this.ucUser.getNickname(), result1.getNickname());
        assertEquals(this.ucUser.getAccountStatus(), result1.getAccountStatus());
        assertEquals(this.ucUser.getChangedBy(), result1.getChangedBy());
        assertEquals(this.ucUser.getCreatedBy(), result1.getCreatedBy());
        assertEquals(this.ucUser.getIdCard(), result1.getIdCard());
        assertEquals(this.ucUser.getIdCard(), result1.getEncryptIdCard());
        assertEquals(this.ucUser.getMobile(), result1.getEncryptMobile());
    }

    @Test
    public void testSelectByMobileAndUnionId() {
        // Arrange
        String mobile = ucUser.getMobile();
        String unionId = ucUser.getUnionId();

        // Act
        UcUser result1 = ucUserMapper.selectByMobileAndUnionId(mobile, unionId);

        // Assert
        assertEquals(this.ucUser.getMobile(), result1.getMobile());
        assertEquals(this.ucUser.getUnionId(), result1.getUnionId());
        assertEquals(this.ucUser.getDelFlag(), result1.getDelFlag());
        assertEquals(this.ucUser.getHeadUrl(), result1.getHeadUrl());
        assertEquals(this.ucUser.getGender(), result1.getGender());
        assertEquals(this.ucUser.getNickname(), result1.getNickname());
        assertEquals(this.ucUser.getAccountStatus(), result1.getAccountStatus());
        assertEquals(this.ucUser.getChangedBy(), result1.getChangedBy());
        assertEquals(this.ucUser.getCreatedBy(), result1.getCreatedBy());
        assertEquals(this.ucUser.getIdCard(), result1.getIdCard());
        assertEquals(this.ucUser.getIdCard(), result1.getEncryptIdCard());
        assertEquals(this.ucUser.getMobile(), result1.getEncryptMobile());
    }
}
