package cn.strong.letao.work.order.core.task.annotation;

import java.lang.annotation.*;

/**
 * 请求的方法参数上添加该注解，则注入到TaskAuthInfo中
 * 例：public void test(@TaskAuth TaskAuthInfo taskAuthInfo) {}
 * 
 * @author Mars
 * @date 2023/3/31 11:42
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TaskAuth {
}
