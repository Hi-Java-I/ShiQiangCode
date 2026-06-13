package com.naiterui.ehp.bs.patient.swagger;

import static springfox.documentation.schema.AlternateTypeRules.newRule;

import java.util.ArrayList;
import java.util.Arrays;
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

public class SwaggerConfig {

    private static final String VERSION_APP = "2.8.0";
    private static final String VERSION_H5 = "1.0.0";

    @Autowired
    private TypeResolver typeResolver;

    @Bean
    public Docket buildDocketNewApi() {

        return new Docket(DocumentationType.SWAGGER_2)

                // 输出模型定义时的替换，比如遇到所有LocalDate的字段时，输出成String
                // .directModelSubstitute(LocalDate.class, String.class)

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
        predicates.add(PathSelectors.regex("/edu.*"));
        predicates.add(PathSelectors.regex("/dr/custom/charge/order"));
        predicates.add(PathSelectors.regex("/scale.*"));
        predicates.add(PathSelectors.regex("/order.*"));
        predicates.add(PathSelectors.regex("/questionnaire.*"));
        predicates.add(PathSelectors.regex("/medication/remind.*"));// 用药提醒
        predicates.add(PathSelectors.regex("/patient/base"));
        predicates.add(PathSelectors.regex("/patient/save"));
        predicates.add(PathSelectors.ant("/consult/activity/*"));
        // 保险
        predicates.add(PathSelectors.regex("/order/insurance"));
        predicates.add(PathSelectors.regex("/patient/family.*"));// 家庭成員
        return Predicates.or(predicates);
    }

    private Tag[] getTags() {
        List<Tag> tags = new ArrayList<>();
        tags.add(new Tag("user api", "患者账户相关内容"));
        tags.add(new Tag("questionnaireApi", "肝病患者调查问卷"));
        tags.add(new Tag("medicationRemindApi", "用药提醒相关API [by:樊建东]"));
        tags.add(new Tag("ConsultActivityApi", "咨询活动相关API [by:李朝丕]"));
        tags.add(new Tag("patientFamily", "家庭成员相关API [by:樊囯平]"));
        tags.add(new Tag("scaleApi", "金数据量表相关API [by:王川]"));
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
        Contact contact = new Contact("医疗服务研发中心", "http://ap.dev.naiterui.com/", "bj-java@naiterui.com");
        return new ApiInfoBuilder().title("患者服务接口").termsOfServiceUrl("http://ap.dev.naiterui.com/").description("患者端接口文档说明").contact(contact)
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
        Parameter o = new ParameterBuilder().name("_o")
                                            .description("应用来源(0:患者APP,1:医生APP,2:患者微信,3:互联网医院-PC患者)")
                                            .modelRef(new ModelRef("int"))
                                            .parameterType("header")
                                            .required(true)
                                            .allowableValues(new AllowableListValues(Arrays.asList("0", "1", "2", "3"), "int"))
                                            .build();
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

        // common param
        params.add(p);
        params.add(o);
        params.add(n);
        params.add(v);
        params.add(nv);
        params.add(m);
        params.add(c);

        Parameter patientId = new ParameterBuilder().name("patientId").description("患者ID").modelRef(new ModelRef("long")).parameterType("query")
                                                    .required(true).build();
        Parameter token = new ParameterBuilder().name("token").description("令牌").modelRef(new ModelRef("string")).parameterType("query")
                                                .required(true).build();

        params.add(patientId);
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
        produces.add(MediaType.APPLICATION_JSON_VALUE);
        return produces;
    }

}
