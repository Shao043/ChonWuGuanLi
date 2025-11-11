# 宠物管理系统

## 项目简介

宠物管理系统是一款用于宠物店/医院管理宠物基本信息、主人信息、健康记录和服务预约的信息系统。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.5.0
- Spring Security
- Spring Data JPA
- MySQL
- Lombok
- Validation

### 前端
- Thymeleaf 模板引擎
- Bootstrap 5.3.0 (通过WebJars引入)
- jQuery 3.7.0 (通过WebJars引入)
- HTML5 / CSS3 / JavaScript

## 功能模块

1. **用户管理**
   - 用户登录/注册
   - 权限控制

2. **宠物主人管理**
   - 添加/编辑/删除宠物主人信息
   - 查询宠物主人列表
   - 查看主人详情

3. **宠物管理**
   - 添加/编辑/删除宠物信息
   - 查询宠物列表
   - 上传宠物照片
   - 查看宠物详情

4. **健康记录**
   - 记录宠物体检信息
   - 记录疫苗接种情况
   - 查询健康记录历史

5. **预约服务**
   - 创建服务预约(洗澡、美容等)
   - 查看/修改/取消预约
   - 预约日历视图

## 系统架构

- **表示层**: Thymeleaf模板引擎渲染的Web页面
- **控制层**: Spring MVC Controllers
- **业务层**: Service接口及其实现类
- **数据访问层**: Spring Data JPA Repositories
- **实体层**: JPA实体类
- **DTO层**: 数据传输对象
- **安全层**: Spring Security

## 数据库结构

系统包含以下主要表:

1. **用户表(user)**: 存储系统用户信息
2. **宠物主人表(owner)**: 存储宠物主人信息
3. **宠物表(pet)**: 存储宠物基本信息
4. **健康记录表(health_record)**: 存储宠物健康记录
5. **预约表(appointment)**: 存储服务预约信息

## 开发指南

### 系统要求
- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 构建与运行

1. **克隆项目**
   ```
   git clone <repository-url>
   cd pet-management
   ```

2. **配置数据库**
   - 在MySQL中创建数据库: `pet_management`
   - 修改 `application.properties` 中的数据库连接信息

3. **构建项目**
   ```
   mvn clean package
   ```

4. **运行应用**
   ```
   java -jar target/ChonWuGuanLi-0.0.1-SNAPSHOT.jar
   ```

5. **访问应用**
   - 打开浏览器访问: `http://localhost:8080`
   - 默认管理员账号: `admin` / 密码: `123456`

## API接口

系统同时提供REST API接口，可用于开发移动应用或第三方集成:

- `/api/auth/*`: 认证相关接口
- `/api/owners/*`: 宠物主人相关接口
- `/api/pets/*`: 宠物相关接口
- `/api/health-records/*`: 健康记录相关接口
- `/api/appointments/*`: 预约相关接口

## 部署

项目可以部署在任何支持Java的服务器上，如Tomcat、Jetty等，也可以作为独立的Spring Boot应用运行。 