---
typora-root-url: ./
---

## 一、设计概述

1. 需求文档地址

   ​	暂无

2. 功能概述

   ​	im服务主要是为客户端在进行消息通讯时，将消息中转给环信im服务或者微信服务，同时im服务也要做消息持久操作，因为环信的历史消息不能永久存储（尊享版套餐可以存储180天历史消息）。系统主要功能包括用户管理、群组管理、消息持久化、消息中转以及处理会话过程当中的业务逻辑等，概括如下：

![](/im服务.png)

## 二、非功能性约束

​	在整个系统的设计上，在保证系统功能完整性和系统效率的前提下，突出系统的开发性、标准化、模块化、易用性、实用性、可靠性特点。在系统性能指标方面需满足如下限制：

- 在系统安全方面

  1 历史数据的迁移方面，不能沿用之前的用户名和密码直接作为环信的用户名和密码，需要重新制定id和密码生成策略，并建立和历史数据的映射关系

  2 在集成环信时，正式环境下的appkey，需要把注册模式设置为授权注册，防止某些已经获取了注册 URL 和知晓注册流程的人恶意向服务器大量注册垃圾用户。在注册环信 id 时，不使用有序的 id 进行注册，防止其他人知道注册 id
   的顺序，恶意发送大量的垃圾消息。

  3 用户登录环信使用的密码。为保证第三方用户体系中的账号密码不必要的泄露给环信，对系统内的用户的账号密码做一次hash算法。然后在手机端登录环信时，客户端同样使用hash后的密码登录。

- 在接口交互方面

  规范使用restful api设计风格，比如：url中不能有动词，只能有名词，而且所用的名词往往与数据库的表格名对应。对于资源的具体操作类型，由HTTP动词(GET，POST、PUT、DELETE等)表示。

- 在消息质量上

  对于消失丢失问题，由于集成了环信，消息质量得到了一定的保证。此外，我们im系统内也做了消息的持久化，便于排查原因和追溯历史消息。当消息丢失时，可以参考下面文档排查丢失原因。https://docs-im.easemob.com/im/other/integrationcases/messageloss 如果还是找不到原因，可以向环信提工单做技术支持。


## 三、整体设计

模块划分及依赖

核心流程梳理：

![](/all.png)

![](document/images/group.png)

- 时序图

- 状态图

- 活动图


细化关键点，难点的解决方案 

## 四、存储设计

mongodb存储

- 消息`im_message`

> 按环信结构存储，还是自定定义
>
> 存json字符串，还是对象
>
> 消息类型定义

```json
{
    "msgId":"环信消息id",
    "chatType":"用来判断单聊、群聊还是聊天室。chat: 单聊；groupchat: 群聊；chatroom: 聊天室",
    "msgType": "业务消息类型，文本、图片、处方等", 
    "from": "消息发送者id",
    "to": "消息接收者id，用户或群组id",
    "sendTime": 1582018713857, 
    "payload": {
        "bodies": {
            "msg":"welcome to easemob!",
            "type":"txt"
        },
        "ext": {
            "key1": "value1", 
    		   ...
         }
    }
}
```

```json
//环信
{
    "msg_id": "5I02W-16-8278a", 
    "msgType":"outgoing",
    "msgStatus":"",
    "chat_type": "chat", 
    "from": "zw123",
    "timestamp": 1403099033211, 
    "to": "1402541206787",
    "eventType"："",//“chat“上行消息、“chat_offline”离线消息，可以都选择
    "payload": {
        "bodies": [
          {
             "type":"custom",
    		 "customEvent":"userCard",
    		 "customExts":[
    			{
    				"username":"zhangsan"
				},
				{
                    "headurl":"http://...jep"
                }
			  ]
          }
        ],
        "ext": {
            "key1": "value1", 
    		   ...
         }
    }
}

```



- 群组信息`im_group`

  > 环信群属性是否都需要拿过来

