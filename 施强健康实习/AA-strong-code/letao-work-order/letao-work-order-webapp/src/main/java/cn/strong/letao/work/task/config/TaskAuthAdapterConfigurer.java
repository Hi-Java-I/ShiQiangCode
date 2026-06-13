package cn.strong.letao.work.task.config;

import cn.strong.letao.work.task.resolver.TaskAuthArgumentResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * TaskAuth适配器 配置类
 *
 * @author Mars
 * @date 2023/3/31 11:40
 */
@Configuration
public class TaskAuthAdapterConfigurer implements WebMvcConfigurer {

	@Bean
	public TaskAuthArgumentResolver taskAuthArgumentResolver() {
		return new TaskAuthArgumentResolver();
	}

	/**
	 * 参数解析
	 *
	 * @param argumentResolvers 解析类
	 */
	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
		//注入应用信息
		argumentResolvers.add(taskAuthArgumentResolver());
	}
}
