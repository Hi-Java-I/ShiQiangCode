---
typora-root-url: ./
---

## 一、设计概述

1. 需求文档地址

   https://lanhuapp.com/url/9WdMb 密码: wOUk

2. 功能概述

   ​		im服务主要是为客户端在进行消息通讯时，将消息中转给环信im服务或者微信服务，同时im服务也要做消息持久操作，因为环信的历史消息不能永久存储（尊享版套餐可以存储180天历史消息）。系统主要功能包括用户管理、群组管理、消息持久化、消息中转以及处理会话过程当中的业务逻辑等，概括如下：

![](./document/images/im.png)

## 二、非功能性约束

​	在整个系统的设计上，在保证系统功能完整性和系统效率的前提下，突出系统的开发性、标准化、模块化、易用性、实用性、可靠性特点。在系统性能指标方面需满足如下限制：

- 在系统安全方面

  ​	在集成环信时，正式环境下的appkey，需要把注册模式设置为授权注册，防止某些已经获取了注册 URL 和知晓注册流程的人恶意向服务器大量注册垃圾用户。在注册环信 id 时，不使用有序的 id 进行注册，防止其他人知道注册 id 的顺序，恶意发送大量的垃圾消息。接口访问权限，由网关统一处理。多媒体鉴权上，使用七牛云的前置回调拦截用户的请求，符合规则放行，不符合规则禁止访问。

- 在系统高性能方面

  ​	针对高频访问接口，如用户每发送一条消息都要调用环信后置回调接口，在这个接口中处理消息持久，多媒体消息文件上传等操作。使用mq异步处理，可缓解服务器的压力。

- 在系统可用性方面

  ​	把高频请求接口拆分成独立的服务并扩容多个节点，后置回调服务生产者和后置回调消费者都单独独立一个服务，保证服务的高可用。

- 在系统规范方面

  ​	规范使用restful api设计风格，比如：url中不能有动词，只能有名词，而且所用的名词往往与数据库的表格名对应。对于资源的具体操作类型，由HTTP动词(GET，POST、PUT、DELETE等)表示。

- 在消息质量上

  ​	对于消失丢失问题，由于集成了环信，消息质量得到了一定的保证。此外，我们im系统内也做了消息的持久化，便于排查原因和追溯历史消息。当消息丢失时，可以参考https://docs-im.easemob.com/im/other/integrationcases/messageloss排查丢失原因。 如果还是找不到原因，可以向环信提工单做技术支持。


## 三、整体设计

### 3.1 用户和群组

![](document/images/group.png)



### 3.2 消息

普通消息发送时序图：

![](./document/images/commonMessage.png)

自定义消息和普通消息发送时序图：

![](./document/images/customMessage.png)



## 四、存储设计

### 4.1 聊天记录`im_chat_record`

存储用户聊天时所产生的消息，客户端拉取历史消息时，查询该表。存在mongodb中。

```json
{
    "msg_id": "15202220222", 
    "msgType":20002,//业务消息类型，冗余字段，文本、图片、处方等
    "msgStatus":1,//消息状态 0：正常  -1 撤回
    "chat_type": "chat", //用来判断单聊、群聊还是聊天室。chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "from": "zw123",//消息发送者id
    "to": "1402541206787",//消息接收者id，用户或群组id
    "timestamp": 1403099033211, //发送时间
    "payload": {
        "bodies": [
          {
             "type":"custom",//环信消息类型
    		 "customEvent":20002,//业务消息类型，文本、图片、处方等
    		 "customExts":{
                 "key1": "value1",
                 "key2": "value2"
             }
          }
        ],
        "ext": {
            "key1": "value1"
         }
    }
}
// msgType 如下：
TXT("20001","txt","文本"),
IMG("20002","img", "图片"),
AUDIO("20003","audio", "语音"),
VIDEO("2000","video", "视频"),
FILE("20005","file", "文件"),
LOC("20005","loc", "地理位置"),

/**
  * 自定义消息 客户端发送
  */
ILLNESS_CONSULTING("21001","custom", "病情咨询"),
OUTPATIENT_CASES("21002","custom", "线下门诊病例"),
DIAGNOSIS_CASES("21003","custom", "诊断病例"),
CHINESE_PRESCRIPTION("22001","custom", "中药处方"),
WESTERN_PRESCRIPTION("22002","custom", "西药处方"),
HEALTH_ASSIST_DRUG("22003","custom", "健康辅助方"),
DOCTOR_SURVEY("23001","custom", "医生随访问卷"),
HEALTH_ASSISTANT_SURVEY("23002","custom", "健康管家随访问卷"),
PATIENT_FILL_SURVEY("23003","custom", "患者随访问卷"),
DOCTOR_GUIDANCE("23004","custom", "医生指导意见"),
SURVEY_PLAN("23005","custom", "诊后随访计划"),

/**
  * 系统消息 服务端转发
  */
PAYMENT_NOTICE("24000","custom", "支付通知"),
SEE_A_DOCTOR_START("25001","custom", "问诊开始"),
SEE_A_DOCTOR_END("25002","custom", "问诊结束"),
REFUND_SUCCESS("25003","custom", "订单退款成功"),
MEDICATION_NOTICE("25004","custom", "用药提醒"),
FEES_REFUNDED_NOTICE("25005","custom", "诊费退回提示"),
ABANDON_PRESCRIPTION("25006","custom", "处方作废"),
PRESCRIPTION_ABOUT_TO_EXPIRE("25007","custom", "处方即将失效"),
PRESCRIPTION_EXTEND_FAIL("25008","custom", "续方失败"),
ORDER_DELIVERY("25009","custom", "订单发货"),
FEES_PAY_SUCCESS("25010","custom", "诊费支付成功提示");
```