```json
{
    "groupId": "环信群组id", 
  //群类型
    "owner":"群主", // 医生
    "groupName":"群组名称",
    "description":"群介绍",
    "isPublic":true,
    "maxMembers":10,//群最大成员数       
    "createTime": 1600977286501,
    "needApproveToJoin": false, // 新成员加入需要管理员审批
    "groupMembers": [
        {
            "identityType": 1, // 成员类型， 1医生，0患者,6医助
            "userId": 4597,// 业务系统ID和环信不一致存两个 
            "emId":100001,// 环信id
            "userName": "赵圣蕊",// 成员姓名
          	"joinTime":1600977286501,// 加入群时间
          	"mHeadUrl": "https://img.drstrong.cn/doctor/images/photo/4597/072bf31b-485b-4125-967c-b9512ccebf4b.jpg", //头像
          	"isDelete":0// 成员群状态（业务删除），0是1否
        }, 
        {
            "mType": 0, 
            "mId": 49018, 
            "emId":100002,
            "mName": "聂井秀",
            "joinTime":1600977286501,
          	"mHeadUrl": "https://img.drstrong.cn/doctor/images/photo/4597/072bf31b-485b-4125-967c-b9512ccebf4b.jpg", 
          	"isDelete":0
        }, 
        {
            "mType": 6, 
            "mId": 415, 
            "emId":100003,
            "mName": "和雪娟",
            "joinTime":1600977286501,
          	"mHeadUrl": "https://img.drstrong.cn/doctor/images/photo/4597/072bf31b-485b-4125-967c-b9512ccebf4b.jpg", 
          	"isDelete":0
        }
    ]
}
```



## 五、各模块设计

### 1 用户管理

#### 1.1 初始化系统用户

​	集成环信后，需要将系统的现有用户注册到环信系统中，为每一个app用户创建一个环信账号。环信本身不提供用户体系，不保存用户app的业务数据。创建环信账号仅需要以下信息（也可集成用户的其他信息，比如昵称、生日等）：

| 名称     |  字段名  | 数据类型 | 描述                                                         |
| -------- | :------: | :------: | :----------------------------------------------------------- |
| 环信 ID  | username |  String  | 在 AppKey 的范围内唯一用户名，也是第三方用户体系中的primarykey。 |
| 用户密码 | password |  String  | 用户登录环信使用的密码。为保证第三方用户体系中的账号密码不必要的泄露给环信，建议对第三方用户体系的账号密码做一次hash算法。然后在手机端登录环信时，客户端同样使用hash后的密码登录。 |
| 昵称     | nickname |  String  | 用户推送时使用                                               |

​	在初始化的时候，编写脚本循环用创建环信用户的 REST 方法即可。环信推荐环信id可以和已有的 APP 用户体系的用户的 primarykey 相同。这样做的好处是不需要对现有 APP 后台的数据库的用户表做任何修改（比如不需要给用户表增加一个叫环信账号 ID 的字段）。但是我们现有系统的用户分布在三张表中，分别是医生`doctor`、医助`bs_user_info`和患者`patient`，也就是说我们的用户id是对各自表是唯一的，不是全局唯一的，而环信要求用户id是全局唯一的，所以需要特殊处理一下，需要统一生成环信id。

- 环信用户id ###

  统一id生成方案

- 环信账号登录密码 ###

  

#### 1.2 用户注册

​    用户注册成功后，交给**mq**异步注册环信用户，如果环信注册失败，继续重试注册。

> ​	注册模式分两种，开放注册和授权注册。只有开放注册时，才可以客户端注册。注册用户名会自动转为小写字母，所以建议用户名均以小写注册。（强烈建议开发者通过后台调用 REST 接口去注册环信 ID，客户端注册方法不提倡使用。）
>
> - 开放注册是为了测试使用，正式环境中不推荐使用该方式注册环信账号；
> - 授权注册的流程应该是您服务器通过环信提供的 REST API 注册，之后保存到您的服务器或返回给客户端。

