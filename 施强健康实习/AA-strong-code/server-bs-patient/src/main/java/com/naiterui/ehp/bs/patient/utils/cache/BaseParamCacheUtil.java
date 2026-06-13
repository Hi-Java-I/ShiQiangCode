package com.naiterui.ehp.bs.patient.utils.cache;

import java.util.ArrayList;
import java.util.List;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.common.CityVO;
import com.naiterui.ehp.bs.patient.vo.parameters.DepartmentVO;
import com.naiterui.ehp.bs.patient.vo.parameters.DocumentParamVO;
import com.naiterui.ehp.bs.patient.vo.parameters.ParamVO;
import com.naiterui.ehp.bs.patient.vo.parameters.ParametersVO;

/**
 * 基础数据工具类
 * 注:所有拼接缓存key的操作必须附带患者端缓存前缀 PatientConstant.REDIS_PRE_PT

 * @version 2015年7月6日 下午5:26:03 by Amber
 */
public class BaseParamCacheUtil {
    /**
     * 所有基础参数缓存
     */
    private static final String BASE_PARAM_KEY = PatientConstant.REDIS_PRE_PT + "base_params";

    /**
     * 基础参数缓存时长24小时
     */
    // private static final int BASE_PARAM_CACHE_TIME = 60 * 60 * 24;

    /**
     * 城市
     */
    private static final String BASE_PARAM_CITYS = PatientConstant.REDIS_PRE_PT + "base_params_citys_";

    /**
     * <所有省key>
     */
    private static final String CITY_PROVINCE_KEY = PatientConstant.REDIS_PRE_PT + "provinces";
    /**
     * <市>
     */
    // private static final String CITY_CITY = "city";
    /**
     * 科室
     */
    private static final String BASE_PARAM_DEPARTMENT = PatientConstant.REDIS_PRE_PT + "base_params_department_";

    /**
     * <一级科室>
     */
    // private static final String DEPARTMENT_FISRT = "first";
    /**
     * <所有二级科室key>
     */
    private static final String DEPARTMENT_SECEND_KEY = BASE_PARAM_DEPARTMENT + "secend";
    /**
     * 档案默认参数
     */
    private static final String BASE_PARAM_DOCUMENTS = PatientConstant.REDIS_PRE_PT + "document_params_";

    /**
     * 缓存城市数据的版本
     */
    private static final String CITY_PROVINCE_VERSION_KEY = PatientConstant.REDIS_PRE_PT + "pro_city_version";

    /**
     * 缓存科室数据的版本
     */
    private static final String FRIST_DEPARTMENT_VERSION_KEY = PatientConstant.REDIS_PRE_PT + "frist_dep_version";

    /**
     * 获取基础数据
     * @return ParametersVo <基础数据>
     * @History 2015年7月6日 下午5:38:58 by Amber
     */
    public static ParametersVO getBaseParamsFromRedis() {
        return (ParametersVO) RedisUtil.valueOps().getObject(BASE_PARAM_KEY);
    }

    /**
     * 更新基础数据缓存
     * @param parametersVo void <返回值描述>
     * @History 2015年7月6日 下午5:40:42 by Amber
     */
    public static void setBaseParamsToRedis(ParametersVO parametersVo) {
        RedisUtil.valueOps().set(BASE_PARAM_KEY, parametersVo);
        // 处理档案基础信息缓存,每个基础参数信息存入缓存
        if (parametersVo.getDocumParam() != null) {
            setDocumentParamsToRedis(parametersVo.getDocumParam());
        }
        // 处理所有城市缓存，每个省、市、区存入缓存
        if (parametersVo.getCities() != null) {
            setProvincesToRedis(parametersVo.getCities());
        }
        // 处理所有科室缓存，每个科室信息放入缓存
        if (parametersVo.getDepartments() != null) {
            setSecendDepartmentsToRedis(parametersVo.getDepartments());
        }
    }

    /**
     * <获取所有省>
     * @return List<CityVO> <省份信息列表>
     * @History 2015年7月6日 下午5:53:57 by Amber
     */
    // @SuppressWarnings("unchecked")
    // public List<CityVO> getProvincesFromRedis() {
    // return (List<CityVO>) RedisUtils.get(BASE_PARAM_CITYS + CITY_PROVINCE);
    // }
    /**
     * <详细缓存城市信息>
     * @param provinces
     * @return void <返回值描述>
     * @History 2015年7月6日 下午5:56:14 by Amber
     */
    private static void setProvincesToRedis(List<CityVO> provinces) {
        // 缓存所有省列表
        RedisUtil.valueOps().set(CITY_PROVINCE_KEY, provinces);
        // 处理详细数据缓存
        for (CityVO province : provinces) {
            // 缓存单个省份信息
            setCityTORedis(province);
            if (province.getChilds() != null) {
                for (CityVO city : province.getChilds()) {
                    // 缓存单个市信息
                    setCityTORedis(city);
                    if (city.getChilds() != null) {
                        for (CityVO area : city.getChilds()) {
                            // 缓存区信息
                            setCityTORedis(area);
                        }
                    }
                }
            }
        }
    }

    /**
     * <获取单个城市缓存key>
     * @param id 城市id
     */
    private static String getCityKey(Integer id) {
        return BASE_PARAM_CITYS + id;
    }

    /**
     * <获取单个城市缓存信息>
     * @param id 城市id
     * @return CityVO <城市缓存信息>
     * @History 2015年7月6日 下午5:59:53 by Amber
     */
    public static CityVO getCityFromRedis(Integer id) {
        return (CityVO) RedisUtil.valueOps().getObject(getCityKey(id));
    }