#### 4.1 群组`im_group`

存储医生、患者和医助所在群的信息，也是环信中群的信息。存在mongodb中。


```json
{
    "groupId": "环信群组id", 
    "groupType": 0, //群类型,0医患群、1医生团队群
    "owner":6009772865012, //群主，医生
    "groupBusinessId":6009772865012, // 如果是医患群主，存患者id
    "groupName":"群组名称",
    "description":"群介绍",
    "maxMembers":10,//群最大成员数       
    "createTime": 1600977286501,
    "publicFlag": true,
    "needApproveToJoin": false,
    "blockJoinList": ["1600977286501"],
    "groupMembers": [
        {
            "identityType": 1, // 成员类型， 1医生，0患者,6医助
            "userId": 4597,// 环信username  即平台的用户id 
            "username": "赵圣蕊",// 用户姓名
            "deleteTime": 1600977286501,// 删除时间
          	"joinTime":1600977286501,// 加入群时间
          	"headUrl": "https://img.drstrong.cn/doctor/images/photo/4597/072bf31b-485b-4125-967c-b9512ccebf4b.jpg", //头像
          	"deleteFlag":false,// 成员群状态（业务删除），0是已删除1未删除
            "blockSendFlag":false //是否被禁言，0否1是
        }, 
        {
            "identityType": 0, // 成员类型， 1医生，0患者,6医助
            "userId": 4597,// 环信username  即平台的用户id 
            "username": "赵圣蕊",// 用户姓名
            "deleteTime": 1600977286501,// 删除时间
            "joinTime":1600977286501,// 加入群时间
            "headUrl": "https://img.drstrong.cn/doctor/images/photo/4597/072bf31b-485b-4125-967c-b9512ccebf4b.jpg", //头像
            "deleteFlag":false,// 成员群状态（业务删除），0是已删除1未删除
            "blockSendFlag":false //是否被禁言，0否1是
        }, 
        {
            "identityType": 6, // 成员类型， 1医生，0患者,6医助
            "userId": 4597,// 环信username  即平台的用户id 
            "username": "赵圣蕊",// 用户姓名
            "deleteTime": 1600977286501,// 删除时间
            "joinTime":1600977286501,// 加入群时间
            "headUrl": "https://img.drstrong.cn/doctor/images/photo/4597/072bf31b-485b-4125-967c-b9512ccebf4b.jpg", //头像
            "deleteFlag":false,// 成员群状态（业务删除），0是已删除1未删除
            "blockSendFlag":false //是否被禁言，0否1是
        }
    ]
}
```

#### 4.3 问诊`cure_consult`

记录医生和患者聊天时的问诊情况。存在mysql中。

| 列名           | 说明                                                     | 默认值            | 数据类型    |
| -------------- | -------------------------------------------------------- | ----------------- | ----------- |
| id             | 主键，雪花算法（返回客户端字符串）                       |                   | bigint      |
| group_id       | 群组id                                                   |                   | varchar(50) |
| consult_type   | 问诊类型：0图文问诊、1音视频问诊                         |                   | int         |
| consult_status | 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3已取消 |                   | int         |
| creator_type   | 发起人类型：0患者发起、1医生发起                         |                   | int         |
| doctor_id      | 医生id                                                   |                   | bigint      |
| patient_id     | 患者id                                                   |                   | bigint      |
| start_time     | 开始时间（付费从支付成功算起；免费和创建时间相同）       |                   | datetime    |
| end_time       | 结束时间                                                 |                   | datetime    |
| free           | 是否免费：0是、1否                                       | 0                 | tinyint(1)  |
| price          | 价格，以分为单位                                         | 0                 | int         |
| created_at     | 创建时间                                                 | CURRENT_TIMESTAMP | timestamp   |
| created_by     | 创建人                                                   |                   | bigint      |
| changed_at     | 更新时间                                                 | CURRENT_TIMESTAMP | timestamp   |
| changed_by     | 更新人                                                   |                   | bigint      |
| delete_flag    | 是否删除，0未删除，1删除                                 | 0                 | tinyint(1)  |

#### 4.4 问诊订单`cure_consult_order`

记录付费问诊所产生的问诊订单。存在mysql中。

