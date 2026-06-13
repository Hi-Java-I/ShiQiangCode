package com.naiterui.ehp.bs.doctor.swagger;

import static springfox.documentation.schema.AlternateTypeRules.newRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.ResponseMessageBuilder;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.schema.WildcardType;
import springfox.documentation.service.AllowableListValues;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.service.Parameter;
import springfox.documentation.service.ResponseMessage;
import springfox.documentation.service.Tag;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.request.async.DeferredResult;

import com.fasterxml.classmate.TypeResolver;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;

//@EnableSwagger2
//@EnableWebMvc
public class SwaggerConfig {

    private static final String VERSION_APP = "2.8.0";
    private static final String VERSION_H5 = "1.0.0";

    @Autowired
    private TypeResolver typeResolver;

    @Bean
    public Docket buildDocketNewApi() {

        return new Docket(DocumentationType.SWAGGER_2)

                // 输出模型定义时的替换，比如遇到所有LocalDate的字段时，输出成String
                .directModelSubstitute(Date.class, String.class)

                // 遇到对应泛型类型的外围类，直接解析成泛型类型，比如说ResponseEntity<T>，应该直接输出成类型T
                .genericModelSubstitutes(ResponseEntity.class)

                // 提供了自定义性更强的针对泛型的处理，示例中的代码的意思是将类型DeferredResult>直接解析成类型T
                .alternateTypeRules(newRule(this.typeResolver.resolve(DeferredResult.class,
                        this.typeResolver.resolve(ResponseEntity.class, WildcardType.class)),
                        this.typeResolver.resolve(WildcardType.class)))

                // 是否使用默认的ResponseMessage， 框架默认定义了一些针对各个HTTP方法时各种不同响应值对应的message
                .useDefaultResponseMessages(false)

                // 代码是否格式化
                .forCodeGeneration(true).select()

                // controller路径
                .paths(this.apiPaths()).build()

                // API说明信息
                .apiInfo(this.buildApiInf())

                // 公共ContentType返回
                .produces(this.getProduces())

                // 公共参数
                .globalOperationParameters(this.getGlobalParams())

                // 全局的定义ResponseMessage，示例代码定义GET方法的500错误的消息以及错误模型。注意这里GET方法的所有ResponseMessage都会被这里的定义覆盖
                .globalResponseMessage(RequestMethod.GET, this.globalResponseMessage())

                // API分组标签预定义
                .tags(this.getTags()[0], this.getTags());
    }

