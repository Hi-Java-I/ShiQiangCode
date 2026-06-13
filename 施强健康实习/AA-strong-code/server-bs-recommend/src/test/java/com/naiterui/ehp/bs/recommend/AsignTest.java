package com.naiterui.ehp.bs.recommend;

import com.alibaba.fastjson.JSONObject;
import com.ancun.netsign.client.NetSignClient;
import com.ancun.netsign.model.*;
import com.naiterui.ehp.bs.recommend.service.IESignAcSignService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.ArrayList;
import java.util.List;


@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest
public class AsignTest {
    private static final String APPID = "183815408";
    private static final String PRIVATE_KEY = "MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEAmt2jO6Z5uwRFM+bdRBXoHcjpdWpUDvwI05py3kZvfcg7ahUJkz4cQvCUaLVMFvH4LyefiA5ER2q7S87653yYMQIDAQABAkBzD4Eb7JA89utDqJ902qHen0t1RU6242LbdMErjEGBvXjzOvLpigUaB8gSR+o1r+damPQJdZWbR4+8EBvK1FORAiEA9EgQVjzmhFXEjsCLo/gWlbnjQhyByV7ZEotosBlm/bsCIQCiS32HTC4AwvBT1gzyr11zWmjxizYtYwV6NryvUE1tAwIgQjh+5UHhI6K0hBZCRJLuXGxl5PghXtttcQ+Fs6dPOh0CIGAq/10WpQPKf4IOCmobw/JAloLajOXkETDUEoaHvPllAiAsYPUVC4fmNW53YeDJiCcQ9yl/WbH6mktfzVl011KBcA==";
    private static final String ADDR = "https://prev.asign.cn/";

//    private static final String APPID = "183815408";
//    private static final String PRIVATE_KEY = "MIIBVgIBADANBgkqhkiG9w0BAQEFAASCAUAwggE8AgEAAkEAt5FythJG+7OlX4/9yXQbhYpY2Ysd7IBa182MPMs/60DjmF2ACOFKd3uLsoIkAZoLY/y2SJJtwha3AYwf9WqA+QIDAQABAkEAqDaRboSrJUWG2l4hirRp7+JJ7veLcUhhdnW195OsvA7Inz1Fk+M57eaHYjJtr/FQJXkZ8inCmu/4t2RseQde/QIhAOtEwUMtUgQXDL6CDFHXY7SnzWd/xQ/QVybbpoc4evYbAiEAx75sNtnKnQECTffqYMllf1FGE982eY0egB5WoOdO5nsCIQDpopux1H3QJfu37HnDhHw1WTZ4A8B0ldcWdaaIPiSN5QIhAKUGvN1sfyvMY50LUQd6HXNdMKrGZnlykFqFtkjmEpf1AiAojOSQZb3J40o/NX+EBJANr71AxW2NC6PU4SMGFmDz7A==";
//    private static final String ADDR = "https://oapi.acsign.cn/";

    private NetSignClient netSignClient = new NetSignClient(ADDR, APPID, PRIVATE_KEY);

    @Autowired
    private IESignAcSignService eSignAcSignService;



    @Test
    public void testAddUser() {
        // 设置用户信息
        UserInput userInput = new UserInput();
        userInput.setAccount("32134544123");


        userInput.setName("name");
        userInput.setIdCard("122123123123123123");
        userInput.setMobile("18212321532");
        userInput.setIdentifyType(1);
        userInput.setIsSignPwdNotice(1);
        //1-居民身份证 2-台湾居民来往内地通行证 3-港澳居民往来内地通行证
        userInput.setIdCardType(2);
        ApiRespBody apiRespBody = netSignClient.addPersonalUser(userInput);
        System.out.println(apiRespBody);
    }



