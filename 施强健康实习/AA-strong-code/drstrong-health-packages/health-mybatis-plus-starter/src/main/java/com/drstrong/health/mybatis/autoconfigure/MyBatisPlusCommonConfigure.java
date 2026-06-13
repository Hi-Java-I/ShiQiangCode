package com.drstrong.health.mybatis.autoconfigure;

import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import com.drstrong.health.mybatis.crypt.EncryptInterceptor;
import com.drstrong.health.mybatis.plugin.MasterSlaveAutoRoutingPlugin;
import com.drstrong.health.mybatis.properties.MybatisPluginConstant;
import com.drstrong.health.mybatis.properties.MybatisPluginProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * MyBatisPlus配置类
 */
@Configuration
@EnableTransactionManagement
@EnableConfigurationProperties({MybatisPluginProperties.class})
@ConditionalOnProperty(prefix = MybatisPluginConstant.MYBATIS_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
public class MyBatisPlusCommonConfigure {

    private final MybatisPluginProperties properties;

    public MyBatisPlusCommonConfigure(MybatisPluginProperties properties) {
        this.properties = properties;
    }

    // 读写分离组件
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = MybatisPluginConstant.MYBATIS_PREFIX, name = MybatisPluginConstant.MYBATIS_MASTER_SLAVE_AUTO_ROUTING, havingValue = "true")
    public MasterSlaveAutoRoutingPlugin masterSlaveAutoRoutingPlugin() {
        return new MasterSlaveAutoRoutingPlugin();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = MybatisPluginConstant.MYBATIS_PREFIX, name = MybatisPluginConstant.MYBATIS_ENCRYPT_PLUGIN_ENABLE, havingValue = "true")
    public ConfigurationCustomizer configurationCustomizer() {
        return configuration -> {
            //插件拦截链采用了责任链模式，执行顺序和加入连接链的顺序有关
            EncryptInterceptor myPlugin = new EncryptInterceptor(properties);
            //设置参数，比如阈值等，可以在配置文件中配置，这里直接写死便于测试
            configuration.addInterceptor(myPlugin);
        };
    }
}