| 列名        | 说明                                               | 默认值                    | 数据类型    |
| ----------- | -------------------------------------------------- | ------------------------- | ----------- |
| id          | 主键，雪花算法（返回客户端字符串）                 |                           | bigint      |
| consult_id  | 问诊id                                             |                           | bigint      |
| order_no    | 订单号                                             |                           | varchar(40) |
| price       | 价格，以分为单位                                   | 0                         | int         |
| pay_status  | 支付状态：0待支付、1支付失败、2支付成功、3取消支付 |                           | int         |
| pay_way     | 支付方式：0微信、1支付宝                           |                           | int         |
| pay_time    | 支付时间                                           |                           | datetime    |
| cancel_time | 取消时间                                           | 默认，1970-01-01 00:00:00 | datetime    |
| created_at  | 创建时间                                           | CURRENT_TIMESTAMP         | timestamp   |
| created_by  | 创建人                                             |                           | bigint      |
| changed_at  | 更新时间                                           | CURRENT_TIMESTAMP         | timestamp   |
| changed_by  | 更新人                                             |                           | bigint      |
| delete_flag | 是否删除，0未删除，1删除                           | 0                         | tinyint(1)  |

#### 4.5 快速回复模板消息`im_quick_reply_msg`

用户聊天时使用的快速回复消息模板，包括用户自定义的快速回复消息。存在mysql中。

| 列名          | 说明                                   | 默认值            | 数据类型     |
| ------------- | -------------------------------------- | ----------------- | ------------ |
| id            | 主键，自增                             |                   | bigint       |
| user_id       | 用户id，默认-1表示属于公用模板消息     |                   | bigint       |
| template_type | 模板类型：0患者，1医生，6医助，7自定义 |                   | int          |
| content       | 消息内容                               |                   | varchar(255) |
| created_at    | 创建时间                               | CURRENT_TIMESTAMP | timestamp    |
| created_by    | 创建人                                 |                   | bigint       |
| changed_at    | 更新时间                               | CURRENT_TIMESTAMP | timestamp    |
| changed_by    | 更新人                                 |                   | bigint       |
| delete_flag   | 是否删除，0未删除，1删除               | 0                 | tinyint(1)   |

#### 4.6 群设`im_user_group_settings`

用户针对的群的设置信息，群置顶，群免打扰。存在mysql中。

| 列名          | 说明                           | 默认值            | 数据类型    |
| ------------- | ------------------------------ | ----------------- | ----------- |
| id            | 主键，自增                     |                   | bigint      |
| user_id       | 用户id                         |                   | bigint      |
| group_id      | 群组id                         |                   | varchar(50) |
| top_flag      | 是否置顶，0否1是               |                   | tinyint(1)  |
| top_time      | 置顶时间                       |                   | datetime    |
| no_disturbing | 是否免打扰，0非免打扰，1免打扰 |                   | tinyint(1)  |
| created_at    | 创建时间                       | CURRENT_TIMESTAMP | timestamp   |
| created_by    | 创建人                         |                   | bigint      |
| changed_at    | 更新时间                       | CURRENT_TIMESTAMP | timestamp   |
| changed_by    | 更新人                         |                   | bigint      |
| delete_flag   | 是否删除，0未删除，1删除       | 0                 | tinyint(1)  |

## 五、各模块设计

### 1 用户管理

#### 1.1 注册历史用户到环信

**需求**：集成环信后，需要将系统的现有用户注册到环信系统中，为每个已有用户创建一个环信的账号（环信 ID），而且要求这个账号必须在环信的 AppKey 的范围内唯一。

**方案**：编写程序循环调用创建环信用户的rest接口即可，如果注册的过程中，有注册失败的用户，记录下来，再尝试重新注册。由于我们现有系统的用户分布在三张表中，分别是医生`doctor`、医助`bs_user_info`和患者`patient`，也就是说我们的用户id是对各自表是唯一的，不是全局唯一的，但是系统接了用户中心后，用户中心会为每个用户生成全局唯一id，注册环信时，使用这个唯一id即可。注册环信时，至少需要以下三个字段：

| 名称     |  字段名  | 数据类型 | 描述                                                         |
| -------- | :------: | :------: | :----------------------------------------------------------- |
| 环信 ID  |  userId  |   long   | 在 AppKey 的范围内唯一用户名，也是第三方用户体系中的primarykey。 |
| 用户密码 | password |  String  | 用户登录环信使用的密码。为保证第三方用户体系中的账号密码不必要的泄露给环信，建议对第三方用户体系的账号密码做一次hash算法。然后在手机端登录环信时，客户端同样使用hash后的密码登录。 |
| 昵称     | username |  String  | 用户姓名，用户推送时使用                                     |

