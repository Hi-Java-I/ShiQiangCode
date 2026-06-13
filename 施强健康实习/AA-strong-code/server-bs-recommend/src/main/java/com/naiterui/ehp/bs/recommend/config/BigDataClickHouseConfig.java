package com.naiterui.ehp.bs.recommend.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class BigDataClickHouseConfig {

    /**
     * dw
     */
    @Value("${bigData.ck.dw.fiveItemData}")
    private String dwFiveItemDataLibrary;

    /**
     * ehp
     */
    @Value("${bigData.ck.ehp}")
    private String ehpLibrary;

    @Value("${bigData.ck.performanceManagement:performance_management}")
    private String performanceManagementLibrary;

    /**
     * erp对应的数据库名称
     */
    @Value("${bigData.ck.erp}")
    private String erpLibrary;

    /**
     * doctor_assistant
     */
    @Value("${bigData.ck.doctorAssistant}")
    private String doctorAssistantLibrary;

}