    @Test
    public void testCreateContract() {
        String contractNo = "zzwtest202112101";
        ContractInput contractInput = new ContractInput();
        contractInput.setNotifyUrl("http://localhost:8080/test/notify");
        contractInput.setContractNo(contractNo);
        contractInput.setContractName("zzwtest001");
        contractInput.setSignOrder(2);
        contractInput.setValidityTime(10);

        List<FileDto> files = new ArrayList<>();
        FileDto fileDto = new FileDto();
        try {
            fileDto.setFileName("F:\\template.pdf");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        fileDto.setFilePath("F:\\template.pdf");
        files.add(fileDto);
        contractInput.setContractFiles(files);
        System.out.println(JSONObject.toJSONString(netSignClient.createContract(contractInput)));
    }

    @Test
    public void addSignerTest() {
        String contractNo = "zzwtest202112101";
        List<ContractUserInput> userInputList = new ArrayList<>();
        ContractUserInput contractUserInput = new ContractUserInput();
        contractUserInput.setContractNo(contractNo);
        contractUserInput.setAccount("411524199408133218");
        contractUserInput.setSignOrder(1);
        //  2-无感知签章 3-有感知签章
        contractUserInput.setSignType(3);
        // 1:短信验证码签约 2：签约密码签约
        contractUserInput.setValidateType(1);
        contractUserInput.setIsNoticeComplete(1);
        List<UserSignStrategyInput> strategyInputs = new ArrayList<>(5);
        contractUserInput.setSignStrategyList(strategyInputs);
        UserSignStrategyInput userSignStrategyInput = new UserSignStrategyInput();
        userSignStrategyInput.setAttachNo(1);
        // 定位方式，2-坐标签章 3-关键字签章
        userSignStrategyInput.setLocationMode(2);
        userSignStrategyInput.setSignPage(1);
        userSignStrategyInput.setSignX(0.35);
        userSignStrategyInput.setSignY(0.65);
        strategyInputs.add(userSignStrategyInput);

        UserSignStrategyInput userSignStrategyInput1_3 = new UserSignStrategyInput();
        userSignStrategyInput1_3.setAttachNo(1);
        // 定位方式，2-坐标签章 3-关键字签章
        userSignStrategyInput1_3.setLocationMode(2);
        userSignStrategyInput1_3.setSignPage(1);
        userSignStrategyInput1_3.setSignX(0.45);
        userSignStrategyInput1_3.setSignY(0.55);
        strategyInputs.add(userSignStrategyInput1_3);

        // 策略2
        UserSignStrategyInput userSignStrategyInput2 = new UserSignStrategyInput();
        userSignStrategyInput2.setAttachNo(2);
        // 定位方式，2-坐标签章 3-关键字签章
        userSignStrategyInput2.setLocationMode(3);
        userSignStrategyInput2.setSignKey("爱你一万年");
        strategyInputs.add(userSignStrategyInput2);
        userInputList.add(contractUserInput);

        ContractUserInput contractUserInput2 = new ContractUserInput();
        contractUserInput2.setContractNo(contractNo);
        contractUserInput2.setAccount("257");
        contractUserInput2.setIsNoticeComplete(1);
        contractUserInput2.setSignOrder(2);
        //  2-无感知签章 3-有感知签章
        contractUserInput2.setSignType(2);
        // 1:短信验证码签约 2：签约密码签约
        contractUserInput2.setValidateType(1);

        List<UserSignStrategyInput> strategyInputs1 = new ArrayList<>(5);
        contractUserInput2.setSignStrategyList(strategyInputs1);
        UserSignStrategyInput userSignStrategyInput1 = new UserSignStrategyInput();
        userSignStrategyInput1.setAttachNo(2);
        // 定位方式，2-坐标签章 3-关键字签章
        userSignStrategyInput1.setLocationMode(2);
        userSignStrategyInput1.setSignPage(1);
        userSignStrategyInput1.setSignX(0.25);
        userSignStrategyInput1.setSignY(0.75);
        strategyInputs1.add(userSignStrategyInput1);

        // 策略2
        UserSignStrategyInput userSignStrategyInput3 = new UserSignStrategyInput();
        userSignStrategyInput3.setAttachNo(2);
        // 定位方式，2-坐标签章 3-关键字签章
        userSignStrategyInput3.setLocationMode(3);
        userSignStrategyInput3.setSignKey("爱你一万年3");
        strategyInputs1.add(userSignStrategyInput3);
        userInputList.add(contractUserInput2);
        System.out.println(JSONObject.toJSONString(netSignClient.addSigner(userInputList)));
    }

    @Test
    public void downloadTest() {
        String contractNo = "test1222";
        ApiRespBody<DownloadContractOutput> list = netSignClient.downloadContract(contractNo, "D:\\contract1.zip");
        System.out.println(JSONObject.toJSONString(list));
    }


    /**
     * 获取用户爱签信息
     */
    @Test
    public void getUser() {
        UserInput addUserRequest = new UserInput();
        addUserRequest.setAccount("210624199007267554");
        System.out.println(JSONObject.toJSONString(netSignClient.getUser("210624199007267554")));
    }

    /**
     * 修改爱签手机号
     */
    @Test
    public void updateMobile() {
        UserInput userInput = new UserInput();
        userInput.setAccount("330122198801052924");
        userInput.setMobile("13307010104");
        userInput.setIdCard("330122198801052924");
        System.out.println(JSONObject.toJSONString(netSignClient.updateMobile(userInput)));
    }


    /**
     * 获取修改密码H5链接
     */
    @Test
    public void getPwdLink() {
        UserInput userInput = new UserInput();
        userInput.setAccount("330122198801052924");
        ApiRespBody<JSONObject> apiRespBody = netSignClient.startModSignPasswd(userInput);
        System.out.println(apiRespBody.getData().getString("signUrl"));
    }

    /**
     * 获取合同签署状态
     */
    @Test
    public void getContractStatus() {
        ApiRespBody<ContractOutput> apiRespBody = netSignClient.getContractStatus("D-0_1001559_18658");
        System.out.println(apiRespBody.getData().getStatus());
    }


//    @Test
//    public void updateData() {
//        RecomEsignPharmacist user1 = new RecomEsignPharmacist();
//        user1.setPharmacistId(5L);
//        user1.setSalt("oP8X0yq4O8");
//        user1.setEncodePassword("P7+wp2EWvh+AMxbngwL2ZA==");
//        user1.setIdCard("460027198908261027");
//        user1.setName("曾玉婵");
//        RecomEsignPharmacist user2 = new RecomEsignPharmacist();
//        user2.setPharmacistId(7L);
//        user2.setSalt("xvHH8XnWgB");
//        user2.setEncodePassword("lovS0p2cImsReMvY1cB4rQ==");
//        user2.setIdCard("411302197502260522");
//        user2.setName("朱青静");
//        RecomEsignPharmacist user3 = new RecomEsignPharmacist();
//        user3.setPharmacistId(20L);
//        user3.setSalt("WDtiW0qFzq");
//        user3.setEncodePassword("9LIFZoF+3CZgvfHOzTuouw==");
//        user3.setIdCard("360203197106262521");
//        user3.setName("邵珺");
//        RecomEsignPharmacist user4 = new RecomEsignPharmacist();
//        user4.setPharmacistId(27L);
//        user4.setSalt("5R6E3yN41S");
//        user4.setEncodePassword("iPGGn5kvg6hXetytyHRflA==");
//        user4.setIdCard("320723198310082421");
//        user4.setName("王绪敏");
//
//        String[] contractNoList = new String[]{"P-1_27_856693", "P-1_27_856692", "P-1_20_856688", "P-1_27_856683", "P-1_20_856673"};
//        RecomEsignPharmacist user = new RecomEsignPharmacist();
//        for (String con : contractNoList) {
//            System.out.println(Arrays.toString(con.split("_")));
//            System.out.println(con.split("_")[1]);
//            if (Objects.equals("5", con.split("_")[1])) {
//                user = user1;
//            }
//            if (Objects.equals("7", con.split("_")[1])) {
//                user = user2;
//            }
//            if (Objects.equals("20", con.split("_")[1])) {
//                user = user3;
//            }
//            if (Objects.equals("27", con.split("_")[1])) {
//                user = user4;
//            }
//            System.out.println(user);
//            String signPwd = AESUtil.decrypt(RecomEsignPharmacistServiceImpl.PHARMACIST_SIGN_PASS_SECRET + user.getSalt(),
//                    user.getEncodePassword());
//            if (Objects.equals("5", con.split("_")[1])) {
//                signPwd = "123456";
//            }
//            eSignAcSignService.signForPharmacistUpdateData(Long.valueOf(con.split("_")[2]), user.getPharmacistId(), user.getIdCard(), user.getName(), signPwd, netSignClient);
//        }
//    }


}
