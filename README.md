# 项目结构说明及部署

## 项目结构
1. 前端vue
2. Spring Boot后端，已编译为jar包（target下的guandan_review-0.0.2-SNAPSHOT.jar）
3. python后端，模型调用接口，包含gpu推理版本和cpu推理版本。
4. 训练数据集及处理脚本。
5. 模型源文件。

## 部署
1. 数据库使用的是mysql，具体建表见数据库设计文档。
2. 前端打包为静态资源，dist目录，部署使用nginx反向代理（端口任意，我们使用的是8888）。
3. Spring Boot后端直接运行jar包，默认配置使用8082端口（前端访问端口），需要java 17+。运行时可以使用配置文件，配置见application.yml。
4. python 模型调用接口需要Python 3.8 ~ 3.11、torch 2.0.0+、transformers 4.30.0+、fastapi、uvicorn 0.23.0+、pydantic 2.0.0+、typing-extensions 	4.5.0+。放在models同级目录下运行（models/Guan是模型文件，代码中设置了目录），工作在8081端口

