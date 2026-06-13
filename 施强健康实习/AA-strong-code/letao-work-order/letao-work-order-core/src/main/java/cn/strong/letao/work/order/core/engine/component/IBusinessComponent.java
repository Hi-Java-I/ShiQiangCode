package cn.strong.letao.work.order.core.engine.component;

/**
 * 业务逻辑组件接口
 * 
 * @author Mars
 * @date 2023/4/2 10:47
 */
public interface IBusinessComponent<R> {

    default void checkParams(R request) {

    }

    /**
     * 业务逻辑执行
     *
     * @param request 执行请求
     */
    void execute(R request);

    /**
     * 是否执行
     * @return
     */
    default boolean isExecute(){
        return true;
    }
}