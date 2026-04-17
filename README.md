# 极光密码小程序 - 后端

## 项目结构

```
test2/                                    # Spring Boot后端根目录
├── pom.xml                               # Maven依赖配置
├── .gitignore                            # Git忽略文件
│
└── src/main/
    │
    ├── java/com/jiguang/info/
    │   │
    │   ├── JiguangInfoApplication.java  # 启动类
    │   │
    │   ├── common/                       # 通用类
    │   │   ├── PageRequest.java          # 分页请求参数
    │   │   ├── PageResult.java           # 分页响应结果
    │   │   ├── Result.java               # 统一响应包装
    │   │   └── ResultCode.java           # 响应状态码枚举
    │   │
    │   ├── config/                       # 配置类
    │   │   ├── AppProperties.java        # 自定义配置属性
    │   │   ├── CorsConfig.java           # 跨域配置
    │   │   ├── Knife4jConfig.java        # API文档配置
    │   │   ├── MyBatisPlusConfig.java    # MyBatis-Plus配置
    │   │   ├── RedisConfig.java          # Redis配置
    │   │   └── WebMvcConfig.java         # Web MVC配置
    │   │
    │   ├── controller/                   # 控制器层（API接口）
    │   │   ├── ArticleController.java          # 文章接口
    │   │   ├── ArticleLikeController.java      # 文章点赞接口
    │   │   ├── AuthController.java             # 认证接口
    │   │   ├── CategoryController.java         # 分类接口
    │   │   ├── CommentController.java          # 评论接口
    │   │   ├── CommentLikeController.java      # 评论点赞接口
    │   │   ├── DashboardController.java        # 数据大盘接口
    │   │   ├── MemberController.java           # 会员接口
    │   │   ├── TopicController.java            # 话题接口
    │   │   ├── TopicLikeController.java        # 话题点赞接口
    │   │   ├── UploadController.java           # 上传接口
    │   │   ├── UserController.java             # 用户接口
    │   │   └── UserFollowController.java       # 用户关注接口
    │   │
    │   ├── dto/                          # 数据传输对象
    │   │   ├── request/                  # 请求DTO
    │   │   │   ├── ArticleQueryRequest.java
    │   │   │   ├── CommentCreateRequest.java
    │   │   │   ├── MemberOrderCreateRequest.java
    │   │   │   ├── TopicCreateRequest.java
    │   │   │   ├── TopicQueryRequest.java
    │   │   │   ├── UpdateProfileRequest.java
    │   │   │   └── WechatLoginRequest.java
    │   │   └── response/                 # 响应DTO
    │   │       ├── ArticleDetailResponse.java
    │   │       ├── ArticleListResponse.java
    │   │       ├── CommentResponse.java
    │   │       ├── DashboardResponse.java
    │   │       ├── FollowListResponse.java
    │   │       ├── LoginResponse.java
    │   │       ├── MemberPackageResponse.java
    │   │       ├── TopicDetailResponse.java
    │   │       ├── TopicListResponse.java
    │   │       ├── TopicTagResponse.java
    │   │       ├── UserInfoResponse.java
    │   │       └── UserPublicInfoResponse.java
    │   │
    │   ├── entity/                       # 数据库实体类
    │   │   ├── Admin.java                # 管理员
    │   │   ├── Article.java              # 文章
    │   │   ├── ArticleLike.java          # 文章点赞
    │   │   ├── BaseEntity.java           # 基础实体
    │   │   ├── Category.java             # 分类
    │   │   ├── Comment.java              # 评论
    │   │   ├── CommentLike.java          # 评论点赞
    │   │   ├── DashboardData.java        # 数据大盘数据
    │   │   ├── HotCategory.java          # 热门品类
    │   │   ├── MemberOrder.java          # 会员订单
    │   │   ├── MemberPackage.java        # 会员套餐
    │   │   ├── OperationSuggestion.java  # 操作建议
    │   │   ├── Topic.java                # 话题
    │   │   ├── TopicLike.java            # 话题点赞
    │   │   ├── TopicTag.java             # 话题标签
    │   │   ├── User.java                 # 用户
    │   │   └── UserFollow.java           # 用户关注
    │   │
    │   ├── exception/                    # 异常处理
    │   │   ├── BusinessException.java    # 业务异常
    │   │   └── GlobalExceptionHandler.java # 全局异常处理器
    │   │
    │   ├── interceptor/                  # 拦截器
    │   │   ├── AuthInterceptor.java      # 认证拦截器（JWT校验）
    │   │   └── RateLimitInterceptor.java # 限流拦截器
    │   │
    │   ├── mapper/                       # MyBatis Mapper接口
    │   │   ├── AdminMapper.java
    │   │   ├── ArticleLikeMapper.java
    │   │   ├── ArticleMapper.java
    │   │   ├── CategoryMapper.java
    │   │   ├── CommentLikeMapper.java
    │   │   ├── CommentMapper.java
    │   │   ├── DashboardDataMapper.java
    │   │   ├── HotCategoryMapper.java
    │   │   ├── MemberOrderMapper.java
    │   │   ├── MemberPackageMapper.java
    │   │   ├── OperationSuggestionMapper.java
    │   │   ├── TopicLikeMapper.java
    │   │   ├── TopicMapper.java
    │   │   ├── TopicTagMapper.java
    │   │   ├── UserFollowMapper.java
    │   │   └── UserMapper.java
    │   │
    │   ├── service/                      # 业务逻辑层
    │   │   ├── ArticleLikeService.java
    │   │   ├── ArticleService.java
    │   │   ├── CommentLikeService.java
    │   │   ├── CommentService.java
    │   │   ├── DashboardService.java
    │   │   ├── MemberService.java
    │   │   ├── TopicLikeService.java
    │   │   ├── TopicService.java
    │   │   ├── TopicTagService.java
    │   │   ├── UserFollowService.java
    │   │   ├── UserService.java
    │   │   └── impl/                     # 实现类
    │   │       ├── ArticleLikeServiceImpl.java
    │   │       ├── ArticleServiceImpl.java
    │   │       ├── CommentLikeServiceImpl.java
    │   │       ├── CommentServiceImpl.java
    │   │       ├── DashboardServiceImpl.java
    │   │       ├── MemberServiceImpl.java
    │   │       ├── TopicLikeServiceImpl.java
    │   │       ├── TopicServiceImpl.java
    │   │       ├── TopicTagServiceImpl.java
    │   │       ├── UserFollowServiceImpl.java
    │   │       └── UserServiceImpl.java
    │   │
    │   └── util/                         # 工具类
    │       ├── ContentUtil.java          # 内容处理（XSS过滤等）
    │       ├── FileUploadUtil.java       # 文件上传工具
    │       ├── JwtUtil.java              # JWT工具
    │       └── UserContext.java          # 用户上下文（ThreadLocal）
    │
    └── resources/
        └── application.yml               # 应用配置文件
```

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.0 | 核心框架 |
| MyBatis-Plus | 3.5.5 | ORM框架 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | - | 缓存/限流 |
| JWT | 0.12.3 | 认证授权 |
| Hutool | 5.8.24 | 工具类库 |
| Knife4j | 4.4.0 | API文档 |
| Lombok | - | 简化代码 |

