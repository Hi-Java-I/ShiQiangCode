package com.drstrong.health.im;

import com.drstrong.health.im.manager.ImMessageManager;
import com.easemob.im.server.model.EMKeyValue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Set;

@SpringBootTest
public class IMTests {

    @Autowired
    private ImMessageManager messageManager;


    @Test
    void sendCmdMsg(){
        HashMap<String, Object> map = new HashMap<>();
        map.put("patientId", "6023937");
        Set<EMKeyValue> of = EMKeyValue.of(map);
//        CommonResponse<MsgVO> response = messageManager.sendCmdMessageToGroup("6023942", "160489238757377", "TestAction", of);
//        System.out.println(response);
    }


}
