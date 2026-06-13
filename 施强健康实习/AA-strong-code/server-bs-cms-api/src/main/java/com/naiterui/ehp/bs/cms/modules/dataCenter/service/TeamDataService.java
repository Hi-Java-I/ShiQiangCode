package com.naiterui.ehp.bs.cms.modules.dataCenter.service;


import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;


public interface TeamDataService {


    /**
     * 团队导出大数据接口
     * @param startDate
     * @param endDate
     * @return
     */
    void output(String startDate, String endDate, HttpServletResponse response) throws IOException;
}