**参考文档**：[已上线应用的用户体系导入到环信 [IM开发文档] (easemob.com)](https://docs-im.easemob.com/im/other/integrationcases/usersandfriends)

#### 1.2 用户注册

**需求**：集成环信后，当APP 有新用户注册的时候，需要同步的在环信中注册。

**方案**：用户注册成功后，交给**mq**异步注册环信用户，如果环信注册失败，继续重试注册。环信注册有两种模式，开放注册和授权注册。开放注册也就是客户端注册，主要是为了测试使用。授权注册也就是服务端通过REST API注册。环信强烈建议使用授权注册。在注册环信时，需要注意环信 ID 的规则：

- 使用英文字母和（或）数字的组合
- 不能使用中文
- 不能使用 email 地址
- 不能使用 UUID
- 用户ID的长度在64字节以内
- 中间不能有空格或者井号（#）等特殊字符
- 允许的用户名正则 “[a-z0-9_-.]*”（a~z小写字母/数字/下划线/横线/英文句号），其他都不允许 ，**如果是大写字母会自动转成小写**
- 不区分大小写。系统忽略大小写，认为 AA、Aa、aa、aA 都是一样的。如果系统已经存在了环信 ID 为 AA 的用户，再试图使用 aa 作为环信 ID 注册新用户，系统返回用户名重复，以此类推, 因此建议用户使用小写字母，否则可能遇到一些异常情况。但是请注意：环信 ID 在数据上的表现形式还是用户最初注册的形式，注册时候使用的大写就保存大写，是小写就保存小写。即：使用 AA 注册，环信保存的 ID 就是 AA；使用 Aa 注册，环信保存的 ID 就是 Aa，以此类推。

**参考**：[用户体系集成 [IM开发文档] (注册单个用户_授权)](https://docs-im.easemob.com/im/server/ready/user#注册单个用户_授权)

#### 1.3 设置用户昵称

**需求**：离线推送时需用用户昵称，如果用户注册时，没有设置用户昵称，可以通过此接口设置用户昵称。

**方案**：封装环信API，提供设置用户昵称接口。

**参考文档**：[用户体系集成 [IM开发文档] (设置推送昵称)](https://docs-im.easemob.com/im/server/ready/user#设置推送昵称)

#### 1.4 删除环信用户

**需求**：用户注销时，同时注销环信用户。

**方案**：封装环信API，提供删除环信用户接口。

**参考文档**：[用户体系集成 [IM开发文档] (删除单个用户)](https://docs-im.easemob.com/im/server/ready/user#删除单个用户)

### 2 群组

#### 2.1 创建历史存储到环信

**需求**：使用环信群组实现医生、医助和患者的聊天，需要将现有群组导入到环信，同时将导入成功后返回的群组id，保存到系统群组表中。

**方案**：编写脚本，便利群组表，插入到新表，同时注册到环信。

#### 2.2 创建群组

**需求**：在患者线下扫医生二维码时创建二人群组，医生为群主，如果医生和患者同时授权医助，将医助添加到群组成员中。

**方案**：群组创建成功后，环信服务端会返回群组id，将这个群组id我们系统内的群组信息绑定到一起。需要考虑环信创建失败的情况。

![](./document/images/createGroup.png)

**参考文档**：[群组管理 [IM开发文档] (创建一个群组)](https://docs-im.easemob.com/im/server/basics/group#创建一个群组)

#### 2.3 添加/移除群成员

**需求**：开启/关闭医助时，将医助添加/移除到环信群组中

**方案**：封装环信API，提供添加/移除群成员接口，同时将该成员在mongodb群组表中做取消逻辑删除或逻辑删除（isDelete）操作。

![](./document/images/addGroupMember.png)

**参考文档**：[群组管理 [IM开发文档] (添加单个群组成员)](https://docs-im.easemob.com/im/server/basics/group#添加单个群组成员)

​					[群组管理 [IM开发文档] (移除单个群组成员)](https://docs-im.easemob.com/im/server/basics/group#移除单个群组成员)

#### ~~2.4 获取一个用户参与的所有群组~~

**需求**：根据据用户名称获取该用户加入的全部群组接口。当医生开启关闭医助时需要查询医生的所有群聊列表，当患者开启关闭医助时，需要查询患者所有群聊列表，医助也需要查询相关群聊列表。

**方案**：

#### 2.5 群禁言/解除禁言

**需求**：1.医生客户端删除患者后，要求患者不能和该医生所在群里发送消息。当医生和患者恢复关系，解除患者在群中禁言。

​			2.如果是发起的付费问诊，且患者未支付，也调用环信的禁言接口，使患者不能在群中发送消息。

**方案**：医生删除/恢复患者后，调用im服务封装好的环信禁言API接口，设置该患者在群中间禁言/移除禁言。同时更新该成员在mongodb群组表中禁言标志（isBlockSend）字段。

**参考文档**：[群组管理 [IM开发文档] (添加禁言)](https://docs-im.easemob.com/im/server/basics/group#添加禁言)

​					[群组管理 [IM开发文档] (移除禁言)](https://docs-im.easemob.com/im/server/basics/group#移除禁言)

### 3 消息

#### 3.1 消息类型

**编码以表格为准**

| 消息类型                                                 | 旧编号                                   | 新编码 |
| -------------------------------------------------------- | ---------------------------------------- | ------ |
| 文本                                                     | 1                                        | 20001  |
| 图片                                                     | 2                                        | 20002  |
| 音频                                                     | 4                                        | 20003  |
| 视频                                                     | 8                                        | 20004  |
|                                                          |                                          |        |
| ~~病例（历史）~~                                         | ~~10004~~                                |        |
| 病情咨询：医生向患者发起的病情咨询                       |                                          | 21001  |
| 线下门诊病例：患者响应医生的病情咨询填写的病例           | 10011                                    | 21002  |
| 电子病例：问诊时，医生给患者诊断的电子病例               | 直接发送给微信，未定义类型，消息表未记录 | 21003  |
|                                                          |                                          |        |
| 中药处方                                                 | 16                                       | 22001  |
| 西药处方                                                 | 17                                       | 22002  |
| 健康辅助方                                               | 22                                       | 22003  |
| 处方作废                                                 |                                          | 22004  |
| 续方失败                                                 |                                          | 22005  |
|                                                          |                                          |        |
| 用药提醒                                                 |                                          | 25004  |
|                                                          |                                          |        |
| 诊后随访计划                                             | 10009                                    | 23005  |
| 诊后随访问卷：医生发起                                   | 10010                                    | 23001  |
| 诊后随访问卷：健康管家发起                               | 10020                                    | 23002  |
| 诊后随访问卷：患者发起                                   | 10030                                    | 23003  |
| 指导意见：医生发给患者                                   | 直接发送给微信，未定义类型，消息表未记录 | 23004  |
|                                                          |                                          |        |
| 支付消息：发起问诊时，如果问诊收费，向患者发送的支付消息 | 直接发送给微信，未定义类型，消息表未记录 | 24000  |
|                                                          |                                          |        |
| 问诊开始                                                 | 原先未定义，普通文本                     | 25001  |
| 问诊结束                                                 |                                          | 25002  |
| 订单退款成功                                             |                                          | 25003  |
| 诊费退回提示                                             |                                          | 25004  |
| 处方即将失效                                             |                                          | 25005  |
| 订单发货                                                 |                                          | 25006  |
| 诊费支付成功提示                                         | sysMsgType:1 ，type:1024                 | 25007  |

通用字段见【四、存储设计】

- 文本消息

```json
"bodies": [
    {
        "type":"txt",
        "msg":"你好" //文本内容  
    }
]
```

- 图片消息

```json
"bodies": [
    {
        "type":"img",
        "file_length":128827,
        "filename":"test1.jpg", 
        "secret":"DRGM8OZrEeO1vafuJSo2IjHBeKlIhDp0GCnFu54xOF3M6KLr", 
        "size":{
            "height":1325,
            "width":746
        }, 
        "url":"https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/65e54a4a-fd0b-11e3-b821-ebde7b50cc4b", 
    }
]
```

- 音频消息

```json
"bodies": [ 
    {
        "type":"audio",
        "file_length":6630,
        "filename":"test1.amr",
        "length":10, 
        "secret":"DRGM8OZrEeO1vafuJSo2IjHBeKlIhDp0GCnFu54xOF3M6KLr",  
        "url":"https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/0637e55a-f606-11e3-ba23-51f25fd1215b"
    }
]
```

- 视频消息

```json
"bodies": [
    {
        "type": "video",
        "file_length": 58103,
        "filename": "1418105136313.mp4",
        "length": 10,
        "secret": "VfEpSmSvEeS7yU8dwa9rAQc-DIL2HhmpujTNfSTsrDt6eNb_",
        "size":{
            "height":480,
            "width":360
        },
        "thumb": "https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/67279b20-7f69-11e4-8eee-21d3334b3a97",
        "thumb_secret": "ZyebKn9pEeSSfY03ROk7ND24zUf74s7HpPN1oMV-1JxN2O2I",
        "url": "https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/671dfe30-7f69-11e4-ba67-8fef0d502f46"
    }
]
```

- 病情咨询

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":21001,
        "customExts":{
            "doctorName": "张三",
            "hospitalName": "XX医院",
            "patientName": "李四",
            "consultMsg": "点击填写病例",
            "openId":"",
            "targetPage":"/vue/.."
        }
    }
]
```

- 线下门诊病例

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":21002,
        "customExts":{
            "createAt": 1600999670000,
            "createBy": "SYSTEM",
            "description": "前列腺炎",
            "doctorId": 2581,
            "id": "5f6d50f60a14844973456f79",
            "offlineDepartment": "男科",
            "offlineDiagnosis": "前列腺炎",
            "offlineDoctor": "陈为凯",
            "offlineHospital": "莒南县中医院",
            "patientAge": 22,
            "patientAgeUnit": "",
            "patientGender": 1,
            "patientId": 122438,
            "patientName": "李超"
        }
    }
]
```

- 电子病例

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":21003,
        "customExts":{
            
        }
    }
]
```

- 西药处方消息

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":22002,
        "customExts":{
            "recommandId": 979, 
            "requireId": 0, 
            "recommandStatus": 3, 
            "showPublicFee": 0, 
            "items": [
                {
                    "productId": 51, 
                    "skuId": 67, 
                    "productName": "施强 山海丹颗粒 10g*12袋/盒", 
                    "quantity": 1, 
                    "usage": "每日3次,每次1袋,饭后口服,3天", 
                    "bakup": "1111"
                }
            ], 
            "invalid": 0, 
            "auditDesc": "处方未通过审核：患者姓名请与身份证上保持一致哦，患者可在患者端【我的】—【个人资料】自行修改，修改完成后再开具处方"
        }
    }
]
```

- 中药处方消息

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":22001,
        "customExts":{
            "recommandId": 32963, 
            "requireId": 0, 
            "recommandStatus": 0, 
            "showPublicFee": 0, 
            "items": [
                {
                    "_id": 554, 
                    "name": "大黄炭", 
                    "gram": "10.00", 
                    "price": "16.40"
                }
            ], 
            "summation": {
                "num": 1, 
                "grams": "10.00", 
                "prices": "16.40"
            }, 
            "usage": {
                "mode": "内服", 
                "postsNum": 1, 
                "takeMode": "一天2次，一次1袋", 
                "takeTime": "饭前半小时"
            }, 
            "taboo": "忌油腻,忌烟酒,忌刺激性物,备孕禁服,经期停服", 
            "advice": "测试中医处方", 
            "prescriptionAmount": "16.40", 
            "invalid": 0
        }
    }
]
```

- 健康辅助方

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":22003,
        "customExts":{
            "prescriptionId": 82, 
            "doctorId": 10947, 
            "patientId": 678997, 
            "items": [
                {
                    "productId": 40495, 
                    "skuId": 40625, 
                    "skuName": "得育灵 蓬生源牌辅酶Q10维生素E软胶囊 0.5克*30粒/盒", 
                    "quantity": 3, 
                    "salePrice": 16800
                }
            ], 
            "totalPrice": 50400
        }
    }
]
```

- 诊后随访计划 

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":23005,
        "customExts":{
            "planRecordId": 214, 
            "planTitle": "CP", 
            "surveyTitle": "慢性前列腺炎症状评分(NIH-CPSI)", 
            "planType": 2, 
            "planDetail": [
                "第15天", 
                "第30天", 
                "第60天"
            ]
        }
    }
]
```

- 诊后随访问卷：医生发起 

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":23001,
        "customExts":{
            "formRecordId": 11, 
            "formSendId": 192958, 
            "formTitle": "慢性前列腺炎症状评分(NIH-CPSI)", 
            "formUrl": "https://patient.drstrong.cn/vue/dist/#/quesPrvw/11?x_field_1=192958", 
            "sendType": 3, 
            "formTime": 1629087555000
        }
    }
]
```

- 诊后随访问卷：健康管家发起 

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":23002,//业务消息类型
        "customExts":{
            "formRecordId": 11, 
            "formSendId": 192180, 
            "formTitle": "慢性前列腺炎症状评分(NIH-CPSI)", 
            "formUrl": "https://patient.drstrong.cn/vue/dist/#/quesPrvw/11?x_field_1=192180", 
            "sendType": 3, 
            "formTime": 1629075061000
        }    
    }
]
```

- 诊后随访问卷：患者回复医生和医助发起的随访问卷结果

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":22003,//业务消息类型
        "customExts":{
            "formRecordId": 16, 
            "formSendId": 183208, 
            "formTitle": "用药情况随访问卷", 
            "formUrl": "https://patient.drstrong.cn/vue/dist/#/quesAnsr/16/183208", 
            "formSendTime": 1629259380000, 
            "formSubmitTime": 1629266220000, 
            "formResult": "0分"
        }
    }
]
```

