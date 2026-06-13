package com.naiterui.ehp.bs.doctor.fegin;


import cn.strong.common.base.Result;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.response.BannerInfoResponse;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bs.doctor.reponse.CmsCityResponse;
import com.naiterui.ehp.bs.doctor.reponse.CmsHospitalResponse;
import com.naiterui.ehp.bs.doctor.request.CmsHospitalQuery;
import com.naiterui.ehp.bs.doctor.request.ModifyUnitRequest;
import com.naiterui.ehp.bs.doctor.vo.CityVO;
import com.naiterui.ehp.bs.doctor.vo.DoctorAssistantServiceStatisticsVO;
import com.naiterui.ehp.bs.doctor.vo.HospitalSourceVo;
import com.naiterui.ehp.bs.doctor.vo.activity.ActivityReleationVO;
import com.naiterui.ehp.bs.doctor.vo.activity.ActivityTemplateVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;


@FeignClient(name = ServiceNameConstants.CMS, configuration = FeignConfiguration.class)
public interface ICmsFeignClient {

    /**
     * 当前是否有效活动
     * @param type
     * @return
     */
    @Deprecated
	@GetMapping(value = "inner/activity/ifExistValidActivity")
    boolean ifExistValidActivity(@RequestParam("type") Integer type);

    /**
     * 有效活动列表
     * @param type
     * @return
     */
    @Deprecated
	@GetMapping(value = "inner/activity/validActivityList")
    List<ActivityTemplateVO> validActivityList(@RequestParam("type") Integer type);

    /**
     * 活动药品列表
     * @param activityTemplateId
     * @return
     */
    @Deprecated
    @GetMapping(value = "inner/activity/medication/list")
    List<ActivityReleationVO> activityMedicationList(@RequestParam("activityTemplateId") Long activityTemplateId);


    /**
     * 获取医生的医助服务统计信息
     *
     * @param ucDoctorId 医生用户中心id
     * @param yearMonth  年月 yyyy-MM
     * @return {@link DoctorAssistantServiceStatisticsVO}
     */
    @GetMapping("inner/bigData/getDoctorAssistantServiceStatisticsResponseVo")
    DoctorAssistantServiceStatisticsVO getDoctorAssistantServiceStatistics(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                           @RequestParam("yearMonth") String yearMonth);

    /**
     * 获取该医生与患者的服务次数
     */
    @GetMapping("inner/bigData/getCurrentDateTotalServiceTimesByUcDoctorIdAndUcPatientId")
    Integer getCurrentDateTotalServiceTimesByUcDoctorIdAndUcPatientId(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                      @RequestParam("ucPatientId") Long ucPatientId);

    @PostMapping("inner/patient/drug/blacklist/getInDrugBlacklistByPatientIdAndSkuIds")
    List<Long> getInDrugBlacklistByPatientIdAndSkuIds(@RequestParam Long patientId,
                                                      @RequestBody List<Long> skuIds);

    @PostMapping("/inner/sys/user/simple/info/batch")
    List<SimpleUcUserVO> simpleInfoByIdList(@RequestBody List<Long> idList);

    @PostMapping("/inner/activityTemplate/expiredExitGroup/check")
    Boolean expiredExitGroupCheck(@RequestParam("activityTemplateId") Long activityTemplateId);

    @GetMapping("/inner/hospital/get/id")
    HospitalVO queryById(@RequestParam("id") Long id);

    @PostMapping("/inner/hospital/list/id")
    List<HospitalVO> listByIds(@RequestBody Set<Long> ids);

    @GetMapping("/inner/city/parent/list")
    List<CityVO> queryParentList(@RequestParam("id") Long id, @RequestParam("type") Integer type);

    @GetMapping("/inner/hospital/NumSource/detail")
    HospitalSourceVo queryByHospitalId(@RequestParam("id") Long id);

    @GetMapping("/inner/maintain/unit/getUnitById")
    CmsHospitalResponse getHospitalById(@RequestParam(value = "unitId") Integer unitId);

    @PostMapping("/inner/maintain/unit/modifyUnit")
    Result modifyUnit(@RequestBody ModifyUnitRequest request);

    @GetMapping("/inner/maintain/unit/getCity")
    List<CmsCityResponse> getCity();

    @PostMapping("/inner/maintain/unit/pageExistUnitByName")
    PageResult<CmsHospitalResponse> pageExistUnitByName(@RequestBody CmsHospitalQuery hospitalQuery);

    @PostMapping("/inner/banner/listByIds")
    List<BannerInfoResponse> listByIds(@RequestBody List<Long> ids);
}
