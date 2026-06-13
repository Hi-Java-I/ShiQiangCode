package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.Asserts;
import cn.strong.erp.query.model.Department;
import cn.strong.erp.query.model.DepartmentVo;
import cn.strong.erp.query.model.StaffVo;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.doctor.constants.StringConstants;
import com.naiterui.ehp.bs.doctor.enums.BranchCompanyTypeEnum;
import com.naiterui.ehp.bs.doctor.fegin.IStaffFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/9
 * Time: 14:42
 *
 * @author Administrator
 */
@Component
@Slf4j
public class StrongErpFeignClientFacade {

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private IStaffFeignClient staffFeignClient;

    //特殊数据权限的配置
    @Value("#{'${special.role.data.permission.ucUserId}'.split(',')}")
    private List<String> specialUcUserIdList;

    //包含宣广中心的药业健康集团对应的公司id
    @Value("#{'${erp.pharmacy.companyId}'}")
    private String strPharmacyCompanyId;

    /**
     * 根据当前的用户id获取对应的行政管辖部门,用于查询归属范围内的合作医院、合作科室、合作医生列表数据
     *
     * @param ucUserId 当前用户id
     * @return List<DepartmentVo>
     */
    public List<DepartmentVo> getDepartmentVoList(Long ucUserId) {
        //1、判断当前的用户id是否在乐桃体系存在
        SimpleUcUserVO simpleUcUserVO = ucUserFacade.getUcUserInfoById(ucUserId).getData();
        AssertUtils.isTrue(Objects.nonNull(simpleUcUserVO) && CharSequenceUtil.isNotBlank(simpleUcUserVO.getErpId()), ResultStatus.INVALID_CLIENT.getMessage());

        try {
            //获取ERP的管辖范围
            Result<List<DepartmentVo>> departmentResult = staffFeignClient.getSubordinateDepartmentByStaff(simpleUcUserVO.getErpId());
            log.info("根据当前用户的erp档案号获取管辖部门远程接口,请求参数:{}, 远程接口响应对象:{}", simpleUcUserVO.getErpId(), JsonUtils.toJSONString(departmentResult));
            if (Boolean.TRUE.equals(departmentResult.getSuccess())) {
                return departmentResult.getData();
            }
            return Collections.emptyList();
        } catch (Exception ex) {
            log.error("根据当前用户的erp档案号{}获取管辖部门远程接口调用出现异常, 异常信息:{}", simpleUcUserVO.getErpId(), ex.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * 根据当前配置信息判断是否具有特殊的权限
     * @param ucUserId 当前登录信息
     * @return Boolean
     */
    public Boolean checkHasSpecialPermission(Long ucUserId) {
        if(CollectionUtils.isEmpty(specialUcUserIdList)){
            return Boolean.FALSE;
        }

        if(specialUcUserIdList.contains(ucUserId.toString())){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 根据用户id获取管辖的部门id集合
     *
     * @param ucUserId ucUserId
     * @return List<Long> 管辖的部门id列表
     */
    public List<Long> getUserDepartmentIdList(Long ucUserId) {
        Asserts.notNull(ucUserId, "当前登录的用户信息不能为空");
        //判断是否为特殊权限的人人员
        Boolean hasSpecialPermission = checkHasSpecialPermission(ucUserId);
        if(hasSpecialPermission){
            return getAllDepartmentIdList(ucUserId);
        }else{
            //根据当前人员所具有的行政管辖范围查询部门列表
            List<DepartmentVo> departmentVoList = getDepartmentVoList(ucUserId);
            if (CollectionUtils.isEmpty(departmentVoList)) {
                return Collections.emptyList();
            }
            return departmentVoList.stream().map(DepartmentVo::getId).filter(Objects::nonNull).collect(Collectors.toList());
        }
    }

    /**
     * 根据员工档案号获取对应的用户信息
     * @param staffSn 员工档案号
     * @return StaffVo 员工信息
     */
    public StaffVo getErpBaseInfo(String staffSn) {
        try
        {
          if(StringUtils.isEmpty(staffSn)){
              return null;
          }

          log.info("根据当前用户的erp档案号获取员工信息,请求参数:{}", staffSn);
          Result<StaffVo> result= staffFeignClient.getStaffBaseInfo(staffSn);
          log.info("根据当前用户的erp档案号获取员工信息,请求参数:{}, 返回结果:{}", staffSn, JsonUtils.toJSONString(result));
          if(Objects.nonNull(result) && result.getSuccess()){
              return result.getData();
          }
          return null;
        }catch (Exception ex){
            log.info("根据当前用户的erp档案号获取员工信息,请求参数:{}, 异常信息:{}", staffSn, ex.getMessage());
            return null;
        }
    }

    /**
     * 获取药业健康集团下属的所有的宣传推广处部门ID集合
     * @param ucUserId 当前的中台用户id
     * @return List<Long> 部门ID集合
     */
    private List<Long> getAllDepartmentIdList(Long ucUserId) {
        try
        {
            //查询所有的部门列表,并过滤出药业健康集团下属的所有的宣传推广处部门id集合
            Result<List<Department>> departmentResult = staffFeignClient.getAllDepartment();
            log.info("根据erp查询所有的部门列表远程接口,远程接口响应对象:{}",  JsonUtils.toJSONString(departmentResult));
            if (Boolean.TRUE.equals(departmentResult.getSuccess()) && StringUtils.isNotEmpty(strPharmacyCompanyId)) {
                List<Department> departmentList = departmentResult.getData();
                if (CollectionUtils.isEmpty(departmentList)) {
                    return Collections.emptyList();
                }
                List<Department> specialDepartmentList = departmentList.stream().filter(x->x.getCompanyId().equals(Long.valueOf(strPharmacyCompanyId)) &&  x.getDptName().contains(StringConstants.STR_SPECIAL_DEPARTMENT)).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(specialDepartmentList)) {
                   return specialDepartmentList.stream().map(Department::getId).collect(Collectors.toList());
                }
                return Collections.emptyList();
            }
            return Collections.emptyList();
        }catch (Exception ex){
            log.info("根据erp查询所有的部门列表远程接口出现异常,异常信息:{}", ex.getMessage());
            return Collections.emptyList();
        }
    }
}
