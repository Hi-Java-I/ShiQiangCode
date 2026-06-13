package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital;

import com.drstrong.health.common.dto.HospitalShippingAddressDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigHospitalBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigPageDoctorBO;
import com.naiterui.ehp.bs.doctor.dto.ConfigInfoDTO;
import com.naiterui.ehp.bs.doctor.dto.DoctorConfigDTO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalFileFacade;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.ConfigPreviewLogRequest;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IHospitalService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 合作医院工具配置
 *
 * @author lsx
 * @date 2024/03/19 15:00
 */
@Slf4j
@RestController
@RequestMapping("/cooperation/config")
@Validated
public class CooperationHospitalConfigController {

    @Resource
    private CooperationHospitalConfigFacade cooperationHospitalConfigFacade;

    @Resource
    private CooperationHospitalFileFacade cooperationHospitalFileFacade;

    @Resource
    private IHospitalService hospitalService;

    @Resource
    private IDoctorService doctorService;

    @ApiOperation("模糊查询医院列表")
    @GetMapping("/hospital/list")
    @ResponseBody
    public Result<List<ConfigHospitalBO>> findByName(String name){
        return Result.success(hospitalService.findByName(name));
    }
    @ApiOperation("模糊查询医生列表")
    @GetMapping("/doctor/list")
    @ResponseBody
    public Result<List<ConfigPageDoctorBO>> findByCondition(@NotNull(message = "真实医院ID不能为空") Long realHospitalId, String condition){
        return Result.success(doctorService.findByCondition(realHospitalId,condition));
    }
    @ApiOperation("获取科室图标列表")
    @GetMapping("/department/icon")
    @ResponseBody
    public Result<List<String>> findAllIcon(){
        return Result.success(cooperationHospitalConfigFacade.findAllIcon());
    }

    @ApiOperation("更新合作模式完成状态")
    @GetMapping("/complete/update")
    @ResponseBody
    public Result<Void> updateCompleteStatus(@NotNull(message = "ID不能为空") Long id){
        cooperationHospitalConfigFacade.updateCompleteStatus(id);
        return Result.success();
    }
    @ApiOperation("个人合作保存/编辑")
    @PostMapping("/doctor/saveOrUpdate")
    @ResponseBody
    public Result<Long> saveDoctorConfigInfo(@RequestBody DoctorConfigDTO doctorConfigDTO){
        return Result.success(cooperationHospitalConfigFacade.saveDoctorConfigInfo(doctorConfigDTO));
    }

    @ApiOperation("个人合作详情")
    @GetMapping("/doctor/info")
    @ResponseBody
    public Result<DoctorConfigDTO> findDoctorInfo(@NotNull(message = "ID不能为空") Long id){
        return Result.success(cooperationHospitalConfigFacade.findDoctorInfo(id));
    }

    @ApiOperation("个人合作预览")
    @GetMapping("/doctor/preview")
    @ResponseBody
    public Result<DoctorInfoVO> previewDoctorInfo(@NotNull(message = "ID不能为空") Long id){
        return Result.success(cooperationHospitalConfigFacade.previewDoctorInfo(id));
    }

    @ApiOperation("医院、科室合作保存/编辑")
    @PostMapping("/hosdep/saveOrUpdate")
    @ResponseBody
    public Result<Void> saveHosdepConfigInfo(@RequestBody ConfigInfoDTO configInfoDTO){
        cooperationHospitalConfigFacade.saveHosdepConfigInfo(configInfoDTO);
        return Result.success();
    }

    @ApiOperation("医院、科室合作详情")
    @GetMapping("/hosdep/info")
    @ResponseBody
    public Result<ConfigInfoDTO> findConfigInfo(@NotNull(message = "真实医院ID不能为空") Long realHospitalId){
        return Result.success(cooperationHospitalConfigFacade.findConfigInfo(realHospitalId));
    }

    @ApiOperation("预览记录日志")
    @PostMapping("/preview/log")
    @ResponseBody
    public Result<Void> recordPreviewLog(@RequestBody ConfigPreviewLogRequest configPreviewLogRequest){
        cooperationHospitalConfigFacade.recordPreviewLog(configPreviewLogRequest);
        return Result.success();
    }

    @ApiOperation("上传知情同意书")
    @GetMapping("/upload/consent")
    @ResponseBody
    public Result<String> uploadConsent(@RequestParam("hospitalId") Long hospitalId,
                                        @RequestParam("hospitalName") String hospitalName) {
        return Result.success(cooperationHospitalFileFacade.uploadPdfFileByDefaultHtml(hospitalId, hospitalName));
    }

    @ApiOperation("医生公众号对接文档")
    @GetMapping("/official-account/docking")
    @ResponseBody
    public Result<String> getOfficialAccountDocking() {
        return Result.success(cooperationHospitalFileFacade.getOfficialAccountDocking(), "");
    }

    @ApiOperation("获取权限部门")
    @GetMapping("/sub-department/get")
    @ResponseBody
    public Result<List<ErpDepartmentVO>> getSubDepartment() {
        return Result.success(cooperationHospitalConfigFacade.getSubDepartment());
    }

    /**
     * 获取合作医院的发货地址
     *
     * @param hospitalId 合作医院id
     * @return
     */
    @GetMapping("/getCooperationHospitalShippingAddress")
    public Result<HospitalShippingAddressDTO> getCooperationHospitalShippingAddress(@RequestParam("hospitalId") Long hospitalId) {
        return Result.success(cooperationHospitalConfigFacade.getCooperationHospitalShippingAddress(hospitalId));
    }

    /**
     * 获取合作医院的发货地址
     *
     * @param hospitalId 医院id（dr_hospital表的id）
     * @return
     */
    @GetMapping("/getHospitalShippingAddress")
    public Result<HospitalShippingAddressDTO> getHospitalShippingAddress(@RequestParam("hospitalId") Long hospitalId) {
        return Result.success(cooperationHospitalConfigFacade.getHospitalShippingAddress(hospitalId));
    }

}
