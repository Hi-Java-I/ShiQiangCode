package com.naiterui.ehp.bs.patient.mapper;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.ImAdminEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.patient.config.BindDoctorHelpMsgConfig;
import com.naiterui.ehp.bs.patient.config.FiveMsg;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.*;

import static junit.framework.TestCase.assertEquals;

@SpringBootTest
@RunWith(SpringRunner.class)
public class PatientMapperTest {
    private static final String DATA_FORMAT = "YYYY-MM-dd HH:mm:ss";

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private BindDoctorHelpMsgConfig bindDoctorHelpMsgConfig;

    private Patient patient;

    @Before
    public void mockData() {
        // Arrange
        patient = new Patient();
        patient.setPartyUserId(123456L);
        patient.setOpenId("test_open_id");
        patient.setUnionId("test_union_id");
        patient.setAppOpenId("test_app_openId");
        patient.setName("test");
        patient.setStatus(0);
        patient.setGender(0);
        patient.setAge(18);
        patient.setCityId(1);
        patient.setPhone("17858661600");
        patient.setToken("test_token");
        patient.setHeight(170);
        patient.setWeight(160);
        patient.setCreateAt(DateUtil.parse("2022-03-15 17:44:35", DATA_FORMAT));
        patient.setHeadUrl("http://www.baidu.com");
        patient.setAccountStatus(0);
        patient.setNickName("testNickName");
        patient.setMaritalStatus((short) 0);
        patient.setRecomDoctor(0L);
        patient.setOldId(0);
        patient.setLabelType(0);
        patient.setRegistSource(0);
        patient.setCancel(0);
        patient.setCancelAt(DateUtil.parse("2022-03-15 17:44:35", DATA_FORMAT));
        patient.setType(0);
        patient.setFirstCaseTag(0);
        patient.setDeviceSN("test");
        patient.setModel("test_model");
        patient.setIp("127.0.0.1");
        patient.setLoginAddr("浙江省");
        patient.setIdCard("331183199706210833");
        patient.setBirthday(DateUtil.parse("2022-03-15 17:44:35", DATA_FORMAT));
        patient.setChangedAt(DateUtil.parse("2022-03-15 17:44:35", DATA_FORMAT));
        patient.setAgencyId(1);
        patient.setUcUserId(6565656565L);
        patient.setEncryptMobile(patient.getPhone());
        patient.setEncryptIdCard(patient.getIdCard());

        // Act
        patientMapper.insert(patient);
    }

    @After
    public void delData() {
        // Act
        patientMapper.deleteById(patient.getId());
    }

    @Test
    public void testGetPatientByOpenId() {
        // Act
        Patient result = patientMapper.getPatientByOpenId(patient.getOpenId());

        // Assert
        assertSelect(result);
    }

    @Test
    public void testGetPatientByUnionId() {
        // Act
        Patient result = patientMapper.getPatientByUnionId(patient.getUnionId());

        // Assert
        assertSelect(result);
    }

    @Test
    public void testGetByPhone() {
        // Act
        Patient result = patientMapper.getByPhone(patient.getPhone());

        // Assert
        assertSelect(result);
    }

    @Test
    public void testGetByPhoneAndAgencyId() {
        // Act
        Patient result = patientMapper.getByPhoneAndAgencyId(patient.getPhone(), patient.getAgencyId());

        // Assert
        assertSelect(result);
    }

    @Test
    public void testGetPatientByUcUserId() {
        // Act
        Patient result = patientMapper.getPatientByUcUserId(patient.getUcUserId());

        // Assert
        assertSelect(result);
    }

    @Test
    public void testGetPatientByUcUserIdAndAgencyId() {
        // Act
        Patient result = patientMapper.getPatientByUcUserIdAndAgencyId(patient.getUcUserId(), patient.getAgencyId());

        // Assert
        assertSelect(result);
    }

