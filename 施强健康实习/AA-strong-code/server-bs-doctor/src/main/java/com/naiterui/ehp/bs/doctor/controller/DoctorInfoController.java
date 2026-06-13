package com.naiterui.ehp.bs.doctor.controller;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.product.model.dto.DictDTO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.enums.DrTitleEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.doctor.service.IDepartmentService;
import com.naiterui.ehp.bs.doctor.utils.LimitValueConfig;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description 医生相关信息：如科室、职称 、出诊时间等
 */
@Api(tags = "doctorInfoApi")
@RequestMapping("doctorInfo")
@Controller
public class DoctorInfoController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorInfoController.class);

    @Autowired
    private IDepartmentService departmentService;

    @Autowired
    private ProductFeignPlus productFeignPlus;

    @Value("${tencent.app.new.id}")
    private String tencentWbAppId;

    @Value("${tencent.new.licence}")
    private String tencentWbLicence;

    /**
     * 职业科室展示配置(K-职业类型,V-展示科室ID列表)
     */
    @Value(value = "#{${career.department.config:{\"2\": \"1,144,199,297,296,16,290\",\"3\": \"6,301,302,250,251,303,305\"}}}")
    private Map<String, String> careerDepartmentConfig;

    @ApiOperation(value = "获取医生职业类型集合", httpMethod = "GET")
    @GetMapping("doctorCareerTypeInfo")
    @ResponseBody
    public ResponseVO<List<DictDTO>> getDoctorCareerTypeInfo() {
        return PublicService.returnResponseVO(productFeignPlus.getDictByType("DOCTOR_CAREER"));
    }

    /**
     * 获取科室和职称
     * @return
     */
    @ApiOperation(value = "获取科室和职称", notes = "获取科室和职称", httpMethod = "POST")
    @RequestMapping("departmentAndTitle")
    @ResponseBody
    public ResponseVO<DepartmentAndTitleVO> getDepartmentAndTitle(@RequestParam(value = "careerType", defaultValue = "1") Integer careerType) throws BusinessException {
        DepartmentAndTitleVO departmentAndTitleVO = new DepartmentAndTitleVO();
        try {
            //科室信息
            String departmentIdStr = careerDepartmentConfig.get(careerType.toString());
            if (StrUtil.isNotEmpty(departmentIdStr)) {
                departmentAndTitleVO.setDepartmentList(departmentService.getCascadeDedepartmentList(Arrays.stream(departmentIdStr.split(",")).filter(s -> !s.isEmpty()).map(s -> Integer.valueOf(s.trim())).collect(Collectors.toList())));
            } else {
                departmentAndTitleVO.setDepartmentList(departmentService.getCascadeDedepartmentList(null));
            }
            //职称信息
            departmentAndTitleVO.setTitleList(DrTitleEnum.getByCareerType(careerType).stream().map(s -> DoctorTitleVO.builder()
                            .titleId(s.getCode())
                            .titleName(s.getName())
                            .build())
                    .collect(Collectors.toList()));
        } catch (Exception e) {
            LOGGER.error("获取职称科室异常");
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        return PublicService.returnResponseVO(departmentAndTitleVO);
    }


    /**
     * V2.5.0 新版蹦首页全局配置参数获取接口
     * DoctorInfoController.globalConfig()
     * @Date 2016年6月22日
     * @since 2.5.0 [2.16新增首页宣教未读标识]
     * @return
     */
    @ApiOperation(value = "取首页全局配置参数", notes = "获取首页全局配置参数", httpMethod = "POST")
    @RequestMapping("globalConfig")
    @ResponseBody
    public ResponseVO<GloableConfigVo> globalConfig(Long doctorId) throws BusinessException {

        try {

            GloableConfigVo globleConfigVO = new GloableConfigVo();
            // 初化药品用法用量列表
            globleConfigVO.initMedicationDefault();
            // 登陆失败联系客服电话
            globleConfigVO.setCustomerServPhone(ConfigUtil.getString("init.server.phone"));
            // 服药时间
            globleConfigVO.setMedicineEatTime(ConfigUtil.getString("init.server.medicine.eatTime"));
            // 购药单位
            globleConfigVO.setMedicineUnit(ConfigUtil.getString("init.medicine.unit"));
            // 药品用法
            globleConfigVO.setMedicineDirection(ConfigUtil.getString("init.medicine.direction"));
            // 医生勿扰提示语
            List<String> contentList = new ArrayList<>();
            contentList.add(ConfigUtil.getString("distrub.content1"));
            contentList.add(ConfigUtil.getString("distrub.content2"));
            contentList.add(ConfigUtil.getString("distrub.content3"));
            contentList.add(ConfigUtil.getString("distrub.content4"));
            contentList.add(ConfigUtil.getString("distrub.content5"));
            globleConfigVO.setDistrubList(contentList);
            // app分享主题
            globleConfigVO.setAppSpreadTitle(ConfigUtil.getString("app.spread.title"));
            // app分享医生内容
            globleConfigVO.setAppSpreadDrContent(ConfigUtil.getString("app.spread.dr.content"));
            // app分享患者内容
            globleConfigVO.setAppSpreadPtContent(ConfigUtil.getString("app.spread.pt.content"));
            // 患者账号禁用内容
            globleConfigVO.setPtDisabledContent(ConfigUtil.getString("dr.patient.accountdisabled.content"));
            // 大白云诊客服服务时间
            globleConfigVO.setServerTime(ConfigUtil.getString("pa.wroktime"));

            // 图文咨询默认价格列表(单位分)
            String chargeListStr = ConfigUtil.getString("consult.charge.list.v2");
            List<Integer> chargeList = StringUtil.convertIntegerStr2List(chargeListStr, ",");
            globleConfigVO.setConsultChargeList(chargeList);

            // 极限值设
            LimitValueVO limitValueVO = LimitValueConfig.getLimitConfig();

            globleConfigVO.setLimitValue(limitValueVO);
            String redMsg = ConfigUtil.getString(PropertyValueConstants.BATCH_MESSAGE_RED_MSG);
            String greenMsg = ConfigUtil.getString(PropertyValueConstants.BATCH_MESSAGE_GREEN_MSG);
            String defaultMsg = ConfigUtil.getString(PropertyValueConstants.BATCH_MESSAGE_DEFAULT_MSG);
            globleConfigVO.setRedMsg(redMsg);
            globleConfigVO.setGreenMsg(greenMsg);
            globleConfigVO.setDefaultMsg(defaultMsg);

            // 设置医生填写病历页常用输入、药品过敏、家庭史输入项

            List<RecordPastVO> pastList = new ArrayList<>();
            RecordPastVO pastCommon = new RecordPastVO();
            pastCommon.setName(ConfigUtil.getString("past.common"));
            String pastCommonStr = ConfigUtil.getString("past.common.list");
            pastCommon.setItemList(Arrays.asList(pastCommonStr.split(",")));
            pastList.add(pastCommon);

            RecordPastVO pastDrug = new RecordPastVO();
            pastDrug.setName(ConfigUtil.getString("past.drug"));
            String pastDrugStr = ConfigUtil.getString("past.drug.list");
            pastDrug.setItemList(Arrays.asList(pastDrugStr.split(",")));
            pastList.add(pastDrug);

            RecordPastVO pastFamily = new RecordPastVO();
            pastFamily.setName(ConfigUtil.getString("past.family"));
            String pastFamilyStr = ConfigUtil.getString("past.family.list");
            pastFamily.setItemList(Arrays.asList(pastFamilyStr.split(",")));
            pastList.add(pastFamily);

            //腾讯云人脸识别账号配置
            TencentCloudConfigVO tencentCloudConfig = new TencentCloudConfigVO();
            tencentCloudConfig.setAppId(tencentWbAppId);
            tencentCloudConfig.setLicence(tencentWbLicence);
            globleConfigVO.setTencentCloudConfig(tencentCloudConfig);

            globleConfigVO.setPastList(pastList);
            globleConfigVO.setShowTeam(Integer.valueOf(ConfigUtil.getString("is.show.team")));
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, globleConfigVO);
        } catch (Exception e) {
            LOGGER.error("doctorInfo globalConfig ERROR", e);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
    }

}
