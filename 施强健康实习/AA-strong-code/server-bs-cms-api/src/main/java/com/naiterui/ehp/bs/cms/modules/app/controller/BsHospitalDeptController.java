package com.naiterui.ehp.bs.cms.modules.app.controller;


import cn.strong.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.service.IBsHospitalDeptService;
import com.naiterui.ehp.bs.cms.modules.app.vo.BsHospitalDeptVO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IErpFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.vo.DeptInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 66 医院 部门 关联表 前端控制器
 * </p>
 *
 * @author cf
 * @since 2022-09-20
 */
@RestController
@RequestMapping("/bsHospitalDept")
public class BsHospitalDeptController {


    @Autowired
    private IErpFeignClient erpFeignClient;

    @Autowired
    private IBsHospitalDeptService bsHospitalDeptService;

    /**
     * 列表
     */
    @SysLog("模糊查询部门")
    @GetMapping("/dept/list")
    public CommonResponse<List<DeptInfoVO>> list(@RequestParam(value = "name",required = false) String name) {
        cn.strong.common.base.Result<List<DeptInfoVO>> departmentByName = erpFeignClient.getDepartmentByName(name);
        List<DeptInfoVO> data = departmentByName.getData();
        if(CollectionUtils.isNotEmpty(data)){
            data=data.stream().filter(e->{return e.getLevel()!=null&&e.getLevel()==2;}).collect(Collectors.toList());
        }
        return CommonResponse.success(data);
    }


    /**
     * 列表
     */
    @SysLog("关联医院部门")
    @PostMapping("/add")
    public CommonResponse<Void> add(@RequestBody BsHospitalDeptVO bsHospitalDeptVO) {
      return  bsHospitalDeptService.add(bsHospitalDeptVO);
    }


    /**
     * 列表
     */
    @SysLog("列表展示")
    @GetMapping("/list")
    public CommonResponse<Page<BsHospitalDeptVO>> list(BsHospitalDeptVO bsHospitalDeptVO) {
        return  bsHospitalDeptService.list(bsHospitalDeptVO);
    }


    /**
     * 删除
     */
    @SysLog("删除")
    @PostMapping("/delete")
    public CommonResponse<Void> delete(@RequestBody BsHospitalDeptVO deptVO) {
        return  bsHospitalDeptService.delete(deptVO.getId());
    }

}
