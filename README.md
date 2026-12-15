# 基于SpringBoot+Vue的智能医院门诊管理系统

**项目编号** `A-143`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-143，基于SpringBoot+Vue的智能医院门诊管理系统」。具体材料以回复为准。

## 项目简介

基于SpringBoot+Vue的智能医院门诊管理系统，面向中小型医疗机构，整合门诊挂号、就诊、收费、药品发放等关键环节，提升医院运营效率，优化患者就医体验。

候诊管理模块为医生提供候诊队列管理功能，支持叫号和完成就诊操作。系统每 30 秒自动刷新候诊队列数据，确保医生端实时掌握候诊情况。

#### 适用角色

- **管理员(admin)**　系统管理、科室管理、医生管理、排班管理、数据统计、菜单管理、角色管理。
- **医生(doctor)**　接诊管理、电子处方、患者查询、个人排班查看。
- **患者(patient)**　预约挂号、候诊查询、就诊记录、费用查询、个人信息管理。
- 新增角色（角色名称、角色标识、描述）。
- **角色菜单分配采用"先删后增"策略**　先删除该角色原有的所有菜单关联，再批量插入新的关联记录。使用 @Transactional 事务保证操作的原子性。

#### 核心功能

**用户管理**

用户列表（分页展示，支持按用户名、角色搜索）。新增用户（用户名、密码、真实姓名、手机号、角色、头像）。

**菜单管理**

新增菜单（菜单名称、路由路径、组件路径、图标、排序、父级菜单、类型：目录/菜单/按钮）。注：菜单管理本身在菜单列表和分配菜单中隐藏。

**科室管理**

科室列表（分页展示，支持按科室名称搜索）。新增科室（科室名称、科室编码、科室描述、科室位置、负责人、联系电话、科室图片）。

**医生信息管理**

医生列表（分页展示，支持按姓名、科室、职称搜索）。新增医生（姓名、性别、科室、职称、专长、简介、照片、联系电话、出诊状态）。

**排班管理**

- 排班列表（分页展示，支持按医生、科室、日期搜索）。
- **新增排班（医生、日期、时段**　上午/下午/全天、最大接诊数）。

**挂号记录管理**

挂号记录列表（分页展示，支持按患者姓名、医生姓名、科室、状态、日期搜索）。挂号状态管理（待就诊、就诊中、已完成、已取消）。

**诊断记录**

就诊记录列表（分页展示，支持按患者、医生、日期搜索）。创建就诊记录（患者信息、主诉、诊断结果、治疗方案、医嘱）。

**处方管理**

开具处方（关联就诊记录，选择药品、用法用量、数量）。处方状态管理（待审核、已审核、已发药、已取消）。

**药品信息管理**

药品列表（分页展示，支持按药品名称、分类搜索）。新增药品（药品名称、分类、规格、单位、单价、库存、生产厂家、药品图片）。

**费用管理**

费用记录列表（分页展示，支持按患者、日期、类型、状态搜索）。创建收费记录（挂号费、诊疗费、药品费、检查费）。

**统计看板（5-7个图表，一屏展示）**

今日挂号数/就诊数/收入 数据卡片。医生接诊量排行（横向柱状图）。

**个人信息管理**

修改个人信息（姓名、手机号、邮箱等）。上传/更换头像（头像更新后同步显示在右上角）。

#### 业务流程与规则

**预约创建流程**

患者选择科室，系统加载该科室的出诊医生列表。患者选择医生，系统加载该医生的可用排班时段。患者选择排班时段，系统显示剩余号源。

#### 系统设计

- **（3）数据访问层**　使用MySQL 8.0关系型数据库存储系统数据，通过MyBatis持久化框架进行数据库操作。MyBatis通过XML映射文件定义SQL语句，支持动态SQL、关联查询和分页查询。PageHelper分页插件实现物理分页，避免全表查询带来的性能问题。

## 界面截图

[![演示视频 00:02](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/01.jpg)
[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/02.jpg)

[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/03.jpg)
[![演示视频 00:33](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/04.jpg)

[![演示视频 00:48](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/05.jpg)
[![演示视频 01:04](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/06.jpg)

[![演示视频 01:53](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/07.jpg)
[![演示视频 02:08](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/08.jpg)

[![演示视频 02:26](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/09.jpg)
[![系统登录页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-143/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-143」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
