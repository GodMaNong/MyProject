###1.AI配置接口
**接口地址:**/livecloud/ai/config.pagex

**input:**
```

```
**output:**
```json
{
  "success": true,
  "code": 1,
  "msg": "",
  "data": {
    "enabled": true,
    "title": "新对话", //标题
    "messageId": "14088617cfd3479e568a969678fc2e66",
    "hideModel": false, //是否隐藏模型
    "hideAssistant": false, //是否隐藏助手
    "data": [
      {
        "message": "您好，我是您的智能助理，很高兴为您服务。", //会话内容
        "type": 1 //0：用户 1：AI;
      }
    ],
    "records": [ //历史记录
      {
        "id": "String", //角色id
        "title": "String",// 名称
        "messageId": "String"// 会话id
      }
    ],
    "roleModel": {
      role: {
        "id": "0", //角色id
        "name": "智能助手",// 角色名称
        "description": "智能助手"// 角色描述
        "picture": "图片"// 角色图片
        "ability":{
          "onlineSearch": boolean, //联网搜索
          "uploadImage": boolean,// 上传图片
          "uploadVideo": boolean// 上传视频
          "uploadVoice": boolean// 上传语音
          "uploadDocument": boolean// 上传文档
        }
      },
      roleModels: [
        {
          "id": "0", //角色id
          "name": "智能助手",// 角色名称
          "description": "智能助手"// 角色描述
          "ability":{
            "onlineSearch": boolean, //联网搜索
            "uploadImage": boolean,// 上传图片
            "uploadVideo": boolean// 上传视频
            "uploadVoice": boolean// 上传语音
            "uploadDocument": boolean// 上传文档
          }
        } ,...
      ]
    },
    "aiModel": {
      "name": String, //当前正在使用的模型
      "aiModels": [  //模型列表
        String,...
      ]
    }
  }
}
```

###2.上传文件接口
**接口地址:**/livecloud/ai/upload.pagex

**input:**
```
     multipart/form-data
     file: 文件(必填)
```

**output:**
```json
{
  "success": true,
  "code": 1,
  "msg": "",
  "data": {
    "id": String,// 文件id
    "type": int,// 文件类型  add:增加 1:图片 2:视频 3:文档 0:默认
    "name": String,// 文件名称
    "url": String//访问地址
  }
}
```



    private String id;
    private int type;
    private String name;
    private String url;

###3.会话
**接口地址:**/livecloud/ai/message.pagex

**input:**
```
     { 
         messageId : 会话id,
         message : 消息内容
         roleId : 角色id
         fileList :[
          String,// 文件id
         ]   
     }
```

**output:**
SSE数据
例如 data:{"eventId":"2f457ec126fb926c8ea2e84014c0e594","text":"根据输入的省、市、区、产业类型，获取对应地区的产业分布情况","type":3,"step":{"id":"B7PpSfPCmmzXHTxmeENS2DhZIsXCqlPt","status":2,"message":"根据输入的省、市、区、产业类型，获取对应地区的产业分布情况工具调用完成","time":"390ms"}}
```json
{
  "eventId" : String //会话id,
  "text" : String  //消息内容
  "type" : int  //类型  1||普通输出 2||状态输出 3||执行步骤输出
  "step" :{
    "id": String //状态id
    "status":int, //1||执行中 2||已完成 3||失败   
    "message": String //详细内容 
    "time": String //执行时间
  }
}
```


###4.操作角色方法
**接口地址:** /livecloud/ai/roleModel/operate.pagex

**input:**
```
     String id；// id(增加时为空，修改删除时为角色id)
     String name；// 角色名称
     String description; // 角色描述
     String description; // 角色描述
     String operate; // 操作 add:增加 update:修改 delete:删除 confirm:确认
     File file; // 文件
     
```

**output:**
```json
{
  "success": true,
  "code": 1,
  "msg": "",
  "data": {
    roleModel: {
      "id": "0", //角色id
      "name": "智能助手",// 角色名称
      "description": "智能助手"// 角色描述
    },
    roleModels: [
      {
        "id": "0", //角色id
        "name": "智能助手",// 角色名称
        "description": "智能助手"// 角色描述
      } ,...
    ]
  }
}
```
###5.操作记录方法
**接口地址:** /livecloud/ai/record/operate.pagex

