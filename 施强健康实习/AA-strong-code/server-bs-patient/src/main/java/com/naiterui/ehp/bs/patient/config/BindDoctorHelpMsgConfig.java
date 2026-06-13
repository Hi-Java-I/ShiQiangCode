package com.naiterui.ehp.bs.patient.config;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.EventUser;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author andy
 * @CDate 2024/12/26
 */
@Data
@Component
public class BindDoctorHelpMsgConfig {

    @Value("${bind.doctor.help.informationContent}")
    private String informationContent;

    @Value("${bind.doctor.help.unInformationContent}")
    private String unInformationContent;

    private List<HelpMsg> informationContentList;

    private List<HelpMsg> unInformationContentList;

    @Value("${bind.doctor.help.informationMsg}")
    private String informationMsg;

    @Value("${bind.doctor.help.unInformationMsg}")
    private String unInformationMsg;

    @Value("${bind.doctor.help.phone}")
    private String phone;

    @Value("${bind.doctor.help.fiveInformationContent}")
    private String fiveInformationContent;

    @Value("${bind.doctor.help.fiveInformationContentToBD}")
    private String fiveInformationContentToBd;

    @Value("${bind.doctor.help.fiveInformationContentToDa}")
    private String fiveInformationContentToDa;

    @Value("${bind.doctor.help.fiveInformationContentToDoctor}")
    private String fiveInformationContentToDoctor;

    @Value("${bind.doctor.help.fiveInformationMsg}")
    private String fiveInformationMsg;

    @Value("#{'${bind.doctor.help.fiveInformationMsg.visible.setting}'.split(',')}")
    private List<Integer> fiveInformationMsgVisibleSetting;

    @Value("#{'${bind.doctor.help.fiveInformationMsg.red-dot-reminder.setting}'.split(',')}")
    private List<Integer> fiveInformationMsgRedDotReminderSetting;

    public List<HelpMsg> getInformationContentList() {
        return JSON.parseArray(informationContent, HelpMsg.class);
    }

    public List<HelpMsg> getUnInformationContentList() {
        return JSON.parseArray(unInformationContent, HelpMsg.class);
    }
    public List<FiveMsg> getFiveInformationContentList() {
        return JSON.parseArray(fiveInformationContent, FiveMsg.class);
    }
    public List<FiveMsg> getFiveInformationContentListToBD() {
        return JSON.parseArray(fiveInformationContentToBd, FiveMsg.class);
    }
    public List<FiveMsg> getFiveInformationContentListToDa() {
        return JSON.parseArray(fiveInformationContentToDa, FiveMsg.class);
    }
    public List<FiveMsg> getFiveInformationContentListToDoctor() {
        return JSON.parseArray(fiveInformationContentToDoctor, FiveMsg.class);
    }
}
