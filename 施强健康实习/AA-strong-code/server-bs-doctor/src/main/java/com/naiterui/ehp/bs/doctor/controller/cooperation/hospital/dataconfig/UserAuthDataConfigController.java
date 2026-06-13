package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital.dataconfig;

import cn.strong.common.base.Result;
import com.alibaba.excel.EasyExcelFactory;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.exel.UserAuthConfigExcel;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.userauth.UserAuthInfoBO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.UserAuthConfigFacade;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.DeleteUserAuthDataConfigRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.UserAuthDataConfigRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.UserAuthSearchRequest;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/22
 * Time: 9:49
 * @author Administrator
 */
@Slf4j
@RestController
@RequestMapping("/cooperation/dataconfig")
@Validated
public class UserAuthDataConfigController {

    @Resource
    private UserAuthConfigFacade userAuthConfigFacade;

    @ApiOperation("保存乐桃用户与合作医院数据配置")
    @PostMapping("/userAuth/saveUserAuthDataConfig")
    @ResponseBody
    public Result<Boolean> saveUserAuthDataConfig(@RequestBody @Valid UserAuthDataConfigRequest userAuthDataConfigRequest){
        userAuthConfigFacade.saveUserAuthDataConfig(userAuthDataConfigRequest, UserUtil.getUserId());
        return Result.ok(Boolean.TRUE);
    }

    @ApiOperation("删除某一批乐桃用户与合作医院数据配置")
    @PostMapping("/userAuth/deleteUserAuthDataConfig")
    @ResponseBody
    public Result<Boolean> deleteUserAuthDataConfig(@RequestBody DeleteUserAuthDataConfigRequest deleteUserAuthDataConfigRequest){
        userAuthConfigFacade.deleteUserAuthDataConfig(UserUtil.getUserId(), deleteUserAuthDataConfigRequest.getUcUserIdList());
        return Result.ok(Boolean.TRUE);
    }

    @ApiOperation("获取乐桃用户与合作医院数据配置列表")
    @PostMapping("/userAuth/getUserAuthDataConfigList")
    @ResponseBody
    public Result<List<UserAuthInfoBO>> getUserAuthDataConfigList(@RequestBody @Valid UserAuthSearchRequest userAuthSearchRequest){
        return Result.ok(userAuthConfigFacade.getUserAuthDataConfigList(userAuthSearchRequest));
    }

    @GetMapping("/userAuth/downloadExcel")
    @ApiOperation("乐桃用户与合作医院数据配置导入模板下载")
    public void downloadUserAuthExcel(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("乐桃用户合作医院配置导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            ClassPathResource cpr = new ClassPathResource("/config/exceltemplate/importLekeUserExcel.xlsx");

            EasyExcelFactory.write(response.getOutputStream(), UserAuthConfigExcel.class).withTemplate(cpr.getInputStream()).sheet().doFill(new ArrayList<>());
        } catch (IOException ex) {
            log.error("乐桃用户合作医院配置导入模板下载异常,异常信息:{}", ex.getMessage());
        }
    }

    @ApiOperation(value = "乐桃用户与合作医院数据配置导入")
    @PostMapping("/userAuth/importUserAuthConfig")
    public Result<Integer> importUserAuthExcel(@NotNull(message = "file对象不能为空")MultipartFile file) throws IOException {
        return userAuthConfigFacade.getImportExcelResult(file, UserUtil.getUserId());
    }
}
