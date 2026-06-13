package cn.strong.letao.work.order.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/18 15:35.
 */
@Configuration
@MapperScan(basePackages = {"cn.strong.letao.work.order.dao", "cn.strong.letao.work.task.dao.mapper"})
public class DatasourceConfiguration {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 根据动态数据源配置获取分页插件
        interceptor.addInnerInterceptor(new DynamicPaginationInnerInterceptor());
        return interceptor;
    }
}
