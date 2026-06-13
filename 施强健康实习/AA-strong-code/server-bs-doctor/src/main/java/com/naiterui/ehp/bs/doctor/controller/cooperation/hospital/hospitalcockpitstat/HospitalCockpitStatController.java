package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital.hospitalcockpitstat;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.common.base.Result;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.util.DateUtils;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat.DepartmentCockpitStatBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat.DoctorCockpitStatBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat.HospitalCockpitStatBO;
import com.naiterui.ehp.bs.doctor.constants.StringConstants;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.FileUploadFacade;
import com.naiterui.ehp.bs.doctor.handler.CockpitStatDataHandler;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.export.DeptDataStatExcel;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.export.DoctorDataStatExcel;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.export.HospitalDataStatExcel;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CockpitStatDepartmentRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CockpitStatCommonRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CockpitStatRequest;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

import static com.alibaba.excel.util.DateUtils.DATE_FORMAT_14;


/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/15
 * Time: 16:05
 *
 * @author Administrator
 */
@Slf4j
@Controller
@RequestMapping("/cockpitstat/stat")
@Validated
public class HospitalCockpitStatController {

    @Resource
    private CockpitStatDataHandler cockpitStatDataHandler;

    @Resource
    private FileUploadFacade fileUploadFacade;

    @ApiOperation(value = "导出合作医生模式-医生日月累积动态")
    @PostMapping("/doctor/export-doctor-day-month-stat")
    @SneakyThrows
    @ResponseBody
    public Result<String> exportDoctorDayAndMonthStatData(@RequestBody @Valid CockpitStatCommonRequest cockpitStatCommonRequest) {
        List<DoctorCockpitStatBO> cockpitStatStatVOList = cockpitStatDataHandler.getDoctorCockpitStatDataList(cockpitStatCommonRequest);
        setDoctorCockpitValue(cockpitStatStatVOList);

        // 设置防止中文名乱码
        String fileName = StringConstants.STR_DOCTOR_DAY_MONTH_STAT + "_" + DateUtils.format(LocalDateTime.now(), DATE_FORMAT_14);

        // 构建写入到excel文件的数据
        List<DoctorDataStatExcel> userExcels = BeanUtil.copyToList(cockpitStatStatVOList, DoctorDataStatExcel.class);
        //字节流
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        EasyExcelFactory.write(bos, DoctorDataStatExcel.class).registerWriteHandler(excelStyleSet()).sheet(StringConstants.STR_DOCTOR_DAY_MONTH_STAT).doWrite(userExcels);

        Result<String> result = new Result<>();
        result.setData(fileUploadFacade.uploadStorageFile(fileName, bos.toByteArray()));
        return result;
    }

    @ApiOperation(value = "导出合作医院/科室模式-医生日月累积动态")
    @PostMapping("/hospitalAndDepartment/export-doctor-day-month-stat")
    @SneakyThrows
    @ResponseBody
    public Result<String> exportDepartmentDoctorDayAndMonthStatData(@Valid @RequestBody CockpitStatDepartmentRequest cockpitStatDepartmentRequest) {
        List<DoctorCockpitStatBO> doctorStatList = cockpitStatDataHandler.getDepartmentCockpitStatDataList(cockpitStatDepartmentRequest);
        setDoctorCockpitValue(doctorStatList);

        // 设置防止中文名乱码
        String fileName = StringConstants.STR_HOSPITAL_DEPARTMENT_DOCTOR_DAY_MONTH_STAT + "_" + DateUtils.format(LocalDateTime.now(), DATE_FORMAT_14);

        // 构建写入到excel文件的数据
        List<DoctorDataStatExcel> userExcels = BeanUtil.copyToList(doctorStatList, DoctorDataStatExcel.class);

        //字节流
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        EasyExcelFactory.write(bos, DoctorDataStatExcel.class).registerWriteHandler(excelStyleSet()).sheet(StringConstants.STR_HOSPITAL_DEPARTMENT_DOCTOR_DAY_MONTH_STAT).doWrite(userExcels);
        Result<String> result = new Result<>();
        result.setData(fileUploadFacade.uploadStorageFile(fileName, bos.toByteArray()));
        return result;
    }

    @ApiOperation(value = "导出合作科室-科室日月累积动态")
    @PostMapping("/department/export-department-day-month-stat")
    @SneakyThrows
    @ResponseBody
    public Result<String> exportDepartmentStatData(@RequestBody @Valid CockpitStatCommonRequest cockpitStatCommonRequest) {
        List<DepartmentCockpitStatBO> cockpitStatStatVOList = cockpitStatDataHandler.getDepartmentCockpitStatDataList(cockpitStatCommonRequest);
        setDepartmentCockpitValue(cockpitStatStatVOList);

        // 设置防止中文名乱码
        String fileName = StringConstants.STR_DEPARTMENT_DAY_MONTH_STAT + "_" + DateUtils.format(LocalDateTime.now(), DATE_FORMAT_14);

        // 构建写入到excel文件的数据
        List<DeptDataStatExcel> userExcels = BeanUtil.copyToList(cockpitStatStatVOList, DeptDataStatExcel.class);

        //字节流
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        EasyExcelFactory.write(bos, DeptDataStatExcel.class).registerWriteHandler(excelStyleSet()).sheet(StringConstants.STR_DEPARTMENT_DAY_MONTH_STAT).doWrite(userExcels);
        Result<String> result = new Result<>();
        result.setData(fileUploadFacade.uploadStorageFile(fileName, bos.toByteArray()));
        return result;
    }

