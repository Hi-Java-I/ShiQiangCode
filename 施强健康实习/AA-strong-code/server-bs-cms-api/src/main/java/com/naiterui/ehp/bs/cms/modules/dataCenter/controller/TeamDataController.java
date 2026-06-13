package com.naiterui.ehp.bs.cms.modules.dataCenter.controller;


import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.dataCenter.query.SalesTiledQuery;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.TeamDataService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.SalesTiledVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@Api(tags = "团队导出大数据接口")
@RestController
@RequestMapping("team/data")
public class TeamDataController {

    @Resource
    private TeamDataService teamDataService;


    /**
     * 团队导出大数据接口
     * @param startDate
     * @param endDate
     * @return
     */
    @PostMapping("/output")
    public void getList( String startDate,String endDate, HttpServletResponse response) throws IOException {
        log.info("医生团队数据导出:{},{}",startDate,endDate);
       teamDataService.output(startDate,endDate,response);
    }

}
