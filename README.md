# yuxi_shop

#### 介绍
作为redis和rag全流程的练手项目
实现了限购抢单的模拟功能；
实现了ai查询商品信息和物流信息的功能。

#### 软件架构
前后端分离,Ai部分由python书写，Java通过http协议调用。

#### 前置条件

1.  Java文件采用的jdk17，Python文件采用Python3.12
2.  需配置本地数据库和ollama对应的model，开启redis和nacos
3.  需注册deepseek的API_KEY，或者将模型换了（可在Python的core包中进行更改）

#### 参与贡献

1.  Fork 本仓库
2.  新建 Feat_xxx 分支
3.  提交代码
4.  新建 Pull Request