- 支付消息：发起问诊时，如果问诊收费，向患者发送的支付消息

```json

```

- 系统消息

> 有的系统消息，不是发给群里所有人的，比如问诊订单支付消息，只有患者才能看到，根据消息类型编码区分。发送者统一设置为admin 

```json
"bodies": [
    {
        "type":"custom",//环信消息类型
        "customEvent":"12005",//业务消息类型
        "customExts":{
            "content": "问诊开始
        }
    }
]
```

 - 问诊开始
  - 问诊结束
  - 诊费支付成功提示 
  - 诊费退回提示
  - 订单支付
  - 处方作废
  - 处方即将失效
  - 续方失败
  - 订单发货
  - 订单退款成功
  - 用药提醒

#### 3.1 消息发送和持久

​	普通消息由客户端直接往环信发，有些自定义消息（处方，病例等）需要服务端保存到数据库中，还有系统消息由服务端转发。针对多媒体消息的处理，客户端先上传到环信。服务端在环信的后置回调中，拿到多媒体消息在环信服务器的url后，再下载上传到七牛云服务上。在消息的后置回调中，实现消息持久，以及多媒体消息处理和微信公众号消息转发。

##### ~~3.1.1 前置回调~~

**需求**：在前置回调中，实现患者未付费禁言功能。

