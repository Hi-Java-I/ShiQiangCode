package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital;

import cn.strong.common.base.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.StrongErpFeignClientFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/11
 * Time: 10:33
 * @author Administrator
 */
@Slf4j
@RestController
@RequestMapping("/cooperation/databoard")
public class UserManageDepartmentController {

    @Resource
    private StrongErpFeignClientFacade strongErpFeignClientFacade;

    /**
     * 获取当前用户管辖的部门ID列表
     */
    @GetMapping("/getUserManageDepartmentIdList")
    @ResponseBody
    public Result<List<Long>> getUserManageDepartmentIdList(){
       return Result.ok(strongErpFeignClientFacade.getUserDepartmentIdList(UserUtil.getUserId()));
    }
}