    /**
     * <缓存单个城市信息>
     * @param city
     * @return void <返回值描述>
     * @History 2015年7月6日 下午6:03:26 by Amber
     */
    private static void setCityTORedis(CityVO city) {
        RedisUtil.valueOps().set(getCityKey(city.getId()), city);
    }

    /**
     * <获取所有二级科室>
     * @return List<ParamVo> <返回值描述>
     * @History 2015年7月6日 下午6:14:40 by Amber
     */
    // @SuppressWarnings("unchecked")
    // public List<DepartmentVO> getSecendDepartmentsFromRedis() {
    // return (List<DepartmentVO>) RedisUtils.get(BASE_PARAM_DEPARTMENTS);
    // }

    /**
     * <设置二级科室列表缓存>
     * @param departments 科室列表
     * @return void <返回值描述>
     * @History 2015年7月6日 下午6:17:42 by Amber
     */
    private static void setSecendDepartmentsToRedis(List<DepartmentVO> departments) {
        RedisUtil.valueOps().set(DEPARTMENT_SECEND_KEY, departments);
        // 设置科室缓存
        for (DepartmentVO department : departments) {
            setDepartmentToRedis(department);
        }
    }

    /**
     * <单个科室缓存key>
     * @param departmentId 科室id
     */
    private static String getDepartmentKey(Integer departmentId) {
        return BASE_PARAM_DEPARTMENT + departmentId;
    }

    /**
     * <从缓存获取指定科室信息>
     * @param departmentId 科室id
     * @return
     * @return DepartmentVO <科室信息>
     * @History 2015年7月6日 下午6:24:39 by Amber
     */
    public static DepartmentVO getDepartmentFromRedis(Integer departmentId) {
        return (DepartmentVO) RedisUtil.valueOps().getObject(getDepartmentKey(departmentId));
    }

    /**
     * <缓存单个科室>
     * @param department 科室信息
     * @return void <返回值描述>
     * @History 2015年7月6日 下午6:26:38 by Amber
     */
    private static void setDepartmentToRedis(DepartmentVO department) {
        RedisUtil.valueOps().set(getDepartmentKey(department.getId()), department);
    }

    /**
     * <缓存档案相关参数>
     * @param documentParam
     * @return void <返回值描述>
     * @History 2015年7月15日 下午3:36:17 by Amber
     */
    private static void setDocumentParamsToRedis(DocumentParamVO documentParam) {
        // RedisUtils.set(BASE_PARAM_DOCUMENTS, documentParam);

        // 过敏药物
        for (ParamVO param : documentParam.getDefMedications()) {
            setDefaultDocumentParamToRedis(param);
        }

        // 过往病
        for (ParamVO param : documentParam.getDefPastDes()) {
            setDefaultDocumentParamToRedis(param);
        }

        // 家族病
        for (ParamVO param : documentParam.getDefFamDisease()) {
            setDefaultDocumentParamToRedis(param);
        }

        // 酒类
        for (ParamVO param : documentParam.getDefWines()) {
            setDefaultDocumentParamToRedis(param);
        }
    }

    /**
     * <获取单个档案参数缓存key>
     * @param id 档案参数id
     */
    private static String getDocumentParamKey(Integer id) {
        return BASE_PARAM_DOCUMENTS + id;
    }

    /**
     * <设置档案参数缓存>
     * @param param
     * @return void <返回值描述>
     * @History 2015年7月7日 下午10:03:27 by Amber
     */
    private static void setDefaultDocumentParamToRedis(ParamVO param) {
        RedisUtil.valueOps().set(getDocumentParamKey(param.getId()), param);
    }

    /**
     * <获取指定档案默认参数信息>
     * @param id 参数id
     * @return ParamVo <返回值描述>
     * @History 2015年7月7日 下午10:04:56 by Amber
     */
    public static ParamVO getDefaultDoctmentParamFromRedis(Integer id) {
        return (ParamVO) RedisUtil.valueOps().getObject(getDocumentParamKey(id));
    }

    /**
     * <获取城市所有子类城市id列表>
     * @param city
     * @return List<Integer> <返回值描述>
     * @Throws 异常信息
     * @History 2015年11月18日 下午3:11:51 by Amber
     */
    public static List<Integer> getChildCityIds(CityVO city) {
        // 城市id列表
        List<Integer> cityIds = new ArrayList<Integer>();
        if (city.getChilds() != null) {
            // 子类城市id放入列表
            for (CityVO child : city.getChilds()) {
                // 空值跳出
                if (child == null) {
                    continue;
                }
                // 子类城市id
                cityIds.add(child.getId());
                // 获取子类城市的子类城市id列表
                List<Integer> childIds = getChildCityIds(child);
                cityIds.addAll(childIds);
            }
        }
        // 返回子类城市id
        return cityIds;
    }

    public static long getCacheCityVersion() {
        String value = RedisUtil.valueOps().getString(CITY_PROVINCE_VERSION_KEY);
        if (value == null) {
            return 0;
        }
        return Long.parseLong(String.valueOf(value));
    }

    public static long getCacheDepartmentVersion() {
        String value = RedisUtil.valueOps().getString(FRIST_DEPARTMENT_VERSION_KEY);
        if (value == null) {
            return 0;
        }
        return Long.parseLong(String.valueOf(value));
    }

    public static long getCacheDeparmentNextVersion() {
        return RedisUtil.keyOps().incr(FRIST_DEPARTMENT_VERSION_KEY);
    }

    public static long getCacheCityNextVersion() {
        return RedisUtil.keyOps().incr(CITY_PROVINCE_VERSION_KEY);
    }

}
