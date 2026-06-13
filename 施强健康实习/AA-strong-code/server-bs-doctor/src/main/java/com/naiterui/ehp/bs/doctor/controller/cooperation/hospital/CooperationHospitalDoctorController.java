package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalDoctorFacade;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.AreaDoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DepartmentDoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.HospitalConfigSimpleVO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.ConfigureInfoSearchRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SearchDoctorInfoRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 合作医院查询相关医生信息
 * <p>目前这部分信息都是后端手动配置的，之后需要产品进行重构</p>
 *
 * @author liuqiuyi
 * @date 2022/12/15 15:00
 */
@Slf4j
@RestController
@RequestMapping("/inner/cooperation")
@Validated
public class CooperationHospitalDoctorController {
    private static final String SECRET_KEY = "4332adba-9b2d-48a6-bf55-d0af5daa6483";

    @Resource
    CooperationHospitalDoctorFacade cooperationHospitalDoctorFacade;

    @Resource
    private CooperationHospitalConfigFacade cooperationHospitalConfigFacade;

    /**
     * 保存参数信息
     *
     * @author liuqiuyi
     * @date 2022/12/16 23:28
     */
    @PostMapping("/save/configure")
    public Result<Object> saveConfigureInfo(@RequestBody SaveConfigureInfoRequest saveConfigureInfoRequest) {
        Assert.isTrue(StrUtil.equals(saveConfigureInfoRequest.getSecretKey(), SECRET_KEY), "非法调用!!");
        cooperationHospitalDoctorFacade.saveConfigureInfo(saveConfigureInfoRequest);
        return Result.success();
    }

    /**
     * 查询区域下所有的医生信息和科室概要信息
     *
     * @author liuqiuyi
     * @date 2022/12/15 15:10
     */
    @GetMapping("/area/doctor-info")
    public Result<AreaDoctorInfoVO> areaDoctorInfoQuery(@NotNull(message = "区域id不能为空") Long areaId, @NotNull(message = "医院id不能为空") Long hospitalId) {
        return Result.success(cooperationHospitalDoctorFacade.areaDoctorInfoQuery(areaId, hospitalId));
    }

    /**
     * 搜索医生列表信息(单独用于医生搜索，避免多余的数据查询以及调用)
     * @param searchDoctorInfoRequest
     * @return Result<List<DoctorInfoVO>>
     */
    @PostMapping("/getSearchDoctorList")
    public Result<List<DoctorInfoVO>> getSearchDoctorInfoList(@RequestBody @Validated SearchDoctorInfoRequest searchDoctorInfoRequest){
        return Result.success(cooperationHospitalDoctorFacade.getSearchDoctorInfoList(searchDoctorInfoRequest));
    }

    /**
     * 获取医院下某个科室的信息
     *
     * @author liuqiuyi
     * @date 2022/12/15 17:47
     */
    @GetMapping("/department/doctor-info")
    public Result<DepartmentDoctorInfoVO> departmentDoctorInfoQuery(@NotNull(message = "区域id不能为空") Long areaId,
                                                                    @NotNull(message = "医院id不能为空") Long hospitalId,
                                                                    @NotNull(message = "科室id不能为空") Long departmentId) {
        return Result.success(cooperationHospitalDoctorFacade.departmentDoctorInfoQuery(areaId, hospitalId, departmentId));
    }

    /**
     * 获取某个区域某个医院下所有的医生id
     *
     * @param areaId     区域id
     * @param hospitalId 医院id
     * @return 医生的账户中心id
     * @author liuqiuyi
     * @date 2022/12/19 13:57
     */
    @GetMapping("/area/doctorId/get")
    public ResponseVO<List<Long>> queryDoctorIdByAreaIdAndHospitalId(@NotNull(message = "区域id不能为空") Long areaId, @NotNull(message = "医院id不能为空") Long hospitalId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, cooperationHospitalDoctorFacade.queryDoctorIdByAreaIdAndHospitalId(areaId, hospitalId));
    }


    /**
     * 合作医院配置查询
     */
    @PostMapping("/configure/search")
    public Result<List<HospitalConfigSimpleVO>> searchHospitalConfigure(@RequestBody @Validated ConfigureInfoSearchRequest configureInfoSearchRequest) {
        return Result.success(cooperationHospitalConfigFacade.searchHospitalConfigure(configureInfoSearchRequest));
    }
}