> ​	当 APP 和环信集成的时候，需要把 APP 系统内的已有用户和新注册的用户和环信集成，为每个已有用户创建一个环信的账号（环信 ID），并且 APP 有新用户注册的时候，需要同步的在环信中注册。**在注册环信账户的时候，需要注意环信 ID 的规则：**
>
> - 使用英文字母和（或）数字的组合
> - 不能使用中文
> - 不能使用 email 地址
> - 不能使用 UUID
> - 用户ID的长度在64字节以内
> - 中间不能有空格或者井号（#）等特殊字符
> - 允许的用户名正则 “[a-z0-9_-.]*”（a~z小写字母/数字/下划线/横线/英文句号），其他都不允许 **如果是大写字母会自动转成小写**
> - 不区分大小写。系统忽略大小写，认为 AA、Aa、aa、aA 都是一样的。如果系统已经存在了环信 ID 为 AA 的用户，再试图使用 aa 作为环信 ID 注册新用户，系统返回用户名重复，以此类推, 因此建议用户使用小写字母，否则可能遇到一些异常情况。但是请注意：环信 ID 在数据上的表现形式还是用户最初注册的形式，注册时候使用的大写就保存大写，是小写就保存小写。即：使用 AA 注册，环信保存的 ID 就是 AA；使用 Aa 注册，环信保存的 ID 就是 Aa，以此类推。

#### 1.3 用户修改密码

​	每次当 APP 用户的密码被修改时，也要更新该 APP 用户对应的环信账号的密码。为保证安全，要求只在服务器端调用修改环信账号密码的 REST 方法。

#### 1.4 设置用户昵称

​	如果在用户注册的时候，没有设置用户昵称，可以通过此接口设置用户昵称。设置用户的推送昵称主要原因，是在离线推送时使用。

#### 1.5 删除环信用户

​	用户注销时，调用im服务删除环信用户接口，删除环信用户。

### 2 群组

#### 2.1 初始化群组

​	将现有群组信息导入到环信，并保存环信群组id。


#### 2.2 创建群组

​	将医生、医助和患者分配在一个环信群组中，可以实现他们之间的消息互通。在患者线下扫医生二维码时创建二人群组，医生为群主，如果医生和患者同时授权医助，将医助也添加到群组成员里。

​	群组创建成功后，环信服务端会返回群组id，将这个群组id我们系统内的群组信息绑定到一起。

#### 2.3 添加群成员

​	开启医助时，将医助添加到环信群组中，同时添加的mongodb中的群组表中。

#### 2.4 移除群成员

​	关闭医助时，将医助从环信群组中移除，并将mongodb中群组表里的医助状态设置为不可用。

#### 2.5 获取一个用户参与的所有群组

​	根据据用户名称获取该用户加入的全部群组接口。当医生开启关闭医助时需要查询医生的所有群聊列表，当患者开启关闭医助时，需要查询患者所有群聊列表，医助也需要查询相关群聊列表。

#### 2.6 群禁言

​	医生客户端删除患者后，将患者在环信群中禁言，mongodb的群组表是否也要记录这个患者禁言的状态？###

### 3 消息

#### 3.1 消息类型

>  消息类型编码重新定义，还是用原来的? ###
>
>  是否需要记录消息发送者的类型，比如这个消息是医生发的，还是患者发的？###X
>
>  系统消息的发送者，统一都设置admin？ ###
>
>  有些消息是针对患者的，如果都发到群中，需要客户端特殊处理。比如支付订单消息，只能患者能够看到
>
>  撤回的消息，mongo消息表中，需要同步吗？## 消息状态，咨询环信

