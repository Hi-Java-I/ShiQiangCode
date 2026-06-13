package com.naiterui.ehp.bs.doctor.handler;

import cn.strong.common.utils.JsonUtils;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat.DepartmentCockpitStatBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat.DoctorCockpitStatBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat.HospitalCockpitStatBO;
import com.naiterui.ehp.bs.doctor.enums.CockpitStatEnum;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DepartmentResultResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DoctorResultResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.HospitalResultResponse;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CockpitStatDepartmentRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CockpitStatCommonRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CockpitStatRequest;
import com.naiterui.ehp.bs.doctor.utils.HttpRequestUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/16
 * Time: 15:44
 *
 * @author Administrator
 */

@Component
public class CockpitStatDataHandler {

    @Value("${bigdata.stat.request.url}")
    public String reqUrl;

    @Value("${letao.cockpit.app.appid}")
    public String appId;

    private static final Map<Integer, String> CONFIG_MAP = new HashMap<>();

    static {
        //合作医生模式-医生日月累积动态
        CONFIG_MAP.put(0, "/healthDbApi/api/cooperate_hospital/doctor/getDoctorAppStatic");

        //合作医院/科室模式-医生日月累积动态
        CONFIG_MAP.put(1, "/healthDbApi/api/cooperate_hospital/hospitalAndDepartment/getDoctorAppStatic");

        //合作科室模式-科室日月累积动态
        CONFIG_MAP.put(2, "/healthDbApi/api/cooperate_hospital/department/getDepartmentAppStatic");

        //合作医院模式-医院日月累积动态
        CONFIG_MAP.put(3, "/healthDbApi/api/cooperate_hospital/hospital/getHospitalAppStatic");

        //合作医院模式-科室日月累积动态
        CONFIG_MAP.put(4, "/healthDbApi/api/cooperate_hospital/hospital/getDepartmentAppStatic");
    }

    /**
     * 手机端合作医生模式-医生日月累积动态
     *
     * @return List<DoctorCockpitStatStatBO>
     */
    public List<DoctorCockpitStatBO> getDoctorCockpitStatDataList(CockpitStatCommonRequest cockpitStatCommonRequest) {
        String reqParams = JsonUtils.toJSONString(cockpitStatCommonRequest);
        String strResult = HttpRequestUtil.doPostRequest(reqUrl + CONFIG_MAP.get(CockpitStatEnum.COOPERATION_DOCTOR_DAY_MONTH.getCode()), reqParams, appId);
        //解析json对象
        return getDoctorCockpitStatBOList(strResult);
    }

    /**
     * 手机端合作医院/科室模式-医生日月累积动态
     * @return String
     */
    public List<DoctorCockpitStatBO> getDepartmentCockpitStatDataList(CockpitStatDepartmentRequest cockpitStatDepartmentRequest) {
        String reqParams = JsonUtils.toJSONString(cockpitStatDepartmentRequest);
        String strResult = HttpRequestUtil.doPostRequest(reqUrl + CONFIG_MAP.get(CockpitStatEnum.COOPERATION_HOSPITAL_AND_DEPARTMENT_DAY_MONTH.getCode()), reqParams, appId);
        //解析json对象
        return getDoctorCockpitStatBOList(strResult);
    }

    /**
     * 获取需要导出的数据列表
     * @param strResult 返回结果
     * @return List<DoctorCockpitStatBO>
     */
    private List<DoctorCockpitStatBO> getDoctorCockpitStatBOList(String strResult){
        if (StringUtils.isEmpty(strResult)) {
            return Collections.emptyList();
        }
        DoctorResultResponse resultResponse = JsonUtils.parseObject(strResult, DoctorResultResponse.class);
        if(resultResponse.success && CollectionUtils.isNotEmpty(resultResponse.getData())) {
            return resultResponse.getData();
        }
        return Collections.emptyList();
    }

    /**
     * 获取需要导出的数据列表
     * @param strResult 返回结果
     * @return List<DepartmentCockpitStatBO>
     */
    private List<DepartmentCockpitStatBO> getDepartmentCockpitStatBOList(String strResult){
        if (StringUtils.isEmpty(strResult)) {
            return Collections.emptyList();
        }

        //解析json对象
        DepartmentResultResponse resultResponse = JsonUtils.parseObject(strResult, DepartmentResultResponse.class);
        if(resultResponse.success && CollectionUtils.isNotEmpty(resultResponse.getData())){
            return resultResponse.getData();
        }
        return Collections.emptyList();
    }

    /**
     * 合作科室日月累计
     * @param cockpitStatCommonRequest 统计请求参数
     * @return List<DepartmentCockpitStatBO>
     */
    public List<DepartmentCockpitStatBO> getDepartmentCockpitStatDataList(CockpitStatCommonRequest cockpitStatCommonRequest){
        String reqParams = JsonUtils.toJSONString(cockpitStatCommonRequest);
        String strResult = HttpRequestUtil.doPostRequest(reqUrl + CONFIG_MAP.get(CockpitStatEnum.COOPERATION_DEPARTMENT_AND_DAY_MONTH.getCode()), reqParams, appId);
        return getDepartmentCockpitStatBOList(strResult);
    }

    /**
     * 手机端合作医院模式-手机端合作医院模式-科室日月累积动态
     * @param cockpitStatRequest 统计请求参数
     * @return List<DepartmentCockpitStatBO>
     */
    public List<DepartmentCockpitStatBO> getHospitalDepartmentStatList(CockpitStatRequest cockpitStatRequest){
        String reqParams = JsonUtils.toJSONString(cockpitStatRequest);
        String strResult = HttpRequestUtil.doPostRequest(reqUrl + CONFIG_MAP.get(CockpitStatEnum.COOPERATION_HOSPITAL_DEPARTMENT_DAY_MONTH.getCode()), reqParams, appId);
        //解析json对象
        return getDepartmentCockpitStatBOList(strResult);
    }

    /**
     *  手机端合作医院模式-医院日月累积动态
     * @param cockpitStatCommonRequest 统计请求参数
     * @return List<HospitalCockpitStatBO>
     */
    public List<HospitalCockpitStatBO> getHospitalCockpitStatDataList(CockpitStatCommonRequest cockpitStatCommonRequest){
        String reqParams = JsonUtils.toJSONString(cockpitStatCommonRequest);
        String strResult = HttpRequestUtil.doPostRequest(reqUrl + CONFIG_MAP.get(CockpitStatEnum.COOPERATION_HOSPITAL_DAY_MONTH.getCode()), reqParams, appId);
        if (StringUtils.isEmpty(strResult)) {
            return Collections.emptyList();
        }

        //解析json对象
        HospitalResultResponse resultResponse = JsonUtils.parseObject(strResult, HospitalResultResponse.class);
        if(resultResponse.success && CollectionUtils.isNotEmpty(resultResponse.getData())){
            return resultResponse.getData();
        }
        return Collections.emptyList();
    }
}