    private void assertSelect(Patient result) {
        assertEquals(result.getPartyUserId(), patient.getPartyUserId());
        assertEquals(result.getOpenId(), patient.getOpenId());
        assertEquals(result.getUnionId(), patient.getUnionId());
        assertEquals(result.getAppOpenId(), patient.getAppOpenId());
        assertEquals(result.getName(), patient.getName());
        assertEquals(result.getStatus(), patient.getStatus());
        assertEquals(result.getGender(), patient.getGender());
        assertEquals(result.getAge(), patient.getAge());
        assertEquals(result.getCityId(), patient.getCityId());
        assertEquals(result.getPhone(), patient.getPhone());
        assertEquals(result.getToken(), patient.getToken());
        assertEquals(result.getHeight(), patient.getHeight());
        assertEquals(result.getWeight(), patient.getWeight());
        assertEquals(DateUtil.format(result.getCreateAt(), DATA_FORMAT), DateUtil.format(patient.getCreateAt(), DATA_FORMAT));
        assertEquals(result.getHeadUrl(), patient.getHeadUrl());
        assertEquals(result.getAccountStatus(), patient.getAccountStatus());
        assertEquals(result.getNickName(), patient.getNickName());
        assertEquals(result.getMaritalStatus(), patient.getMaritalStatus());
        assertEquals(result.getRecomDoctor(), patient.getRecomDoctor());
        assertEquals(result.getOldId(), patient.getOldId());
        assertEquals(result.getLabelType(), patient.getLabelType());
        assertEquals(result.getRegistSource(), patient.getRegistSource());
        assertEquals(result.getCancel(), patient.getCancel());
        assertEquals(DateUtil.format(result.getCancelAt(), DATA_FORMAT), DateUtil.format(patient.getCancelAt(), DATA_FORMAT));
        assertEquals(result.getType(), patient.getType());
        assertEquals(result.getFirstCaseTag(), patient.getFirstCaseTag());
        assertEquals(result.getDeviceSN(), patient.getDeviceSN());
        assertEquals(result.getModel(), patient.getModel());
        assertEquals(result.getIp(), patient.getIp());
        assertEquals(result.getLoginAddr(), patient.getLoginAddr());
        assertEquals(result.getIdCard(), patient.getIdCard());
        assertEquals(DateUtil.format(result.getBirthday(), DATA_FORMAT), DateUtil.format(patient.getBirthday(), DATA_FORMAT));
        assertEquals(DateUtil.format(result.getChangedAt(), DATA_FORMAT), DateUtil.format(patient.getChangedAt(), DATA_FORMAT));
        assertEquals(result.getAgencyId(), patient.getAgencyId());
        assertEquals(result.getUcUserId(), patient.getUcUserId());
        assertEquals(result.getEncryptMobile(), patient.getPhone());
        assertEquals(result.getEncryptIdCard(), patient.getIdCard());
    }

    @Test
    public void testLocalDate() {
        LocalDateTime now = LocalDateTime.of(2023,2,28, 9, 30);

        System.out.println("now："+now);
        LocalDateTime secondTen = now.plus(1L, ChronoUnit.DAYS).withHour(10)
                .withMinute(0);
        System.out.println("secondTen："+secondTen);

        LocalDateTime eigtheen = now.plus(0L, ChronoUnit.DAYS).withHour(18)
                .withMinute(0);

        System.out.println("eigtheen："+eigtheen);
        Duration between1 = LocalDateTimeUtil.between(now, secondTen);
        Duration between2 = LocalDateTimeUtil.between(now, eigtheen);
        long delaySeconds1 = between1.getSeconds();
        long delaySeconds2 = between2.getSeconds();

        System.out.println("delaySeconds1："+delaySeconds1);
        System.out.println("delaySeconds2："+delaySeconds2);
    }

    @Test
    public void testSendHelloToGroupFive() {
        List<FiveMsg> msgList =bindDoctorHelpMsgConfig.getFiveInformationContentList();
        List<FiveMsg> msgToBdList = bindDoctorHelpMsgConfig.getFiveInformationContentListToBD();
        List<FiveMsg> msgToDaList = bindDoctorHelpMsgConfig.getFiveInformationContentListToDa();
        List<FiveMsg> msgToDoctorList = bindDoctorHelpMsgConfig.getFiveInformationContentListToDoctor();
        String msg =bindDoctorHelpMsgConfig.getFiveInformationMsg();
        Map<String, Object> map = new HashMap<>();
        map.put("msg", msg);
        map.put("msgList", JSONUtil.toJsonStr(msgList));
        map.put("phoneNumber", bindDoctorHelpMsgConfig.getPhone());
        map.put("toBD",JSONUtil.toJsonStr(msgToBdList));
        map.put("toDoctor",JSONUtil.toJsonStr(msgToDoctorList));
        map.put("toDa",JSONUtil.toJsonStr(msgToDaList));
        map.put("doctorId",1002668);
        map.put("ucDoctorId",6047578);
        map.put("doctorName","测试.董桂花");

        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setMsgType(MsgTypeEnum.CARD_MESSAGE.getBusinessType());
        directedMessageDTO.setFromType(UserTypeEnum.PATIENT);
        directedMessageDTO.setTo("282816693731329");
        directedMessageDTO.setFrom(ImAdminEnum.EM_ADMIN.getValue());
        List<String> users = new ArrayList<>();
        //发送给患者
        users.add(UserUtil.getEmUserId(patient.getUcUserId(), UserTypeEnum.PATIENT));
        directedMessageDTO.setUsers(users);
        List<String> fakeDirectUsers = new ArrayList<>();
        fakeDirectUsers.add(UserUtil.getEmUserId(6047578L, UserTypeEnum.DOCTOR));
        directedMessageDTO.setFakeDirectUsers(fakeDirectUsers);
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        map.putAll(settingBodyMap);
        directedMessageDTO.setData(map);
        directedMessageDTO.setImVisibleSetting(bindDoctorHelpMsgConfig.getFiveInformationMsgVisibleSetting());
        directedMessageDTO.setImRedDotReminderSetting(bindDoctorHelpMsgConfig.getFiveInformationMsgRedDotReminderSetting());
        System.out.println(directedMessageDTO);
    }

    private Map<String, Object> buildSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                Pair.of("VisibleSetting", bindDoctorHelpMsgConfig.getFiveInformationMsgVisibleSetting()),
                Pair.of("RedDotReminderSetting", bindDoctorHelpMsgConfig.getFiveInformationMsgRedDotReminderSetting())
        );
    }
}