**input:**
```
     String id；// id(增加时为空，修改删除时为角色id)
     String title；// 记录标题
     String operate; // 操作 confirm:确认 update:修改 delete:删除 list:列表
```

**output:**
```json
{
  "success": true,
  "code": 1,
  "msg": "",
  "data": {
    id: "0", //会话id
    title: "新对话",// 会话标题
    messageId: "0"// 会话标识吗
    "sessionRecordList": [ //历史记录
      {
        "id": "String", //角色id
        "title": "String",// 名称
        "messageId": "String"// 会话id
      }
    ],
    data: [
      {
        "message": "您好，我是您的智能助理，很高兴为您服务。", //会话内容
        "type": 1 //0：用户 1：AI;
        "attachments": [
         {
           "type": 1, // 0：未识别 1：图片, 2：视频 3:文档;
           "name": String, //文件名称
           "url": String //文件地址
         }
       ],
        "step": [
          {
            "text": String,  //显示文本
            "id": String, //id 消息id
            "status": int, // 1||执行中 2||已完成 3||失败
            "message": String,//详细内容
            "time":  String //执行时间
          },...
        ]
      }，...
    ],
  }
}
```
###6.获取标题
**接口地址:** /livecloud/ai/buildTitle.pagex

**input:**
```
     String messageId；// 会话id
```

**output:**
```json
{
  "success": true,
  "code": 1,
  "msg": "",
  "data": {
    title: "新对话",// 会话标题
  }
}
```

###7.获取模型列表
**接口地址:** /livecloud/ai/model.pagex

**input:**
```
 
```
**output:**
```json
{
  "success": true,
  "code": 1,
  "msg": "",
  "data": {
    "name": String, //当前正在使用的模型
    "aiModels": [  //模型列表
      String,...
    ]
  }
}
```

###8.导出数据（PDF/Excel 下载）
**接口地址:** /livecloud/ai/data/export.pagex

> 服务端接收参数后，按 SQL 查询 `ConversationData` 中保存的语句，把结果数据写入 PDF 或 Excel 并以 `application/octet-stream`（或根据后缀推测的 MIME）形式下载到浏览器。

**input:**
```
     String id          // 会话数据id（必填）
     String exportType  // 导出类型：pdf / excel（必填，大小写不敏感）
     String fields      // 导出字段，逗号分隔；为空代表导出全部字段
     String startNumber // 起始条数（含），正整数；为空代表不限制
     String endNumber   // 结束条数（含），正整数；为空代表不限制
                        // startNumber/endNumber 任一为空都视为导出全部；
                        // 两者都传时取区间 [startNumber, endNumber]
```

**output:**
```
二进制流：
  - 当 exportType=excel 时：返回 .xlsx 文件，文件名形如 "<会话名称>.xlsx"
  - 当 exportType=pdf   时：返回 .pdf  文件，文件名形如 "<会话名称>.pdf"

失败时返回 application/json：
{
  "success": false,
  "code": 0,
  "msg": "导出数据不存在",
  "data": null
}
```


###9.获取导出数据预览
**接口地址:** /livecloud/ai/data/export.ui.pagex

> 返回导出数据的元信息（总条数 + 字段名列表），用于前端在下载前预览"将导出多少条数据、哪些列"。

**input:**
```
     String id   // 会话数据id（必填）
```

**output:**
```json
{
  "success": true,
  "code": 1,
  "msg": "",
  "data": {
    "exportType": "pdf;excel",   // 支持的导出类型
    "count": 1234,               // 该 SQL 命中的总条数（-1 表示未统计）
    "fields": [                  // 字段名列表（按 SQL 列顺序）
      "字段A",
      "字段B",
      "字段C"
    ]
  }
}
```

字段说明：
- `exportType`：固定 `"pdf;excel"`，表示同时支持 PDF 与 Excel 导出。
- `count`：通过 SQL `COUNT(*)` 得到的总条数。
- `fields`：从 `ResultSetMetaData.getColumnLabel(i)` 取出的列名/别名集合。

失败时：
```json
{
  "success": false,
  "code": 0,
  "msg": "导出数据不存在",
  "data": null
}
```

