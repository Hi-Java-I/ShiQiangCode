package com.drstrong.health.cure.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.cure.service.IDepartmentService;
import com.drstrong.health.cure.vo.dept.DepartmentCommonVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: zkp
 * @date: 2021/9/7
 */

@RestController
@RequestMapping("/cure/department")
@Api(tags = "医生科室")
public class DepartmentController {

    @Autowired
    private IDepartmentService departmentService;

    @GetMapping("list")
    public CommonResponse list(){
        return departmentService.getDepartmentList();
    }

    @GetMapping("/page")
    @ApiOperation(value = "查询科室信息", httpMethod = "GET")
    public CommonResponse<PageResult<DepartmentCommonVO>> queryPage(@RequestParam(value = "name",required = false) String name,
                                                                    @RequestParam(value = "id",required = false) Integer id,
                                                                    @RequestParam(value = "pageNum",required = false,defaultValue = "1") Integer pageNum,
                                                                    @RequestParam(value = "pageSize",required = false,defaultValue = "500") Integer pageSize) {
        return CommonResponse.success(departmentService.queryPage(name,id,pageNum,pageSize));
    }

}