**方案**:

##### 3.1.2 后置回调

![](./document/images/afterSend.png)

- 处理撤回消息

  > 更新消息撤回状态

- 消息持久

  > 直接存储到mongo中，不做任何处理

- 多媒体消息处理

  > 将消息id交给mq，消费者根据消息id查询消息内容，拿到文件路径，上传到文件服务器。同时更换消息的url。

- 向患者微信公众号转发系统消息

  >  将消息id交给mq，消费者根据消息id查询消息内容。如果是普通消息显示通知（五分钟不重复通知），如果是自定义消息（如处方，病例等）显示具体内容。

### 4 历史数据迁移

#### 4.1 消息



#### 4.2 会话



#### 4.3 群组



### 5 问诊服务

**患者发起问诊时序图**：

![](./document/images/startConsult.png)

#### 5.1 创建问诊

**需求**：点击发起问诊后，如果redis中不存在该医生和患者的问诊标识，就创建问诊。

**方案**：表结构见【四、存储设计】

#### 5.2 创建问诊订单

> 订单是以商品活动为中心，记录商品流通的过程和状态。

**需求**：免费的不创建问诊订单，付费的支付前创建问诊订单。客户端点击立即支付时生成。

**方案**：表结构见【四、存储设计】

#### 5.3 关闭问诊

