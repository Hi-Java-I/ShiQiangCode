//package com.drstrong.health.user.service;
//
//import com.drstrong.health.user.service.ucenter.IUcLoginInfoService;
//import com.drstrong.health.user.service.ucenter.IUcUserRoleService;
//import com.drstrong.health.user.service.ucenter.IUcUserService;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
///**
// * UcUserService Tester.
// *
// * @author Mars
// * @version 1.0
// */
//@SpringBootTest
//@Slf4j
//class UcUserServiceTest {
//
//    @Autowired
//    private IUcUserService ucUserService;
//
//    @Autowired
//    private IUcUserRoleService ucUserRoleService;
//
//    @Autowired
//    private IUcLoginInfoService ucLoginInfoService;
//
//    @Test
//    void testInitUserData() throws Exception {
//        // 1、初始化之前先清空用户中心的用户表数据
//        ucLoginInfoService.realDelAll();
//        ucUserRoleService.realDelAll();
//        ucUserService.realDelAll();
//
//
//        // 2、然后初始化医生数据到用户中心的用户表中
//        ucUserService.syncDoctorDataToUser();
//
//        // 3、再初始化患者数据到用户中心的用户表中
//        ucUserService.syncPatientDataToUser();
//    }
//
//}
