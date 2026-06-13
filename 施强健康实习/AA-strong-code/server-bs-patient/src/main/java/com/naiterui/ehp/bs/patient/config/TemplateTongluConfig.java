package com.naiterui.ehp.bs.patient.config;

import com.naiterui.ehp.bp.support.factory.YamlPropertySourceFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhoupeipei
 * @date 2019-06-19 17:12
 * @since 1.0.0
 */
@Component
@PropertySource(factory = YamlPropertySourceFactory.class, value = "classpath:config/${spring.profiles.active}/template_tonglu.yml")
@ConfigurationProperties(prefix = "template2")
public class TemplateTongluConfig {

    private List<TemplateProperties> template;

    /**
     * 模板配置集合   key:label;value:模板配置属性
     * @return
     */
    public Map<String, TemplateProperties> templateMap() {
        return Optional.ofNullable(template)
                       .map(t -> t.stream().collect(Collectors.toMap(TemplateProperties::getLabel, Function.identity())))
                       .orElse(new HashMap<>());
    }

    public List<TemplateProperties> getTemplate() {
        return template;
    }

    public void setTemplate(List<TemplateProperties> template) {
        this.template = template;
    }

}
