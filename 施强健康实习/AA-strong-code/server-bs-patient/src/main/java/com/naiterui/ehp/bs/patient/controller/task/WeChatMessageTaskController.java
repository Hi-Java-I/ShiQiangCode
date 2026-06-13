package com.naiterui.ehp.bs.patient.controller.task;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.wechat.TextDetailMessageDTO;
import com.drstrong.health.common.mq.wechat.TextMessageDTO;
import com.drstrong.health.common.mq.wechat.WechatTextMessage;
import com.naiterui.ehp.bs.patient.enums.WechatTextMessageTypeEnum;
import com.naiterui.ehp.bs.patient.mq.service.PatientMqService;
import com.naiterui.ehp.bs.patient.service.message.wechat.IWeChatSendMessageService;
import com.naiterui.ehp.bs.patient.service.message.wechat.cache.WeChatMessageCacheManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 18:39
 */
@RestController
@RequestMapping("/inner/task/wechatMessage")
@Slf4j
public class WeChatMessageTaskController {

    @Resource
    private WeChatMessageCacheManager weChatMessageCacheManager;

    @Resource
    private PatientMqService patientMqService;

    @PostMapping("/consumer")
    public void consumer(@RequestParam(value = "consumerSize", required = false, defaultValue = "100") Integer consumerSize, @RequestParam("textTypeMessage") Integer textTypeMessage, @RequestParam(value = "consumerDate", required = false, defaultValue = "") String consumerDate) {
        String yesterday = CharSequenceUtil.isEmpty(consumerDate) ? DateUtil.format(DateUtil.offsetDay(DateUtil.date(), -1), "yyyy-MM-dd") : consumerDate;
        String today = CharSequenceUtil.isEmpty(consumerDate) ? DateUtil.format(DateUtil.date(), "yyyy-MM-dd") : consumerDate;
        log.info("=====开启消费昨天微信消息:{},size:{}============", WechatTextMessageTypeEnum.getDescriptionByValue(textTypeMessage), consumerSize);

        dealReserveMsg(consumerSize, textTypeMessage, yesterday);
        if (!yesterday.equalsIgnoreCase(today)) {
            dealReserveMsg(consumerSize, textTypeMessage, today);
        }
    }

    @PostMapping("/getAll")
    public Result<List<WechatTextMessage>> getAll(@RequestParam(value = "date") String date, @RequestParam("msgType") Integer msgType) {
        log.info("查询留存缓存Message消息, data:{}, msgType:{}", date, msgType);
        List<WechatTextMessage> all = weChatMessageCacheManager.getAll(date, msgType);
        log.info("查询留存缓存Message消息 size:{}", Optional.ofNullable(all).map(List::size).orElse(0));
        return Result.success(all);
    }


    @PostMapping("/test/duplicate")
    public Result<Boolean> testDuplicate(@RequestBody WechatTextMessage wechatTextMessage) {
        return Result.success(patientMqService.sendPreOfflineMsg(wechatTextMessage));
    }

    public static void main(String[] args) {
        WechatTextMessage wechatTextMessage = new WechatTextMessage();
        wechatTextMessage.setUcDoctorId(6047375L);
        wechatTextMessage.setUcPatientId(6207974L);
        wechatTextMessage.setBusinessId(6207974L);
        wechatTextMessage.setAgencyId(2);
        wechatTextMessage.setBusinessTime(DateUtil.date());
        TextMessageDTO textMessageDTO = new TextMessageDTO();
        textMessageDTO.setTouser("o4LOF5mqztxlLskLm9GqUJ5Xi9JY");
        textMessageDTO.setPagePath("page/index");
        textMessageDTO.setLinkMsg("http://www.baidu.com");

        TextDetailMessageDTO textDetailMessageDTO = new TextDetailMessageDTO();
        textDetailMessageDTO.setContent("123213");
        textMessageDTO.setText(textDetailMessageDTO);


        wechatTextMessage.setMessage(textMessageDTO);

        System.out.println(JSON.toJSONString(wechatTextMessage));
    }

    private void dealReserveMsg(Integer consumerSize, Integer textTypeMessage, String date) {
        if (CharSequenceUtil.isNotEmpty(date)) {
            for (int i = 0; i < consumerSize; i++) {
                WechatTextMessage wechatTextMessage = weChatMessageCacheManager.rPopReserveMsg(date, textTypeMessage);
                if (null != wechatTextMessage) {
                    if (WechatTextMessageTypeEnum.isImproveInformation(textTypeMessage)) {
                        patientMqService.dealImproveInformationMsg(wechatTextMessage);
                    } else if (WechatTextMessageTypeEnum.isPreHealthInfo(textTypeMessage)) {
                        patientMqService.dealHealthInfoMsg(wechatTextMessage);
                    } else if (WechatTextMessageTypeEnum.isReserveDoctorAdviceRemind(textTypeMessage)) {
                        patientMqService.dealReserveDoctorAdviceRemindMsg(wechatTextMessage);
                    } else if (WechatTextMessageTypeEnum.isUpLoadInfo(textTypeMessage)){
                        patientMqService.sendUpLoadInfo(wechatTextMessage);
                    }
                } else {
                    log.info("====={}已消费干净============", WechatTextMessageTypeEnum.getDescriptionByValue(textTypeMessage));
                    weChatMessageCacheManager.delReserveMsg(date, textTypeMessage);
                    break;
                }
            }
        }
    }
}