    /**
     * 需要扫描的文档接口目录
     * SwaggerConfig.apiPaths()
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年5月12日
     * @since 1.0.0
     */
    private Predicate<String> apiPaths() {
        List<Predicate<String>> predicates = new ArrayList<>();
        predicates.add(PathSelectors.ant("/patient/detail/remark"));
        predicates.add(PathSelectors.ant("/patient/modify"));
        predicates.add(PathSelectors.ant("/patient/list/new"));
        predicates.add(PathSelectors.ant("/disease/*"));
        predicates.add(PathSelectors.ant("/patientGroup/list/all"));
        predicates.add(PathSelectors.ant("/patientGroup/modify/patient"));
        predicates.add(PathSelectors.ant("/patientRecord/list"));
        predicates.add(PathSelectors.ant("/patientRecord/remarkList"));
        predicates.add(PathSelectors.ant("/patientRecord/modifyRecord"));
        predicates.add(PathSelectors.ant("/medication/*"));
        predicates.add(PathSelectors.ant("/medicationGroup/*"));
        predicates.add(PathSelectors.ant("/medicationRequire/*"));
        predicates.add(PathSelectors.ant("/medicationRecom/*"));
        predicates.add(PathSelectors.ant("/messageCharge/*"));
        predicates.add(PathSelectors.ant("/doctor/sign/oneKeySign"));
        predicates.add(PathSelectors.ant("/doctor/sign/month"));
        predicates.add(PathSelectors.ant("/scale/detail"));
        predicates.add(PathSelectors.ant("/scale/details/jinshuju"));
        predicates.add(PathSelectors.ant("/doctorLicence/upload"));// 医生认证文件上传
        predicates.add(PathSelectors.ant("/appraise/list"));// 医生评价列表
        predicates.add(PathSelectors.ant("/record/detail"));// 获取医生备案信息
        predicates.add(PathSelectors.ant("/record/apply"));// 医生提交备案
        predicates.add(PathSelectors.ant("/user/*"));// 医生个人信息相关接口
        predicates.add(PathSelectors.ant("/index/baseInfo"));// 医生APP端首页数据接口
        predicates.add(PathSelectors.ant("/certificate/*"));
        predicates.add(PathSelectors.ant("/login"));// 用户登陆
        predicates.add(PathSelectors.ant("/patient/info/simple"));// 获取患者简略信息
        predicates.add(PathSelectors.ant("/sendSms"));
        predicates.add(PathSelectors.ant("/custom/price/info"));// 获取自定义价格相关信息
        predicates.add(PathSelectors.ant("/custom/price/insert"));// 新增医生id价
        predicates.add(PathSelectors.ant("/point/pointDetail")); // 积分详情
        predicates.add(PathSelectors.ant("/edu/save")); // 公告详情保存为医生个人宣教
        predicates.add(PathSelectors.ant("/index/noticeDetail")); // 查看系统公告详情
        predicates.add(PathSelectors.ant("/doctorInfo/globalConfig")); // 首页全局配置
        predicates.add(PathSelectors.ant("/findMedication/patCategories")); // 药品分类
        predicates.add(PathSelectors.ant("/edu/**")); // 宣教
        predicates.add(PathSelectors.ant("/workTime/*")); // 出诊时间相关及首页未读宣教标识
        predicates.add(PathSelectors.ant("/common/**"));
        predicates.add(PathSelectors.ant("/point/doctorPoint"));
        predicates.add(PathSelectors.ant("/doctorNotify/patient/list"));
        predicates.add(PathSelectors.ant("/balancePoint/check/applyCash"));
        predicates.add(PathSelectors.ant("/index/startInfo"));// 医生启动页数据接口
        predicates.add(PathSelectors.ant("/index/noticePage"));// 公告列表接口
        predicates.add(PathSelectors.ant("/index/noticeDetail"));// 公告详情接口
        predicates.add(PathSelectors.ant("/auth/getAppSpreadInfo"));// 二维码
        predicates.add(PathSelectors.ant("/activity/cdss/*"));// 惠每cdss
        predicates.add(PathSelectors.ant("/patientRecord/remindPatient"));// 提醒患者发送病历
        return Predicates.or(predicates);
    }

    private Tag[] getTags() {
        List<Tag> tags = new ArrayList<>();
        tags.add(new Tag("disease", "备注患者病情信息：病情信息、备注病情保存 [by:王川]"));
        tags.add(new Tag("patient", "患者信息相关内容：患者病历页信息、保存备注信息、新患者列表 [by:王川]"));
        tags.add(new Tag("patientGroup", "分组相关内容：所有分组、更新患者分组 [by:王川]"));
        tags.add(new Tag("patientRecord", "诊疗记录相关内容：诊疗记录列表(2.8版本以上)、诊疗记录列表(2.8版本以下)、修改诊疗记录 [by:杨勇]"));
        tags.add(new Tag("messageCharge", "图文咨询收费相关 [by:郭勇祥]"));
        tags.add(new Tag("medicationApi", "搜药相关内容：搜药药品列表、查询药品详情、获取药箱、加入药箱、删除药箱、获取商品库存信息 [by:蔺海凤]"));
        tags.add(new Tag("medicationGroupApi", "药品分组相关相关内容：根据分组ID获取商品列表 [by:蔺海凤]"));
        tags.add(new Tag("medicationRecomApi", "推荐用药相关内容：再次推荐用药(推药详情) [by:蔺海凤]"));
        tags.add(new Tag("medicationRequireApi", "患者购药请求相关内容：购药咨询触发接口 [by:蔺海凤]"));
        tags.add(new Tag("docCertificateApi", "医生证书API [by:刘德龙]"));
        tags.add(new Tag("doctorInfoApi", "首页全局配置 [by:李朝丕]"));
        tags.add(new Tag("drCommonPrescriptionApi", "医生常用处方接口 [by:范文东]"));
        tags.add(new Tag("drCustomCommonChargeApi", "医生自定义常用服务接口 [by:范文东]"));
        tags.add(new Tag("medicationCategoriesAPI", "药品分类 [by:李朝丕]"));
        tags.add(new Tag("drPointApi", "医生积分相关接口 [by:杨勇]"));
        tags.add(new Tag("doctorNotifyApi", "医生复购通知相关接口 [by:杨勇]"));
        tags.add(new Tag("balancePoint", "校验提现申请 [by:杨勇]"));
        tags.add(new Tag("doctorAuth", "获取二维码[by:李朝丕]"));
        tags.add(new Tag("cdss", "邀请医生得使用权[by:王川]"));
        tags.add(new Tag("scaleApi", "金数据量表回显[by:王川]"));
        return tags.toArray(new Tag[]{});
    }