## 核心控制器

| Controller | 路径前缀 | 功能说明 |
|------------|----------|----------|
| AuthController | /auth | 微信登录、刷新Token、退出 |
| UserController | /user | 用户信息、资料更新、关注列表 |
| TopicController | /topics | 话题CRUD、列表查询、详情 |
| ArticleController | /articles | 文章列表、详情 |
| CommentController | /comments | 评论列表、子评论、创建删除 |
| MemberController | /member | 会员套餐、订单 |
| DashboardController | /dashboard | 数据大盘、热门品类、操作建议 |
| UploadController | /upload | 文件上传 |

## 数据库表

| 表名 | 说明 |
|------|------|
| t_user | 用户表 |
| t_admin | 管理员表 |
| t_topic | 话题表 |
| t_article | 文章表 |
| t_comment | 评论表 |
| t_topic_like | 话题点赞表 |
| t_article_like | 文章点赞表 |
| t_comment_like | 评论点赞表 |
| t_user_follow | 用户关注表 |
| t_category | 分类表 |
| t_topic_tag | 话题标签表 |
| t_member_package | 会员套餐表 |
| t_member_order | 会员订单表 |
| t_dashboard_data | 数据大盘数据表 |
| t_hot_category | 热门品类表 |
| t_operation_suggestion | 操作建议表 |

## 配置说明

### 默认配置

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| 服务端口 | 8080 | - |
| API前缀 | /api | - |
| 环境 | local | 开发环境 |

### 必需环境变量

```bash
# 数据库
MYSQL_HOST=localhost
MYSQL_PORT=3306
MYSQL_DATABASE=dewu_info
MYSQL_USERNAME=root
MYSQL_PASSWORD=123456

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# 微信小程序
WECHAT_APP_ID=你的AppID
WECHAT_APP_SECRET=你的AppSecret
```

## API文档

启动服务后访问：`http://localhost:8080/api/doc.html`