    @ApiOperation(value = "导出合作医院模式-医院日月累积动态")
    @PostMapping("/hospital/export-hospital-month-day-stat-data")
    @SneakyThrows
    @ResponseBody
    public Result<String> exportDepartmentCockpitStatData(@RequestBody @Valid CockpitStatCommonRequest cockpitStatCommonRequest) {
        List<HospitalCockpitStatBO> hospitalCockpitStatBOList = cockpitStatDataHandler.getHospitalCockpitStatDataList(cockpitStatCommonRequest);
        setHospitalCockpitValue(hospitalCockpitStatBOList);

        // 设置防止中文名乱码
        String fileName = StringConstants.STR_HOSPITAL_DAY_MONTH_STAT + "_" + DateUtils.format(LocalDateTime.now(), DATE_FORMAT_14);

        // 构建写入到excel文件的数据
        List<HospitalDataStatExcel> userExcels = BeanUtil.copyToList(hospitalCockpitStatBOList, HospitalDataStatExcel.class);

        //字节流
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        EasyExcelFactory.write(bos, HospitalDataStatExcel.class).registerWriteHandler(excelStyleSet()).sheet(StringConstants.STR_HOSPITAL_DAY_MONTH_STAT).doWrite(userExcels);
        Result<String> result = new Result<>();
        result.setData(fileUploadFacade.uploadStorageFile(fileName, bos.toByteArray()));
        return result;
    }

    @ApiOperation(value = "导出合作医院模式-科室日月累积动态")
    @PostMapping("/hospital/export-department-day-month-stat")
    @SneakyThrows
    @ResponseBody
    public Result<String> exportHospitalDepartmentDayAndMonthStatData(@RequestBody @Valid CockpitStatRequest cockpitStatRequest) {
        List<DepartmentCockpitStatBO> departmentStatList = cockpitStatDataHandler.getHospitalDepartmentStatList(cockpitStatRequest);
        setDepartmentCockpitValue(departmentStatList);

        // 设置防止中文名乱码
        String fileName = StringConstants.STR_HOSPITAL_DEPARTMENT_DAY_MONTH_STAT + "_" + DateUtils.format(LocalDateTime.now(), DATE_FORMAT_14);

        // 构建写入到excel文件的数据
        List<DeptDataStatExcel> userExcels = BeanUtil.copyToList(departmentStatList, DeptDataStatExcel.class);
        //字节流
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        EasyExcelFactory.write(bos, DeptDataStatExcel.class).registerWriteHandler(excelStyleSet()).sheet(StringConstants.STR_HOSPITAL_DEPARTMENT_DAY_MONTH_STAT).doWrite(userExcels);
        Result<String> result = new Result<>();
        result.setData(fileUploadFacade.uploadStorageFile(fileName, bos.toByteArray()));
        return result;
    }

    /**
     * 患者满意度补充%显示
     * @param departmentStatList 查询的目标列表
     */
    private void setDepartmentCockpitValue(List<DepartmentCockpitStatBO> departmentStatList){
        departmentStatList.forEach(departmentCockpitStatBO->{
            if(StringUtils.isNotEmpty(departmentCockpitStatBO.getPatient_satisficing())) {
                departmentCockpitStatBO.setPatient_satisficing(departmentCockpitStatBO.getPatient_satisficing()+"%");
            }
        });
    }

    /**
     * 患者满意度补充%显示
     * @param hospitalCockpitStatBOList
     */
    private void setHospitalCockpitValue(List<HospitalCockpitStatBO> hospitalCockpitStatBOList){
        hospitalCockpitStatBOList.forEach(hospitalCockpitStatBO->{
            if(StringUtils.isNotEmpty(hospitalCockpitStatBO.getPatient_satisficing())) {
                hospitalCockpitStatBO.setPatient_satisficing(hospitalCockpitStatBO.getPatient_satisficing()+"%");
            }
        });
    }

    /**
     * 患者满意度补充%显示
     * @param cockpitStatStatVOList
     */
    private void setDoctorCockpitValue(List<DoctorCockpitStatBO> cockpitStatStatVOList){
        cockpitStatStatVOList.forEach(doctorCockpitStatBO -> {
            if(StringUtils.isNotEmpty(doctorCockpitStatBO.getPatient_satisficing())) {
                doctorCockpitStatBO.setPatient_satisficing(doctorCockpitStatBO.getPatient_satisficing()+"%");
            }
        });
    }


    /**
     * 默认的样式设置
     *
     * @return 样式信息
     */
    private static HorizontalCellStyleStrategy excelStyleSet() {
        // 头的策略
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        WriteFont headWriteFont = new WriteFont();
        headWriteFont.setFontHeightInPoints((short) 12);
        headWriteCellStyle.setWriteFont(headWriteFont);
        // 内容的策略
        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        WriteFont contentWriteFont = new WriteFont();
        // 字体大小
        contentWriteFont.setFontHeightInPoints((short) 10);
        contentWriteCellStyle.setWriteFont(contentWriteFont);
        return new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);
    }
}
