# health-doctor-assistant
## 项目简介
### 功能简介


## 技术栈
- spring boot2.4.2, spring cloud2020,
- mysql, mybatis, mybatis-plus, hikaricp,
- xxl-job
- redis-cluster
- rocketMq
- nacos
- feign
- Apollo

## 代码目录备注
health-doctor-assistant-model<br> 
- constants：存放常量类<br>
- enums：存放枚举类<br>
- model<br>
    entity：存放数据库表对应实体类（do类）<br>
    request：存放请求实体类<br>
    response：存放返回实体类（vo类）<br>

## git仓库地址
    git@gitlab.leke.cn:health-huihui/service/health-medical/health-doctor-assistant.git
    https://gitlab.leke.cn/health-huihui/service/health-medical/health-doctor-assistant.git

## 文档地址
    https://confluence.leke.cn/pages/viewpage.action?pageId=137856835
    https://codesign.qq.com/preview/prototype/ALwE9VKgYK0X1Dp/b18zdZAW2k9nRKP

## 备注

## 命名规则
    service接口统一用I字母开头标记
    dao层接口及xml文件统一以表名+Dao的形式命名

## 使用说明
- 服务器端口号：9000

## 开发环境及依赖


## 快速启动

## swagger地址

    http://localhost:9000/doc.html

## 使用示例

## MQ规范

## 命名规则：

- group：gId_mall(项目)_order(业务)_business（业务）_consumer（consumer/producer）_(test/pro)

- topic：topId_mall_order_business

- tag：tagId_mall_order_business

- gId_doctor_assistant_work_order_consumer_test

- gId_doctor_assistant_work_order

- tagId_doctor_assistant_work

## 消息体规则：
    消息体包含 messageId 主要用于实现幂等性，content 为string 增加可读性
    类：health-doctor-assistant\health-doctor-assistant-mq-model\src\main\java\com\drstrong\health\assistant\mq\model\BastMessage.java

## apollo：
    apollo 集成地址： https://github.com/apolloconfig/apollo/wiki/Java%E5%AE%A2%E6%88%B7%E7%AB%AF%E4%BD%BF%E7%94%A8%E6%8C%87%E5%8D%97#3213-spring-boot%E9%9B%86%E6%88%90%E6%96%B9%E5%BC%8F%E6%8E%A8%E8%8D%90
    Apollo 配置及使用：https://confluence.leke.cn/pages/viewpage.action?pageId=141131799
    https://www.apolloconfig.com/#/zh/usage/java-sdk-user-guide

## 本地调试添加参数 ： 
    -Dapollo.meta=http://10.43.253.17:8080 （Apollo ConfigServer 地址 参考文档地址：https://confluence.leke.cn/pages/viewpage.action?pageId=141131799）
    -Dapollo.configService=http://10.43.253.17:8080
    -Dspring.cloud.nacos.discovery.serverAddr=192.168.21.121:8848
