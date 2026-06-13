package cn.strong.letao.work.order.config;

import cn.strong.springboot.swagger.config.SwaggerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import springfox.documentation.builders.*;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.ParameterType;
import springfox.documentation.service.RequestParameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/25 17:31.
 */
@Configuration
public class ProjectSwaggerConfiguration {
    @Resource
    private SwaggerProperties swaggerProperties;

    @Bean("defaultApi")
    @Primary
    public Docket defaultApi() {
        /**
         * 这是为了我们在用 swagger 测试接口的时候添加头部信息
         */
        List<RequestParameter> pars = new ArrayList<>();
        RequestParameterBuilder tokenPar = new RequestParameterBuilder();
        tokenPar.name("Authorization").description("认证token")
                .in(ParameterType.HEADER)
                .required(true)
                .build();
        /**
         * 多个的时候 就直接添加到 pars 就可以了
         */
        pars.add(tokenPar.build());
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage(swaggerProperties.getBasePackage()))
                .paths(PathSelectors.any())
                .build()
                .globalRequestParameters(pars);


    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                // 文档标题
                .title(swaggerProperties.getTitle())
                // 文档描述
                .description(swaggerProperties.getDescription())
                // URL
                .termsOfServiceUrl(swaggerProperties.getUrl())
                // 文档版本
                .version(swaggerProperties.getVersion())
                .build();
    }

}