**需求**：问诊结束的时候，关闭问诊。关闭问诊的四个场景：

1. 医生手动关闭
2. 24小时后自动关闭
3. 医生删除患者
4. 患者30分钟内未支付

关闭问诊时，需要做的事情：

1. 更新问诊表结束时间和问诊状态
2. 向群中发送问诊结束消息，通知医生、医助和患者问诊已结束
3. 清除redis中问诊存在标识
4. 解除患者在群中禁言
5. 如果付费，生成问诊账单

**方案**：![](./document/images/closeConsult.png)

#### 5.4 问诊账单

> 账单是以资金活动为中心，记录钱的流通过程和状态。

**需求**：问诊结束，付费的问诊生成问诊账单。

**方案**：关闭问诊时，生成账单。

#### 5.5 付费前患者禁言

**需求**：如果发起的问诊是付费问诊，而且患者未付费，则患者不能在群里发送消息。

**方案**：创建问诊时，如果是付费的，调用im服务使该患者在该群中禁言。

#### 5.6 患者付费后，医生1小时内未回复

**需求**：付费问诊开始后1小时内医生未有任何聊天，提醒医助付费问诊医生未响应。

**方案**：患者付费成功后，往mq延时消息。根据医生id和问诊开始时间判断医生是否说过话。

#### 5.7 患者30分钟内未支付

**需求**：患者30分钟内未支付，更改问诊订单状态为【已取消】，同时关闭问诊。

**方案**：患者30分钟内未支付，更改问诊订单状态为【已取消】，同时关闭问诊。

### 6 医生服务

#### 6.1 注册

见【用户管理>1.2用户注册】

#### 6.2 关闭/开启医助

见【群组管理>2.3添加、移除群成员】

#### 6.3 删除患者

见【群组管理>2.5 群禁言/解除禁言】

#### 6.4 发起问诊

改调用问诊服务

#### 6.5 病情咨询
**需求**：医生向患者做病情咨询操作，患者打开消息卡片上传线下门诊病例。

**方案**：客户端直接发送

#### 6.6 电子病例
**需求**：医生在问诊的过程中，给患者发送电子病例。

**方案**：服务端保存完电子病例后，调用im服务向患者发送电子病例自定义消息。

#### 6.7 随访问卷
**需求**：医生向患者发送随访问卷

**方案**：服务端保存完随访问卷后，调用im服务向患者发送随访问卷自定义消息

#### 6.8 随访计划
**需求**：医生向患者发送随访计划

**方案**：服务端保存完随访计划后，调用im服务向患者发送随访计划自定义消息

#### 6.9 指导意见

**需求**：医生向患者发送指导意见

**方案**：服务端保存完指导意见后，调用im服务向患者发送指导意见自定义消息

#### 6.10 发送处方

处方服务

### 7 患者服务

------

#### 7.1 注册

见【用户管理>1.2用户注册】

#### ~~7.2 关闭/开启医助~~

~~见【群组管理>2.3添加、移除群成员】~~

#### 7.3 发起问诊

改调用问诊服务

#### 7.4 上传线下门诊病例

**需求**：患者响应医生病情咨询，填写线下病例，病例详情中包括图片。

**方案**：客户端先将图片上传到文件服务器，拿到图片url路径，然后调用服务端保存线下病例接口，服务端再调用im服务发送自定义消息接口，发送给医生线下病例消息。

