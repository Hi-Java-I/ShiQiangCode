package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bp.bo.assistant.DoctorSalesDeptInterCollectBO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.app.dto.CooperationDeptHospitalDTO;
import com.naiterui.ehp.bs.cms.modules.app.service.IBsHospitalDeptService;
import com.naiterui.ehp.bs.cms.modules.inner.service.AssistantService;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/13
 * @Description:
 */
@Slf4j
@Validated
@Api(tags = "医助调用接口")
@RestController
@RequestMapping("inner/assistant")
public class AssistantController {
    
    @Autowired
    private AssistantService assistantService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IDictService dictService;

    @Autowired
    private IBsHospitalDeptService bsHospitalDeptService;
    
    /**
     * 获取医助部门数据
     * @param startDate
     * @param endDate
     * @param deptId
     * @param erpId
     * @param type
     * @return
     */
    @Deprecated
    @GetMapping("getRepresentDeptSales")
    public ResponseVO<List<DoctorSalesDeptInterCollectBO>> getRepresentDeptSales(@NotEmpty(message = "开始时间不能为空") String startDate,@NotEmpty(message = "结束时间不能为空") String endDate, Long deptId, String erpId, Integer type, String userName){
        log.info("获取医助部门数据，startDate：{}，endDate：{}，deptId：{}，erpId：{}，type：{}，userName：{}",startDate,endDate,deptId,erpId,type,userName);
        List<DoctorSalesDeptInterCollectBO> representDeptSales = assistantService.getRepresentDeptSales(startDate, endDate, deptId, erpId, type, userName);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, representDeptSales);
    }

    /**
     * 新医助创建cms账号
     */
    @PostMapping("/createCmsAccount")
    @Deprecated
    public ResponseVO<Void> save(@RequestBody User user) {
        log.info("新医助创建cms账号，user：{}", JSON.toJSONString(user));
        user.setRoleIdList(new ArrayList<>());
        this.userService.save(user);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }
    
    /**
     * 判断员工是否为基层员工
     */
    @GetMapping("/getIsGrassrootsEmployee")
    @Deprecated
    public ResponseVO<Boolean> getIsGrassrootsEmployee(String erpId) {
        log.info("判断员工是否为基层员工，erpId：{}", erpId);
        Boolean isGrassrootsEmployee = this.assistantService.getIsGrassrootsEmployee(erpId);
        return PublicService.returnResponseVO(isGrassrootsEmployee);
    }

    /**
     * 获取管理后台字典值
     * @param type
     * @return
     */
    @GetMapping("/dict")
    public ResponseVO<List<DictVO>> getDictList(String type) {
        log.info("医助获取字典值，type：{}", type);
        return PublicService.returnResponseVO(dictService.queryVueList(type));
    }

    /**
     * 获取医助管辖部门下的人的Id
     * @param erpId
     * @return
     */
    @Deprecated
    @GetMapping("getManageErpIds")
    public ResponseVO<Set<String>> getManageErpIds(@NotNull(message = "健康管家erp编号不能为空") String erpId){
        log.info("获取医助管辖部门下的人，erpId：{}",erpId);
        Set<String> manageErpIdSet = assistantService.getManageRepresentErpIds(erpId);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, manageErpIdSet);
    }

    /**
     * 根据部门id获取合作医院信息
     * @param deptIdList
     * @return
     */
    @PostMapping("getCooperationHospitals")
    public ResponseVO<List<CooperationDeptHospitalDTO>> getCooperationHospitals(@RequestParam("deptIdList") List<Long> deptIdList){
        log.info("获取部门合作医院，deptIdList：{}",deptIdList);
        List<CooperationDeptHospitalDTO> list = bsHospitalDeptService.getCooperationHospitals(deptIdList);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, list);
    }

}