| 消息类型                                                     | 旧编号                                   | 新编码 |
| ------------------------------------------------------------ | ---------------------------------------- | ------ |
| 文本                                                         | 1                                        | 20001  |
| 图片                                                         | 2                                        | 20002  |
| 音频                                                         | 3                                        | 20003  |
| 视频                                                         | 8                                        | 20004  |
| ~~病例（历史）~~                                             | 10004                                    |        |
| 病情咨询：医生向患者发起的病情咨询，患者打开填写病情描述 【只有患者能够收到】 |                                          | 21001  |
| 医生给患者的病例：问诊中，医生给患者填写的病例               | 直接发送给微信，未定义类型，消息表未记录 | 21003  |
| 患者发送给医生的线下病例：患者填写的线下门诊病例             | 10011                                    | 21002  |
| 中药处方                                                     | 16                                       | 22001  |
| 西药处方                                                     | 17                                       | 22002  |
| 健康辅助方                                                   | 22                                       | 22003  |
| 诊后随访计划                                                 | 10009                                    | 23005  |
| 诊后随访问卷：医生发起                                       | 10010                                    | 23001  |
| 诊后随访问卷：健康管家发起                                   | 10020                                    | 23002  |
| 诊后随访问卷：患者发起                                       | 10030                                    | 23003  |
| 指导意见：医生发给患者的                                     | 直接发送给微信，未定义类型，消息表未记录 | 23004  |
|                                                              |                                          |        |
| 支付消息：发起问诊时，如果医生设置了收费，想患者发送支付消息，患者打开支付 |                                          | 24000  |
|                                                              |                                          |        |
| 问诊开始                                                     | 原先未定义，普通文本                     | 25001  |
| 问诊结束                                                     |                                          | 25002  |
| 订单退款成功                                                 |                                          | 25003  |
| 用药提醒                                                     |                                          | 25004  |
| 诊费退回提示                                                 |                                          | 25005  |
| 处方作废                                                     |                                          | 25006  |
| 处方即将失效                                                 |                                          | 25007  |
| 续方失败                                                     |                                          | 25008  |
| 订单发货                                                     |                                          | 25009  |
| 诊费支付成功提示                                             | sysMsgType:1 ，type:1024                 | 25010  |



- 文本消息

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 1, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies": {
           "msg":"你好" //文本内容
        },
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 图片消息

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 2, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies": {
           "url":"http：//.../112.jeg", //图片路径
           "size":12332
        },
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 音频消息

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 3, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies": {
           "url":"http：//.../112.mp3", //音频路径
           "size":12332
        },
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 视频消息

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 8, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies": {
           "url":"https://img.drstrong.cn/cv/2021/08/17/23324411111387159.mp4", //视频路径
           "size":12332
        },
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```



- 线下病历消息：医生发起病例咨询消息，患者填写的线下门诊病例

> 原系统有两个消息类型10004和10011
>
> ```json
> // 10004
> "content": {
>      "text": "病情描述<br/>--------------------<br/>【患者】测试一下	男	28<br/>【诊断】哈哈哈哈哈<br/>贼难受<br/>--------------------<br/>北京医院|男科|小周", 
>      "_class": "com.naiterui.ehp.bs.im.network.protocl.CustomizedMessage"
>  }
> // 10011
> "content": {
>      "text": "{\"createAt\":1600978740000,\"createBy\":\"SYSTEM\",\"description\":\"我是病情描述\",\"doctorId\":2965,\"id\":\"5f6cff3485bc8e558c2313fa\",\"offlineDepartment\":\"111\",\"offlineDiagnosis\":\"111\",\"offlineDoctor\":\"111\",\"offlineHospital\":\"111\",\"patientAge\":29,\"patientAgeUnit\":\"\",\"patientGender\":1,\"patientId\":18109,\"patientName\":\"毛攀飞\"}", 
>      "_class": "com.naiterui.ehp.bs.im.network.protocl.CustomizedMessage"
>  }
> ```

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 10011, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies": {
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
        },
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}


```

- 西药处方消息

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 16, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies": {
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
        },
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 中药处方消息

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 17, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies": {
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
        },
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 健康辅助方

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 22, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies":{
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
            "totalPrice": 50400, 
            "_class": "com.naiterui.ehp.bs.im.network.protocl.HealthPrescription"
        }, 
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 诊后随访计划 10009

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 10009, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies":{
            "planRecordId": 214, 
            "planTitle": "CP", 
            "surveyTitle": "慢性前列腺炎症状评分(NIH-CPSI)", 
            "planType": 2, 
            "planDetail": [
                "第15天", 
                "第30天", 
                "第60天"
            ], 
            "_class": "com.naiterui.ehp.bs.im.network.protocl.SurveyPlan"
        }, 
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 诊后随访问卷：医生发起 10010

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 10010, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies": {
            "formRecordId": 11, 
            "formSendId": 192958, 
            "formTitle": "慢性前列腺炎症状评分(NIH-CPSI)", 
            "formUrl": "https://patient.drstrong.cn/vue/dist/#/quesPrvw/11?x_field_1=192958", 
            "sendType": 3, 
            "formTime": 1629087555000, 
            "_class": "com.naiterui.ehp.bs.im.network.protocl.SurveyForm"
        }, 
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 诊后随访问卷：健康管家发起 10020

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 10020, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies": {
            "formRecordId": 11, 
            "formSendId": 192180, 
            "formTitle": "慢性前列腺炎症状评分(NIH-CPSI)", 
            "formUrl": "https://patient.drstrong.cn/vue/dist/#/quesPrvw/11?x_field_1=192180", 
            "sendType": 3, 
            "formTime": 1629075061000, 
            "_class": "com.naiterui.ehp.bs.im.network.protocl.SurveyForm"
        }, 
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 诊后随访问卷：患者发起 10030