#### 7.5 随访问卷

**需求**：患者向医生或医助发送随访问卷调查结果

**方案**：服务端保存完随访问卷后，调用im服务向患者发送随访问卷自定义消息

#### 7.6 订单提醒【通知】

**需求**：患者半小时未支付问诊费用，提醒患者支付

**方案**：

#### 7.7 订单发货【通知】：

**需求**：患者付款成功后，订单分配到库房后，库房发货回传给我们物流单号，推送给患者订单发货通知

**方案**：

#### 7.8 售后通知【通知】：

**需求**：患者退货后，并且客服生成售后订单后

**方案**：

#### 7.9 提供转发到微信消息接口

**需求**：微信转发消息服务在patient服务上，im服务往微信转发消息时，需patient服务提供这个接口。

**方案**：patient重新封装接口

### 8 处方服务

------

#### 8.1 发送处方

**需求**：医生给患者开处方，并发送给患者。

**方案**：服务端保存完处方后，调用im服务向患者发送处方自定义消息

#### 8.2 处方作废【通知】

**需求**：【正在开发】:im->处方->im->发送通知

**方案**：服务端保存完处方后，调用im服务向患者发送处方自定义消息

#### 8.3 续方申请（患者发起）

**需求**：患者针对已失效（也就是过期未支付）和已购买的处方做续方操作。

**方案**：和im无关，不需要发送消息。

#### 8.3.1 续方（医生操作）

**需求**：医生点击续方操作，会给患者发送一条处方消息。

**方案**：调用im服务发送自定义消息接口。

#### 8.4 续方成功

**需求**：医生同意患者续方申请后，将该处方消息发送给患者。

**方案**：医生调用处方服务，保存成功后，调用im服务发送自定义消息接口。

#### 8.5 续方失败【通知】

**需求**：患者在一个疗程的药品吃完后，想要继续购买药品，可以发起对某一张处方的续方申请，找到想要申请续方的处方，点击“申请再次购买”此时处方的续方状态会变成“请耐心等待医生处理”医生端收到申请，如果医生拒绝了患者的续方，患者会收到续方失败的通知。同时我的处方中续方状态会变成“续方失败”。

**方案**：调用im服务发送自定义消息接口，发送系统消息

#### 8.6 处方即将失效【通知】

**需求**：处方24小时内患者可以购买，超过24小时处方失效将不能购买。处方生成后23小时，处方还有一小时就要失效，系统给患者一条消息通知，让患者及时的去购买处方。

**方案**：调用im服务发送自定义消息接口，发送系统消息

### 9 医助服务

---

#### 9.1 随访问卷

**需求**：医助向患者发送随访问卷

**方案**：服务端保存完随访问卷后，调用im服务向患者发送随访问卷自定义消息

#### 9.2 付费问诊医生未响应（提醒）

**需求**：付费问诊开始后1小时内医生未有任何聊天，提醒医助付费问诊医生未响应。

**方案**：患者付费成功后，往mq延时消息。怎么判断医生是否发送消息？

### 10 文件服务

#### 10.1 文件服务搭建

集成七牛云，提供文件上传接口

#### 10.2 文件鉴权

在七牛云的前置回调中，验证用户是否在url路径中的群组中，如果是可以访问，不是不可以访问。

## 六、接口

### 6.1 im服务

#### 6.1.1  发送自定义消息

###### 接口描述：发送自定义消息
> | URI                     | 请求方式 |
> | ----------------------- | -------- |
> | /messages/sendCustomMsg | POST     |

###### 请求参数
> | 参数        | 必选  | 类型   | 说明                                                 |
> | :---------- | :---- | :----- | ---------------------------------------------------- |
> | chatType    | true  | String | 聊天类型，users单聊，chatgroups群聊，chatrooms聊天室 |
> | from        | false | String | 发送者id                                             |
> | to          | true  | String | 接收者id，群组id或用户id                             |
> | customEvent | true  | String | 消息类型（业务）                                     |
> | data        | true  | Json   | 自定义消息体                                         |

###### 
> | 返回字段 | 字段类型 | 说明                           |
> | :------- | :------- | :----------------------------- |
> | code     | int      | 返回结果码。0：成功；1：失败。 |
> | msg      | string   | 返回结果描述                   |
> | data     | String   | 消息id                         |

###### 接口示例
``` json
{
    "chatType": "chatgroups",
    "from": "222",
    "to": "111",
    "customEvent":21001,
    "data":{
        "prescriptionId": 82, 
        "doctorId": 10947, 
        "patientId": 678997, 
        "totalPrice": 50400,   
        "items": []                    
    }
}
```

## 七、风险点

- 功能全部迁移后的回退问题，万一出现问题无法回退这期间产生的数据


## 八、通用解决方案（可选）

场景

解决方案

**
**

## 九、部署（新项目）

1. **项目需要部署几个节点**
2. **项目是否需要新域名**
3. **项目部署架构**

