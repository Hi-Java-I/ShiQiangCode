package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.AgencyFacade;
import com.drstrong.health.user.service.agency.IAgencyService;
import com.drstrong.health.user.vo.AgencyVO;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName: AgencyController
 * @Author:fant
 * @Description: TODO
 * @Date:Create in 15:17 2022/9/20
 * @version: TODO
 */
@RequestMapping("/user/agency")
@RestController
public class AgencyController implements AgencyFacade {

    @Resource
    private IAgencyService agencyService;


    @Override
    public Result<List<AgencyVO>> getAllAgency() {
        List<AgencyVO> resultList =  agencyService.selectAllAgency();
        return Result.success(resultList);
    }
}