```json
{
    "msgId":3265878666,// 消息id
    "chatType":"groupchat",// chat: 单聊；groupchat: 群聊；chatroom: 聊天室
    "msgType": 10030, // 消息类型
    "from": 3565,// 发送者id
    "to": 6898,// 消息接收者id，用户或群组id
    "sendTime": 1582018713857, // 发送时间
    "payload": {
       "bodies":{
            "formRecordId": 16, 
            "formSendId": 183208, 
            "formTitle": "用药情况随访问卷", 
            "formUrl": "https://patient.drstrong.cn/vue/dist/#/quesAnsr/16/183208", 
            "formSendTime": 1629259380000, 
            "formSubmitTime": 1629266220000, 
            "formResult": "0分", 
            "_class": "com.naiterui.ehp.bs.im.network.protocl.SurveyResult"
        }, 
       "ext": 
           "key1": "value1", 
    		   ...
        }
    }
}
```

- 病情咨询

  > 医生发起的病情咨询

- 订单退款成功

  > 患者发起售后退款退货已退至原账户

- 用药提醒

  >  定时提醒患者及时用药

- 支付消息

  > 需要付费时，推送给患者的付费消息，是否属于系统消息

- 系统消息

  > 有的系统消息，不是发给群里所有人的，比如订单支付消息，只有患者才能看到

  - 问诊开始
  - 问诊结束
  - 诊费支付成功提示  sysMsgType:1 ，type:1024 （）

  - 诊费退回提示
  - 订单支付
  - 处方作废
  - 处方即将失效
  - 续方失败
  - 订单发货

#### 3.1 消息发送

- 客户端

  由客户端直接往环信发送消息，不需要im服务端中转消息，如果服务端想要拦截消息，可以在环信的前置或者后置回调中处理。

  客户端发送多媒体消息两种方案：

  - 直接调用环信api发送

    内部实现，也是需要有先上传到环信服，再发送。

  - 先将文件上传到七牛云，上传成功后，七牛云返回url，客户发送该url

  > 是否需要审核图片，鉴黄？###
  >
  > 图片权限问题？###

- 服务端

  - 转发到环信的系统消息，由服务端转发
  - 转发到微信公众号的消息，是继续由患者端转发，还是迁移到im服务中？ ###

#### 3.2 消息持久

​	在环信后置回调中持久消息。针对多媒体消息，发送不同的消息，服务端消息持久的逻辑不一样。

- 直接调用环信api发送

  在后置回调中拿到该文件在环信服务器的url，然后根据这个url将图片下载下来，再上传到七牛云中，同时将消息中文件url替换成七牛云的url，最后将消息存储在mongo中。

- 先将文件上传到七牛云，上传成功后，七牛云返回url，客户发送该url

  不需任何处理，直接储存即可。

### 4 发起问诊

- 付费前禁言

>   当医生或患者发起非免费问诊，在付费前，患者需要被禁言，处理方式为在发消息的前置回调方法中处理拒绝该消息发送

### 5.历史数据迁移

#### 5.1 消息



#### 5.2 会话



#### 5.3 群组



## 六、接口

swagger地址 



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



##  待确定

- 环信唯一id问题
- 消息类型定义
  - 编码重新定义还是用现有的
  - 
- 消息存储
  - 格式和环信一样，还是在环信之上优化；
  - 多媒体消息，七牛云，权限问题和图片审核问题
  - 历史消息，

