# asd-queue

安时达消息队列

1、自研分布式延时队列，无边界定时器，所有数据采用内存存储  
2、支持集群部署，自动选举，多节点自动同步实时数据，自动故障转移  
3、依托netty网络服务，单机1000并发qps5.7W 


```
## /延时队列
```text
暂无描述
```
#### 接口状态
> 已完成

#### 接口URL
> http://127.0.0.1:8080/api/add

#### 请求方式
> POST

#### Content-Type
> json

#### 请求Header参数
参数名 | 示例值 | 参数类型 | 是否必填 | 参数描述
--- | --- | --- | --- | ---
auth | 0916dfb52900474075039f0083cc8eb7 | String | 是 | #延迟值：JBa2S5rb3yO3zjDb$%*r 加当前年-月-日,字符串再反转，再MD5
#### 请求Body参数
```javascript
{
    "url": "http://127.0.0.1:8080/api/test",
        "data": "{\"oerderNo\":\"GD202311030023\"}",
        "type": "GD",
        "delayTime": 300000,
        "retryNum":0,
        "retryInterval":5000
}
```
参数名 | 示例值 | 参数类型 | 是否必填 | 参数描述
--- | --- | --- | --- | ---
url | http://127.0.0.1:8080/api/test | String | 是 | 回调地址
data | {"oerderNo":"GD202311030023"} | String | 是 | 回调参数
type | GD | String | 是 | 来源系统
delayTime | 300000 | Integer | 是 | 延时时间（毫秒）
retryNum | 0 | Integer | 是 | 重试次数
retryInterval | 5000 | Integer | 是 | 重试时间间隔（毫秒）
#### 认证方式
```text
noauth
```

#### 成功响应示例
```javascript
{
	"code": 200,
	"message": "添加成功",
	"data": {
		"uuid": "d8e930ad-6718-4d12-a042-0a67185aea78",
		"url": "http://127.0.0.1:8080/api/test",
		"data": "{\"oerderNo\":\"GD202311030023\"}",
		"type": "GD",
		"retryNum": 0,
		"retryInterval": 5000,
		"delayTime": 1702975302766
	}
}
```

## /删除延时队列
```text
根据 uuid 删除延时队列任务
```
#### 接口状态
> 已完成

#### 接口URL
> http://localhost:8080/api/remove?uuid=7e6ffac5-30a3-4765-9715-c381dbd93999

#### 请求方式
> GET

#### Content-Type
> json

#### 请求Header参数
参数名 | 示例值 | 参数类型 | 是否必填 | 参数描述
--- | --- | --- | --- | ---
auth | 0916dfb52900474075039f0083cc8eb7 | String | 是 | #延迟值：JBa2S5rb3yO3zjDb$%*r 加当前年-月-日,字符串再反转，再MD5

#### 请求Query参数
参数名 | 示例值 | 参数类型 | 是否必填 | 参数描述
--- | --- | --- | --- | ---
uuid | 7e6ffac5-30a3-4765-9715-c381dbd93999 | String | 是 | 任务唯一标识

#### 认证方式
```text
noauth
```

#### 成功响应示例
```javascript
{
	"code": 200,
	"message": "移除成功",
	"data": []
}
```
