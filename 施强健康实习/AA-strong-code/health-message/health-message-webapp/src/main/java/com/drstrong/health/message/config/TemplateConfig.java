package com.drstrong.health.message.config;

import com.drstrong.health.message.model.response.notice.TemplateProperties;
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
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
@Component
@PropertySource(factory = YamlPropertySourceFactory.class, value = "classpath:config/${spring.profiles.active}/template.yml")
@ConfigurationProperties(prefix = "template")
public class TemplateConfig {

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