    /**
     * 文档与作者说明
     * SwaggerConfig.buildApiInf()
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年5月12日
     * @since 1.0.0
     */
    private ApiInfo buildApiInf() {
        Contact contact = new Contact("医疗服务研发中心", "http://ad.dev.naiterui.com/", "bj-java@naiterui.com");
        return new ApiInfoBuilder().title("医生服务接口").termsOfServiceUrl("http://ad.dev.naiterui.com/").description("医生端接口文档说明").contact(contact)
                                   .version(VERSION_APP).build();

    }

    /**
     * 公共参数
     * SwaggerConfig.getGlobalParams()
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年5月12日
     * @since 1.0.0
     */
    private List<Parameter> getGlobalParams() {
        List<Parameter> params = new ArrayList<>();

        // header

        Parameter p = new ParameterBuilder().name("_p")
                                            .description("平台(0:android手机,1:ios手机,2:PC平台)")
                                            .modelRef(new ModelRef("int"))
                                            .parameterType("header")
                                            .required(true)
                                            .allowableValues(new AllowableListValues(Arrays.asList("0", "1", "2"), "int"))
                                            .build();
        Parameter o = new ParameterBuilder().name("_o").description("应用来源(0:患者APP,1:医生APP,2:患者微信,3:互联网医院-PC患者)").modelRef(new ModelRef("int"))
                                            .parameterType("header").required(true)
                                            .allowableValues(new AllowableListValues(Arrays.asList("0", "1", "2", "3"), "int")).build();
        Parameter n = new ParameterBuilder().name("_n").description("是否原生(0:非原生H5,1:原生)").modelRef(new ModelRef("int")).parameterType("header")
                                            .required(true).allowableValues(new AllowableListValues(Arrays.asList("0", "1"), "int")).build();
        Parameter v = new ParameterBuilder().name("_v").description("应用版本号").modelRef(new ModelRef("string")).parameterType("header").required(true)
                                            .defaultValue(VERSION_APP).build();
        Parameter nv = new ParameterBuilder().name("_nv").description("H5版本号").modelRef(new ModelRef("string")).parameterType("header")
                                             .defaultValue(VERSION_H5).required(false).build();
        Parameter m = new ParameterBuilder().name("_m").description("设备型号(例如:iphone5s)").modelRef(new ModelRef("string")).parameterType("header")
                                            .required(false).build();
        Parameter c = new ParameterBuilder().name("_c").description("JSONP回调函数名(ajax使用)").modelRef(new ModelRef("string")).parameterType("header")
                                            .required(false).build();

        params.add(p);
        params.add(o);
        params.add(n);
        params.add(v);
        params.add(nv);
        params.add(m);
        params.add(c);

        // 公共参数
        Parameter doctorId = new ParameterBuilder().name("doctorId").description("医生ID").modelRef(new ModelRef("long")).parameterType("query")
                                                   .required(true).build();
        Parameter token = new ParameterBuilder().name("token").description("令牌").modelRef(new ModelRef("string")).parameterType("query")
                                                .required(true).build();

        params.add(doctorId);
        params.add(token);

        return params;
    }

    /**
     * 公共返回
     * SwaggerConfig.globalResponseMessage()
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年5月19日
     * @since 1.0.0
     */
    private List<ResponseMessage> globalResponseMessage() {
        List<ResponseMessage> responseMesages = new ArrayList<>();
        responseMesages.add(new ResponseMessageBuilder().code(500).message("服务器内部错误：未知异常").responseModel(new ModelRef("Error")).build());
        return responseMesages;
    }

    /**
     * 支持的ContentType
     * SwaggerConfig.getProduces()
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年5月12日
     * @since 1.0.0
     */
    private Set<String> getProduces() {
        Set<String> produces = new HashSet<>();
        produces.add(MediaType.APPLICATION_JSON_UTF8_VALUE);
        return produces;
    }

}
