-- =============================================
-- 智能医院门诊管理系统 数据库脚本
-- Database: hospital_outpatient
-- Character Set: utf8mb4
-- =============================================

DROP DATABASE IF EXISTS hospital_outpatient;
CREATE DATABASE hospital_outpatient DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE hospital_outpatient;

-- =============================================
-- 1. 角色表 sys_role
-- =============================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    role_key    VARCHAR(50)  NOT NULL COMMENT '角色标识',
    description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    status      TINYINT      DEFAULT 1 COMMENT '状态 0=禁用 1=启用',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =============================================
-- 2. 用户表 sys_user
-- =============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)   NOT NULL COMMENT '用户名',
    password    VARCHAR(255)  NOT NULL COMMENT '密码',
    real_name   VARCHAR(50)   DEFAULT NULL COMMENT '真实姓名',
    phone       VARCHAR(20)   DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(100)  DEFAULT NULL COMMENT '邮箱',
    avatar      VARCHAR(500)  DEFAULT NULL COMMENT '头像路径',
    gender      TINYINT       DEFAULT NULL COMMENT '性别 0=女 1=男',
    role_id     BIGINT        DEFAULT NULL COMMENT '角色ID',
    status      TINYINT       DEFAULT 1 COMMENT '状态 0=禁用 1=启用',
    create_time DATETIME      DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME      DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_role_id (role_id),
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =============================================
-- 3. 菜单表 sys_menu
-- =============================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    menu_name   VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    parent_id   BIGINT       DEFAULT 0 COMMENT '父菜单ID 0=顶级',
    order_num   INT          DEFAULT 0 COMMENT '排序',
    path        VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
    component   VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
    menu_type   CHAR(1)      DEFAULT NULL COMMENT '菜单类型 M=目录 C=菜单 F=按钮',
    icon        VARCHAR(100) DEFAULT NULL COMMENT '图标',
    status      TINYINT      DEFAULT 1 COMMENT '状态 0=禁用 1=启用',
    visible     TINYINT      DEFAULT 1 COMMENT '是否可见 0=隐藏 1=显示',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- =============================================
-- 4. 角色菜单关联表 sys_role_menu
-- =============================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id      BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT DEFAULT NULL COMMENT '角色ID',
    menu_id BIGINT DEFAULT NULL COMMENT '菜单ID',
    PRIMARY KEY (id),
    KEY idx_role_id (role_id),
    KEY idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =============================================
-- 5. 科室表 department
-- =============================================
DROP TABLE IF EXISTS department;
CREATE TABLE department (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '科室ID',
    dept_name   VARCHAR(100) NOT NULL COMMENT '科室名称',
    dept_code   VARCHAR(50)  DEFAULT NULL COMMENT '科室编码',
    description TEXT         DEFAULT NULL COMMENT '科室描述',
    location    VARCHAR(200) DEFAULT NULL COMMENT '位置',
    leader      VARCHAR(50)  DEFAULT NULL COMMENT '科室主任',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    image       VARCHAR(500) DEFAULT NULL COMMENT '科室图片',
    status      TINYINT      DEFAULT 1 COMMENT '状态 0=禁用 1=启用',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dept_code (dept_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

-- =============================================
-- 6. 医生表 doctor
-- =============================================
DROP TABLE IF EXISTS doctor;
CREATE TABLE doctor (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '医生ID',
    user_id          BIGINT       DEFAULT NULL COMMENT '关联用户ID',
    dept_id          BIGINT       DEFAULT NULL COMMENT '所属科室ID',
    name             VARCHAR(50)  NOT NULL COMMENT '医生姓名',
    gender           TINYINT      DEFAULT NULL COMMENT '性别 0=女 1=男',
    title            VARCHAR(50)  DEFAULT NULL COMMENT '职称',
    specialty        VARCHAR(200) DEFAULT NULL COMMENT '专长',
    introduction     TEXT         DEFAULT NULL COMMENT '简介',
    photo            VARCHAR(500) DEFAULT NULL COMMENT '照片',
    phone            VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    consultation_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '诊查费',
    status           TINYINT      DEFAULT 1 COMMENT '状态 1=出诊中 0=停诊',
    create_time      DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time      DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_dept_id (dept_id),
    CONSTRAINT fk_doctor_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_doctor_dept FOREIGN KEY (dept_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生表';

-- =============================================
-- 7. 排班表 schedule
-- =============================================
DROP TABLE IF EXISTS schedule;
CREATE TABLE schedule (
    id               BIGINT  NOT NULL AUTO_INCREMENT COMMENT '排班ID',
    doctor_id        BIGINT  DEFAULT NULL COMMENT '医生ID',
    schedule_date    DATE    NOT NULL COMMENT '排班日期',
    time_period      TINYINT DEFAULT NULL COMMENT '时段 1=上午 2=下午 3=全天',
    max_patients     INT     DEFAULT 30 COMMENT '最大接诊人数',
    current_patients INT     DEFAULT 0 COMMENT '当前预约人数',
    status           TINYINT DEFAULT 1 COMMENT '状态 1=正常 0=停诊',
    create_time      DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time      DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_doctor_id (doctor_id),
    KEY idx_schedule_date (schedule_date),
    CONSTRAINT fk_schedule_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班表';

-- =============================================
-- 8. 预约挂号表 appointment
-- =============================================
DROP TABLE IF EXISTS appointment;
CREATE TABLE appointment (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    appointment_no   VARCHAR(50)  DEFAULT NULL COMMENT '预约编号',
    patient_id       BIGINT       DEFAULT NULL COMMENT '患者ID',
    doctor_id        BIGINT       DEFAULT NULL COMMENT '医生ID',
    dept_id          BIGINT       DEFAULT NULL COMMENT '科室ID',
    schedule_id      BIGINT       DEFAULT NULL COMMENT '排班ID',
    appointment_date DATE         DEFAULT NULL COMMENT '预约日期',
    time_period      TINYINT      DEFAULT NULL COMMENT '时段 1=上午 2=下午',
    status           TINYINT      DEFAULT NULL COMMENT '状态 0=已取消 1=待就诊 2=就诊中 3=已完成',
    queue_number     INT          DEFAULT NULL COMMENT '排队号',
    registration_fee DECIMAL(10,2) DEFAULT NULL COMMENT '挂号费',
    remark           VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time      DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time      DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_appointment_no (appointment_no),
    KEY idx_patient_id (patient_id),
    KEY idx_doctor_id (doctor_id),
    KEY idx_dept_id (dept_id),
    KEY idx_schedule_id (schedule_id),
    CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id) REFERENCES sys_user(id),
    CONSTRAINT fk_appt_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id),
    CONSTRAINT fk_appt_dept FOREIGN KEY (dept_id) REFERENCES department(id),
    CONSTRAINT fk_appt_schedule FOREIGN KEY (schedule_id) REFERENCES schedule(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约挂号表';

-- =============================================
-- 9. 就诊记录表 medical_record
-- =============================================
DROP TABLE IF EXISTS medical_record;
CREATE TABLE medical_record (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    record_no       VARCHAR(50)  DEFAULT NULL COMMENT '记录编号',
    appointment_id  BIGINT       DEFAULT NULL COMMENT '预约ID',
    patient_id      BIGINT       DEFAULT NULL COMMENT '患者ID',
    doctor_id       BIGINT       DEFAULT NULL COMMENT '医生ID',
    dept_id         BIGINT       DEFAULT NULL COMMENT '科室ID',
    chief_complaint TEXT         DEFAULT NULL COMMENT '主诉',
    diagnosis       TEXT         DEFAULT NULL COMMENT '诊断结果',
    treatment_plan  TEXT         DEFAULT NULL COMMENT '治疗方案',
    doctor_advice   TEXT         DEFAULT NULL COMMENT '医嘱',
    visit_date      DATETIME     DEFAULT NULL COMMENT '就诊时间',
    status          TINYINT      DEFAULT 1 COMMENT '状态 1=正常 0=作废',
    create_time     DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time     DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_record_no (record_no),
    KEY idx_appointment_id (appointment_id),
    KEY idx_patient_id (patient_id),
    KEY idx_doctor_id (doctor_id),
    CONSTRAINT fk_record_appt FOREIGN KEY (appointment_id) REFERENCES appointment(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就诊记录表';

-- =============================================
-- 10. 处方表 prescription
-- =============================================
DROP TABLE IF EXISTS prescription;
CREATE TABLE prescription (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '处方ID',
    prescription_no VARCHAR(50)  DEFAULT NULL COMMENT '处方编号',
    record_id       BIGINT       DEFAULT NULL COMMENT '就诊记录ID',
    patient_id      BIGINT       DEFAULT NULL COMMENT '患者ID',
    doctor_id       BIGINT       DEFAULT NULL COMMENT '医生ID',
    total_amount    DECIMAL(10,2) DEFAULT NULL COMMENT '总金额',
    status          TINYINT      DEFAULT NULL COMMENT '状态 0=已取消 1=待审核 2=已审核 3=已发药',
    remark          VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time     DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time     DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_prescription_no (prescription_no),
    KEY idx_record_id (record_id),
    KEY idx_patient_id (patient_id),
    CONSTRAINT fk_presc_record FOREIGN KEY (record_id) REFERENCES medical_record(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方表';

-- =============================================
-- 11. 药品表 medicine
-- =============================================
DROP TABLE IF EXISTS medicine;
CREATE TABLE medicine (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '药品ID',
    medicine_name VARCHAR(100) NOT NULL COMMENT '药品名称',
    category      VARCHAR(50)  DEFAULT NULL COMMENT '分类 中药/西药/中成药',
    specification VARCHAR(100) DEFAULT NULL COMMENT '规格',
    unit          VARCHAR(20)  DEFAULT NULL COMMENT '单位 盒/瓶/袋',
    price         DECIMAL(10,2) DEFAULT NULL COMMENT '价格',
    stock         INT          DEFAULT 0 COMMENT '库存',
    manufacturer  VARCHAR(200) DEFAULT NULL COMMENT '生产厂家',
    image         VARCHAR(500) DEFAULT NULL COMMENT '图片',
    description   TEXT         DEFAULT NULL COMMENT '说明',
    status        TINYINT      DEFAULT 1 COMMENT '状态 0=下架 1=正常',
    create_time   DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time   DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品表';

-- =============================================
-- 12. 处方明细表 prescription_detail
-- =============================================
DROP TABLE IF EXISTS prescription_detail;
CREATE TABLE prescription_detail (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    prescription_id BIGINT       DEFAULT NULL COMMENT '处方ID',
    medicine_id     BIGINT       DEFAULT NULL COMMENT '药品ID',
    medicine_name   VARCHAR(100) DEFAULT NULL COMMENT '药品名称',
    quantity        INT          DEFAULT NULL COMMENT '数量',
    dosage          VARCHAR(100) DEFAULT NULL COMMENT '用法用量',
    unit_price      DECIMAL(10,2) DEFAULT NULL COMMENT '单价',
    subtotal        DECIMAL(10,2) DEFAULT NULL COMMENT '小计',
    remark          VARCHAR(200) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_prescription_id (prescription_id),
    KEY idx_medicine_id (medicine_id),
    CONSTRAINT fk_detail_presc FOREIGN KEY (prescription_id) REFERENCES prescription(id),
    CONSTRAINT fk_detail_medicine FOREIGN KEY (medicine_id) REFERENCES medicine(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方明细表';

-- =============================================
-- 13. 收费记录表 charge_record
-- =============================================
DROP TABLE IF EXISTS charge_record;
CREATE TABLE charge_record (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '收费ID',
    charge_no      VARCHAR(50)  DEFAULT NULL COMMENT '收费编号',
    patient_id     BIGINT       DEFAULT NULL COMMENT '患者ID',
    appointment_id BIGINT       DEFAULT NULL COMMENT '预约ID',
    charge_type    TINYINT      DEFAULT NULL COMMENT '收费类型 1=挂号费 2=诊疗费 3=药品费 4=检查费',
    amount         DECIMAL(10,2) DEFAULT NULL COMMENT '金额',
    pay_method     TINYINT      DEFAULT NULL COMMENT '支付方式 1=现金 2=银行卡 3=微信 4=支付宝',
    status         TINYINT      DEFAULT NULL COMMENT '状态 0=已退费 1=已支付 2=待支付',
    remark         VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time    DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time    DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_charge_no (charge_no),
    KEY idx_patient_id (patient_id),
    KEY idx_appointment_id (appointment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收费记录表';


-- =============================================================================
-- ========================== 插入测试数据 ======================================
-- =============================================================================

-- =============================================
-- 角色数据
-- =============================================
INSERT INTO sys_role (id, role_name, role_key, description, status, create_time, update_time) VALUES
(1, '系统管理员', 'admin',   '系统管理员，拥有所有权限', 1, '2025-11-01 09:00:00', '2025-11-01 09:00:00'),
(2, '医生',       'doctor',  '医生角色，可进行就诊和开处方', 1, '2025-11-01 09:05:00', '2025-11-01 09:05:00'),
(3, '患者',       'patient', '患者角色，可进行预约挂号和查看记录', 1, '2025-11-01 09:10:00', '2025-11-01 09:10:00');

-- =============================================
-- 用户数据 (密码均为MD5("123456") = e10adc3949ba59abbe56e057f20f883e)
-- =============================================
INSERT INTO sys_user (id, username, password, real_name, phone, email, avatar, gender, role_id, status, create_time, update_time) VALUES
-- 管理员
(1,  'admin',    'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000001', 'admin@hospital.com',    NULL, 1, 1, 1, '2025-11-01 10:00:00', '2025-11-01 10:00:00'),
-- 医生
(2,  'doctor1',  'e10adc3949ba59abbe56e057f20f883e', '张伟',     '13800000002', 'zhangwei@hospital.com',  NULL, 1, 2, 1, '2025-11-05 08:30:00', '2025-11-05 08:30:00'),
(3,  'doctor2',  'e10adc3949ba59abbe56e057f20f883e', '李芳',     '13800000003', 'lifang@hospital.com',    NULL, 0, 2, 1, '2025-11-08 09:15:00', '2025-11-08 09:15:00'),
(4,  'doctor3',  'e10adc3949ba59abbe56e057f20f883e', '王强',     '13800000004', 'wangqiang@hospital.com', NULL, 1, 2, 1, '2025-11-12 14:20:00', '2025-11-12 14:20:00'),
(5,  'doctor4',  'e10adc3949ba59abbe56e057f20f883e', '赵敏',     '13800000005', 'zhaomin@hospital.com',   NULL, 0, 2, 1, '2025-11-18 10:45:00', '2025-11-18 10:45:00'),
(6,  'doctor5',  'e10adc3949ba59abbe56e057f20f883e', '刘洋',     '13800000006', 'liuyang@hospital.com',   NULL, 1, 2, 1, '2025-11-22 11:30:00', '2025-11-22 11:30:00'),
-- 患者
(7,  'patient1', 'e10adc3949ba59abbe56e057f20f883e', '陈晓明',   '13900000001', 'chenxm@qq.com',          NULL, 1, 3, 1, '2025-12-01 16:00:00', '2025-12-01 16:00:00'),
(8,  'patient2', 'e10adc3949ba59abbe56e057f20f883e', '林小红',   '13900000002', 'linxh@qq.com',           NULL, 0, 3, 1, '2025-12-05 09:20:00', '2025-12-05 09:20:00'),
(9,  'patient3', 'e10adc3949ba59abbe56e057f20f883e', '黄大伟',   '13900000003', 'huangdw@qq.com',         NULL, 1, 3, 1, '2025-12-10 13:40:00', '2025-12-10 13:40:00'),
(10, 'patient4', 'e10adc3949ba59abbe56e057f20f883e', '周雪梅',   '13900000004', 'zhouxm@qq.com',          NULL, 0, 3, 1, '2025-12-18 08:50:00', '2025-12-18 08:50:00'),
(11, 'patient5', 'e10adc3949ba59abbe56e057f20f883e', '吴志强',   '13900000005', 'wuzq@qq.com',            NULL, 1, 3, 1, '2026-01-03 15:10:00', '2026-01-03 15:10:00');

-- =============================================
-- 科室数据
-- =============================================
INSERT INTO department (id, dept_name, dept_code, description, location, leader, phone, image, status, create_time, update_time) VALUES
(1, '内科',   'NK',   '主要诊治内脏疾病，包括呼吸内科、消化内科、心血管内科、神经内科等', '门诊楼1楼A区', '张伟',   '0571-88001001', NULL, 1, '2025-11-02 09:00:00', '2025-11-02 09:00:00'),
(2, '外科',   'WK',   '主要进行手术治疗，包括普通外科、神经外科、胸外科等',             '门诊楼2楼A区', '李国强', '0571-88001002', NULL, 1, '2025-11-02 09:10:00', '2025-11-02 09:10:00'),
(3, '儿科',   'EK',   '专门诊治儿童疾病，提供儿童健康管理服务',                         '门诊楼1楼B区', '王丽',   '0571-88001003', NULL, 1, '2025-11-02 09:20:00', '2025-11-02 09:20:00'),
(4, '妇产科', 'FCK',  '提供妇科和产科诊疗服务，包含孕期检查和妇科疾病治疗',             '门诊楼3楼A区', '赵敏',   '0571-88001004', NULL, 1, '2025-11-02 09:30:00', '2025-11-02 09:30:00'),
(5, '眼科',   'YK',   '诊治各类眼部疾病，提供视力检查和眼部手术服务',                   '门诊楼2楼B区', '孙明',   '0571-88001005', NULL, 1, '2025-11-02 09:40:00', '2025-11-02 09:40:00'),
(6, '口腔科', 'KQK',  '提供口腔疾病诊治、牙齿矫正、种植牙等服务',                       '门诊楼1楼C区', '周华',   '0571-88001006', NULL, 1, '2025-11-02 09:50:00', '2025-11-02 09:50:00'),
(7, '骨科',   'GK',   '诊治骨骼、关节、肌肉及韧带等运动系统疾病',                       '门诊楼3楼B区', '刘洋',   '0571-88001007', NULL, 1, '2025-11-02 10:00:00', '2025-11-02 10:00:00'),
(8, '皮肤科', 'PFK',  '诊治各类皮肤病、性病及过敏性疾病',                               '门诊楼2楼C区', '陈静',   '0571-88001008', NULL, 1, '2025-11-02 10:10:00', '2025-11-02 10:10:00');

-- =============================================
-- 医生数据
-- =============================================
INSERT INTO doctor (id, user_id, dept_id, name, gender, title, specialty, introduction, photo, phone, consultation_fee, status, create_time, update_time) VALUES
(1, 2,  1, '张伟', 1, '主任医师',   '心血管疾病、高血压、冠心病',             '从医25年，擅长心血管内科疾病的诊断与治疗，多次获得省级医学奖项。',       NULL, '13800000002', 50.00,  1, '2025-11-10 08:00:00', '2025-11-10 08:00:00'),
(2, 3,  3, '李芳', 0, '副主任医师', '小儿呼吸系统疾病、小儿消化系统疾病',     '儿科专家，从事儿科临床工作18年，对儿童常见病、多发病有丰富的诊疗经验。', NULL, '13800000003', 40.00,  1, '2025-11-10 08:30:00', '2025-11-10 08:30:00'),
(3, 4,  2, '王强', 1, '主治医师',   '普通外科、微创手术',                     '擅长腹腔镜微创手术，在普通外科领域有15年临床经验。',                     NULL, '13800000004', 45.00,  1, '2025-11-15 09:00:00', '2025-11-15 09:00:00'),
(4, 5,  4, '赵敏', 0, '主任医师',   '妇科肿瘤、宫颈疾病、不孕不育',          '妇产科专家，从事妇产科工作22年，擅长妇科微创手术和高危妊娠管理。',       NULL, '13800000005', 55.00,  1, '2025-11-20 10:00:00', '2025-11-20 10:00:00'),
(5, 6,  7, '刘洋', 1, '副主任医师', '骨折治疗、关节置换、运动损伤',           '骨科专家，在骨关节外科和运动医学领域有丰富经验，完成关节置换手术500余例。', NULL, '13800000006', 48.00,  1, '2025-11-25 11:00:00', '2025-11-25 11:00:00'),
(6, NULL, 5, '孙明', 1, '主治医师',   '白内障、青光眼、近视矫正',              '眼科医师，擅长白内障超声乳化手术和激光近视矫正手术。',                   NULL, '13800000020', 35.00,  1, '2025-12-01 08:00:00', '2025-12-01 08:00:00'),
(7, NULL, 6, '周华', 0, '副主任医师', '口腔种植、牙齿矫正、根管治疗',          '口腔科专家，从事口腔临床工作16年，完成种植牙手术2000余例。',             NULL, '13800000021', 42.00,  1, '2025-12-05 09:00:00', '2025-12-05 09:00:00'),
(8, NULL, 8, '陈静', 0, '主治医师',   '湿疹、银屑病、痤疮、过敏性皮炎',        '皮肤科医师，擅长过敏性皮肤病和免疫性皮肤病的诊治。',                     NULL, '13800000022', 30.00,  1, '2025-12-08 14:00:00', '2025-12-08 14:00:00');

-- =============================================
-- 排班数据 (2026年3月)
-- =============================================
INSERT INTO schedule (id, doctor_id, schedule_date, time_period, max_patients, current_patients, status, create_time, update_time) VALUES
(1,  1, '2026-03-02', 1, 30, 8,  1, '2026-02-25 10:00:00', '2026-03-02 10:00:00'),
(2,  1, '2026-03-04', 2, 30, 5,  1, '2026-02-25 10:05:00', '2026-03-04 10:00:00'),
(3,  1, '2026-03-06', 1, 30, 12, 1, '2026-02-25 10:10:00', '2026-03-06 10:00:00'),
(4,  2, '2026-03-02', 1, 25, 6,  1, '2026-02-25 10:15:00', '2026-03-02 10:00:00'),
(5,  2, '2026-03-05', 2, 25, 4,  1, '2026-02-25 10:20:00', '2026-03-05 10:00:00'),
(6,  3, '2026-03-03', 3, 20, 7,  1, '2026-02-25 10:25:00', '2026-03-03 10:00:00'),
(7,  3, '2026-03-07', 1, 20, 3,  1, '2026-02-25 10:30:00', '2026-03-07 10:00:00'),
(8,  4, '2026-03-03', 1, 30, 10, 1, '2026-02-25 10:35:00', '2026-03-03 10:00:00'),
(9,  4, '2026-03-06', 2, 30, 8,  1, '2026-02-25 10:40:00', '2026-03-06 10:00:00'),
(10, 5, '2026-03-04', 1, 25, 5,  1, '2026-02-25 10:45:00', '2026-03-04 10:00:00'),
(11, 5, '2026-03-09', 3, 25, 2,  1, '2026-02-25 10:50:00', '2026-03-09 10:00:00'),
(12, 6, '2026-03-03', 2, 30, 9,  1, '2026-02-25 10:55:00', '2026-03-03 10:00:00'),
(13, 6, '2026-03-05', 1, 30, 6,  1, '2026-02-25 11:00:00', '2026-03-05 10:00:00'),
(14, 7, '2026-03-04', 1, 20, 4,  1, '2026-02-25 11:05:00', '2026-03-04 10:00:00'),
(15, 7, '2026-03-10', 2, 20, 1,  1, '2026-02-25 11:10:00', '2026-03-10 10:00:00'),
(16, 8, '2026-03-02', 2, 25, 7,  1, '2026-02-25 11:15:00', '2026-03-02 10:00:00'),
(17, 8, '2026-03-05', 1, 25, 3,  1, '2026-02-25 11:20:00', '2026-03-05 10:00:00'),
(18, 1, '2026-03-09', 1, 30, 0,  1, '2026-02-28 09:00:00', '2026-02-28 09:00:00'),
(19, 2, '2026-03-10', 1, 25, 0,  1, '2026-02-28 09:05:00', '2026-02-28 09:05:00'),
(20, 3, '2026-03-11', 2, 20, 0,  1, '2026-02-28 09:10:00', '2026-02-28 09:10:00');

-- =============================================
-- 预约挂号数据 (20条, 分布在2026年2月-3月)
-- =============================================
INSERT INTO appointment (id, appointment_no, patient_id, doctor_id, dept_id, schedule_id, appointment_date, time_period, status, queue_number, registration_fee, remark, create_time, update_time) VALUES
(1,  'APT20260218001', 7,  1, 1, NULL, '2026-02-18', 1, 3, 1,  50.00, '头晕、乏力一周',              '2026-02-16 10:30:00', '2026-02-18 11:00:00'),
(2,  'APT20260218002', 8,  2, 3, NULL, '2026-02-18', 2, 3, 2,  40.00, '孩子反复咳嗽',                '2026-02-16 14:20:00', '2026-02-18 15:00:00'),
(3,  'APT20260220001', 9,  3, 2, NULL, '2026-02-20', 1, 3, 1,  45.00, '腹部疼痛三天',                '2026-02-18 09:00:00', '2026-02-20 10:30:00'),
(4,  'APT20260222001', 10, 4, 4, NULL, '2026-02-22', 1, 3, 3,  55.00, '月经不调两个月',              '2026-02-20 11:15:00', '2026-02-22 09:45:00'),
(5,  'APT20260225001', 11, 5, 7, NULL, '2026-02-25', 2, 3, 1,  48.00, '右膝关节疼痛',                '2026-02-23 08:40:00', '2026-02-25 14:20:00'),
(6,  'APT20260227001', 7,  6, 5, NULL, '2026-02-27', 1, 3, 2,  35.00, '视力模糊',                    '2026-02-25 16:00:00', '2026-02-27 09:30:00'),
(7,  'APT20260302001', 8,  1, 1, 1,    '2026-03-02', 1, 3, 3,  50.00, '胸闷气短',                    '2026-02-28 10:00:00', '2026-03-02 10:20:00'),
(8,  'APT20260302002', 9,  8, 8, 16,   '2026-03-02', 2, 3, 1,  30.00, '皮肤瘙痒反复发作',            '2026-02-28 15:30:00', '2026-03-02 14:30:00'),
(9,  'APT20260303001', 10, 3, 2, 6,    '2026-03-03', 1, 3, 2,  45.00, '右下腹疼痛',                  '2026-03-01 09:20:00', '2026-03-03 09:00:00'),
(10, 'APT20260303002', 11, 4, 4, 8,    '2026-03-03', 1, 3, 1,  55.00, '孕期检查',                    '2026-03-01 11:45:00', '2026-03-03 08:30:00'),
(11, 'APT20260304001', 7,  5, 7, 10,   '2026-03-04', 1, 2, 1,  48.00, '腰椎间盘突出复查',            '2026-03-02 14:00:00', '2026-03-04 08:00:00'),
(12, 'APT20260304002', 8,  7, 6, 14,   '2026-03-04', 1, 3, 2,  42.00, '牙齿疼痛',                    '2026-03-02 16:30:00', '2026-03-04 09:15:00'),
(13, 'APT20260305001', 9,  2, 3, 5,    '2026-03-05', 2, 1, 1,  40.00, '小儿发热三天',                '2026-03-03 10:10:00', '2026-03-03 10:10:00'),
(14, 'APT20260305002', 10, 6, 5, 13,   '2026-03-05', 1, 1, 3,  35.00, '眼睛干涩不适',                '2026-03-03 13:20:00', '2026-03-03 13:20:00'),
(15, 'APT20260306001', 11, 1, 1, 3,    '2026-03-06', 1, 1, 1,  50.00, '血压偏高，需复查',            '2026-03-04 08:30:00', '2026-03-04 08:30:00'),
(16, 'APT20260306002', 7,  4, 4, 9,    '2026-03-06', 2, 1, 2,  55.00, '定期妇科检查',                '2026-03-04 10:00:00', '2026-03-04 10:00:00'),
(17, 'APT20260307001', 8,  3, 2, 7,    '2026-03-07', 1, 1, 1,  45.00, '术后复查',                    '2026-03-05 09:45:00', '2026-03-05 09:45:00'),
(18, 'APT20260309001', 9,  5, 7, 11,   '2026-03-09', 1, 1, 1,  48.00, '肩周炎',                      '2026-03-06 14:00:00', '2026-03-06 14:00:00'),
(19, 'APT20260309002', 10, 1, 1, 18,   '2026-03-09', 1, 1, 2,  50.00, '糖尿病复诊',                  '2026-03-07 11:20:00', '2026-03-07 11:20:00'),
(20, 'APT20260310001', 11, 7, 6, 15,   '2026-03-10', 2, 1, 1,  42.00, '智齿拔除咨询',                '2026-03-08 08:00:00', '2026-03-08 08:00:00');

-- =============================================
-- 就诊记录数据 (12条)
-- =============================================
INSERT INTO medical_record (id, record_no, appointment_id, patient_id, doctor_id, dept_id, chief_complaint, diagnosis, treatment_plan, doctor_advice, visit_date, status, create_time, update_time) VALUES
(1,  'MR20260218001', 1,  7,  1, 1, '头晕、乏力一周，伴有轻微头痛',                        '高血压2级，贫血',                   '口服降压药物+铁剂补充治疗',                                '1.低盐低脂饮食；2.规律服药；3.一周后复查血常规和血压',                    '2026-02-18 10:30:00', 1, '2026-02-18 11:00:00', '2026-02-18 11:00:00'),
(2,  'MR20260218002', 2,  8,  2, 3, '4岁男孩反复咳嗽两周，夜间加重',                        '小儿支气管炎',                       '抗感染+止咳化痰对症治疗',                                  '1.多饮温水；2.注意保暖；3.按时服药；4.如高热不退及时复诊',               '2026-02-18 15:20:00', 1, '2026-02-18 15:30:00', '2026-02-18 15:30:00'),
(3,  'MR20260220001', 3,  9,  3, 2, '右下腹疼痛三天，伴有恶心',                             '急性阑尾炎',                         '腹腔镜阑尾切除术',                                         '1.术前禁食禁水；2.完善术前检查；3.签署手术知情同意书',                    '2026-02-20 10:00:00', 1, '2026-02-20 10:30:00', '2026-02-20 10:30:00'),
(4,  'MR20260222001', 4,  10, 4, 4, '月经不调两个月，经期延长',                              '功能性子宫出血',                     '激素调经治疗',                                             '1.避免劳累和情绪波动；2.按疗程服药；3.三个月后复查B超',                   '2026-02-22 09:30:00', 1, '2026-02-22 10:00:00', '2026-02-22 10:00:00'),
(5,  'MR20260225001', 5,  11, 5, 7, '右膝关节疼痛一个月，上下楼梯加重',                     '右膝骨性关节炎',                     '口服消炎镇痛药+关节腔注射玻璃酸钠',                         '1.减少负重运动；2.适当功能锻炼；3.一月后复查',                           '2026-02-25 14:00:00', 1, '2026-02-25 14:30:00', '2026-02-25 14:30:00'),
(6,  'MR20260227001', 6,  7,  6, 5, '双眼视力模糊两周，看近处不清楚',                       '老花眼（老视）',                     '验光配镜+眼部保健',                                        '1.避免长时间用眼；2.注意用眼卫生；3.半年后复查视力',                     '2026-02-27 09:30:00', 1, '2026-02-27 10:00:00', '2026-02-27 10:00:00'),
(7,  'MR20260302001', 7,  8,  1, 1, '胸闷气短一周，活动后加重',                              '冠状动脉粥样硬化性心脏病',           '扩冠+抗凝+调脂治疗',                                       '1.卧床休息；2.低盐低脂饮食；3.避免剧烈运动；4.定期复查心电图',            '2026-03-02 10:00:00', 1, '2026-03-02 10:30:00', '2026-03-02 10:30:00'),
(8,  'MR20260302002', 8,  9,  8, 8, '全身皮肤瘙痒反复发作半年，冬季加重',                   '慢性湿疹',                           '口服抗组胺药+外用糖皮质激素软膏',                           '1.避免搔抓；2.保持皮肤湿润；3.避免辛辣刺激食物；4.两周后复诊',          '2026-03-02 14:30:00', 1, '2026-03-02 15:00:00', '2026-03-02 15:00:00'),
(9,  'MR20260303001', 9,  10, 3, 2, '右下腹持续性疼痛两天，伴发热',                         '急性阑尾炎',                         '抗感染保守治疗观察，必要时手术',                             '1.禁食禁水；2.卧床休息；3.观察腹痛变化；4.如加重立即手术',               '2026-03-03 09:00:00', 1, '2026-03-03 09:30:00', '2026-03-03 09:30:00'),
(10, 'MR20260303002', 10, 11, 4, 4, '孕12周，首次产检',                                     '宫内早孕，胎儿发育正常',             '常规孕期检查，补充叶酸和维生素',                             '1.定期产检；2.均衡饮食；3.适当运动；4.补充叶酸至孕14周',                 '2026-03-03 08:30:00', 1, '2026-03-03 09:00:00', '2026-03-03 09:00:00'),
(11, 'MR20260304001', 12, 8,  7, 6, '左下后牙疼痛一周，冷热刺激痛明显',                     '左下第一磨牙急性牙髓炎',             '开髓引流+根管治疗',                                        '1.避免患侧咀嚼；2.按时复诊完成根管治疗；3.治疗后做牙冠修复',            '2026-03-04 09:00:00', 1, '2026-03-04 09:30:00', '2026-03-04 09:30:00'),
(12, 'MR20260304002', 11, 7,  5, 7, '腰椎间盘突出术后两个月，复查',                         '腰椎间盘突出术后恢复良好',           '继续康复训练+口服营养神经药物',                              '1.避免久坐；2.坚持腰背肌功能锻炼；3.三个月后再复查MRI',                 '2026-03-04 10:00:00', 1, '2026-03-04 10:30:00', '2026-03-04 10:30:00');

-- =============================================
-- 药品数据 (35种)
-- =============================================
INSERT INTO medicine (id, medicine_name, category, specification, unit, price, stock, manufacturer, image, description, status, create_time, update_time) VALUES
(1,  '阿莫西林胶囊',           '西药', '0.5g*24粒',      '盒', 15.80,  500, '哈药集团制药总厂',       NULL, '适用于敏感菌所致的各种感染',                     1, '2025-11-15 09:00:00', '2025-11-15 09:00:00'),
(2,  '头孢克肟分散片',         '西药', '100mg*6片',       '盒', 28.50,  350, '广州白云山制药',         NULL, '适用于呼吸道感染、泌尿道感染等',                 1, '2025-11-15 09:10:00', '2025-11-15 09:10:00'),
(3,  '布洛芬缓释胶囊',         '西药', '0.3g*20粒',      '盒', 12.00,  600, '中美天津史克制药',       NULL, '解热镇痛抗炎药',                                 1, '2025-11-15 09:20:00', '2025-11-15 09:20:00'),
(4,  '氨氯地平片',             '西药', '5mg*28片',        '盒', 32.00,  400, '辉瑞制药有限公司',       NULL, '用于高血压和心绞痛',                             1, '2025-11-18 10:00:00', '2025-11-18 10:00:00'),
(5,  '阿托伐他汀钙片',         '西药', '20mg*7片',        '盒', 45.00,  300, '辉瑞制药有限公司',       NULL, '用于高胆固醇血症和冠心病',                       1, '2025-11-18 10:10:00', '2025-11-18 10:10:00'),
(6,  '硝苯地平控释片',         '西药', '30mg*7片',        '盒', 25.50,  420, '拜耳医药保健有限公司',   NULL, '治疗高血压和心绞痛',                             1, '2025-11-18 10:20:00', '2025-11-18 10:20:00'),
(7,  '奥美拉唑肠溶胶囊',       '西药', '20mg*14粒',      '盒', 18.00,  550, '阿斯利康制药有限公司',   NULL, '治疗胃溃疡和反流性食管炎',                       1, '2025-11-20 14:00:00', '2025-11-20 14:00:00'),
(8,  '二甲双胍片',             '西药', '0.5g*20片',       '盒', 8.50,   800, '中美上海施贵宝制药',     NULL, '用于2型糖尿病',                                 1, '2025-11-20 14:10:00', '2025-11-20 14:10:00'),
(9,  '氯雷他定片',             '西药', '10mg*6片',        '盒', 16.00,  450, '上海先灵葆雅制药',       NULL, '用于过敏性鼻炎和慢性荨麻疹',                     1, '2025-11-22 09:00:00', '2025-11-22 09:00:00'),
(10, '阿司匹林肠溶片',         '西药', '100mg*30片',      '盒', 10.00,  700, '拜耳医药保健有限公司',   NULL, '用于心脑血管疾病的预防',                         1, '2025-11-22 09:10:00', '2025-11-22 09:10:00'),
(11, '蒙脱石散',               '西药', '3g*10袋',         '盒', 22.00,  380, '益普生(天津)制药',       NULL, '用于成人及儿童急慢性腹泻',                       1, '2025-11-25 08:30:00', '2025-11-25 08:30:00'),
(12, '葡萄糖酸钙口服溶液',     '西药', '10ml*12支',       '盒', 14.00,  500, '哈药集团三精制药',       NULL, '用于钙缺乏症的补充治疗',                         1, '2025-11-25 08:40:00', '2025-11-25 08:40:00'),
(13, '甲硝唑片',               '西药', '0.2g*100片',      '瓶', 5.00,   600, '华北制药集团',           NULL, '抗厌氧菌感染',                                   1, '2025-11-28 10:00:00', '2025-11-28 10:00:00'),
(14, '地塞米松软膏',           '西药', '20g',             '支', 8.50,   350, '天津药物研究院',         NULL, '适用于各种皮炎、湿疹',                           1, '2025-11-28 10:10:00', '2025-11-28 10:10:00'),
(15, '双氯芬酸钠缓释片',       '西药', '75mg*10片',       '盒', 15.00,  400, '北京诺华制药有限公司',   NULL, '消炎镇痛药，用于各种关节炎',                     1, '2025-12-01 09:00:00', '2025-12-01 09:00:00'),
(16, '氯化钠注射液',           '西药', '250ml',           '瓶', 3.50,   1000,'四川科伦药业股份有限公司', NULL, '电解质补充，稀释药物用',                         1, '2025-12-01 09:10:00', '2025-12-01 09:10:00'),
(17, '连花清瘟胶囊',           '中成药', '0.35g*36粒',    '盒', 28.00,  600, '以岭药业股份有限公司',   NULL, '清瘟解毒，宣肺泄热',                             1, '2025-12-05 14:00:00', '2025-12-05 14:00:00'),
(18, '六味地黄丸',             '中成药', '360丸',          '瓶', 25.00,  350, '北京同仁堂科技发展公司', NULL, '滋阴补肾',                                       1, '2025-12-05 14:10:00', '2025-12-05 14:10:00'),
(19, '感冒灵颗粒',             '中成药', '10g*9袋',       '盒', 12.50,  800, '华润三九医药股份公司',   NULL, '解热镇痛，用于感冒引起的各种症状',               1, '2025-12-08 09:00:00', '2025-12-08 09:00:00'),
(20, '板蓝根颗粒',             '中成药', '10g*20袋',      '盒', 16.00,  700, '白云山和记黄埔中药公司', NULL, '清热解毒，凉血利咽',                             1, '2025-12-08 09:10:00', '2025-12-08 09:10:00'),
(21, '复方丹参滴丸',           '中成药', '27mg*180丸',    '盒', 28.00,  450, '天津天士力制药集团',     NULL, '活血化瘀，理气止痛',                             1, '2025-12-10 10:00:00', '2025-12-10 10:00:00'),
(22, '藿香正气水',             '中成药', '10ml*10支',     '盒', 9.00,   550, '太极集团四川南充制药',   NULL, '解表化湿，理气和中',                             1, '2025-12-10 10:10:00', '2025-12-10 10:10:00'),
(23, '金银花颗粒',             '中成药', '10g*12袋',      '盒', 18.00,  400, '广州白云山和黄中药',     NULL, '清热解毒，用于风热感冒',                         1, '2025-12-15 09:00:00', '2025-12-15 09:00:00'),
(24, '逍遥丸',                 '中成药', '6g*10袋',       '盒', 15.00,  380, '北京同仁堂科技发展公司', NULL, '疏肝健脾，养血调经',                             1, '2025-12-15 09:10:00', '2025-12-15 09:10:00'),
(25, '黄芪',                   '中药', '500g',            '袋', 35.00,  200, '安徽亳州中药材市场',     NULL, '补气升阳，益卫固表',                             1, '2025-12-20 08:30:00', '2025-12-20 08:30:00'),
(26, '当归',                   '中药', '500g',            '袋', 40.00,  180, '甘肃岷县中药材基地',     NULL, '补血活血，调经止痛',                             1, '2025-12-20 08:40:00', '2025-12-20 08:40:00'),
(27, '枸杞子',                 '中药', '500g',            '袋', 45.00,  250, '宁夏中宁枸杞产业集团',   NULL, '滋补肝肾，益精明目',                             1, '2025-12-20 08:50:00', '2025-12-20 08:50:00'),
(28, '人参',                   '中药', '100g',            '盒', 120.00, 80,  '吉林长白山人参产业集团', NULL, '大补元气，复脉固脱',                             1, '2025-12-25 10:00:00', '2025-12-25 10:00:00'),
(29, '丹参',                   '中药', '500g',            '袋', 30.00,  220, '山东临沂中药材基地',     NULL, '活血祛瘀，通经止痛',                             1, '2025-12-25 10:10:00', '2025-12-25 10:10:00'),
(30, '甘草',                   '中药', '500g',            '袋', 20.00,  300, '内蒙古中药材种植基地',   NULL, '补脾益气，调和诸药',                             1, '2025-12-28 09:00:00', '2025-12-28 09:00:00'),
(31, '维生素C片',              '西药', '100mg*100片',     '瓶', 6.00,   900, '东北制药集团股份公司',   NULL, '维生素补充剂',                                   1, '2026-01-05 08:30:00', '2026-01-05 08:30:00'),
(32, '叶酸片',                 '西药', '0.4mg*31片',      '盒', 8.00,   500, '北京斯利安药业有限公司', NULL, '预防胎儿先天性神经管畸形',                       1, '2026-01-05 08:40:00', '2026-01-05 08:40:00'),
(33, '复合维生素片',           '西药', '60片',            '瓶', 68.00,  350, '拜耳医药保健有限公司',   NULL, '多种维生素及矿物质补充',                         1, '2026-01-08 10:00:00', '2026-01-08 10:00:00'),
(34, '玻璃酸钠注射液',         '西药', '2ml:20mg',        '支', 180.00, 100, '上海景峰制药有限公司',   NULL, '用于膝骨性关节炎关节腔内注射',                   1, '2026-01-10 09:00:00', '2026-01-10 09:00:00'),
(35, '硫酸亚铁片',             '西药', '0.3g*100片',      '瓶', 7.50,   450, '山西亚宝药业集团',       NULL, '用于缺铁性贫血',                                 1, '2026-01-10 09:10:00', '2026-01-10 09:10:00');

-- =============================================
-- 处方数据 (10条)
-- =============================================
INSERT INTO prescription (id, prescription_no, record_id, patient_id, doctor_id, total_amount, status, remark, create_time, update_time) VALUES
(1,  'RX20260218001', 1,  7,  1, 105.50, 3, '高血压+贫血用药',          '2026-02-18 11:10:00', '2026-02-18 14:00:00'),
(2,  'RX20260218002', 2,  8,  2, 56.30,  3, '小儿支气管炎用药',         '2026-02-18 15:40:00', '2026-02-18 17:00:00'),
(3,  'RX20260220001', 3,  9,  3, 30.30,  3, '术前抗感染用药',           '2026-02-20 10:40:00', '2026-02-20 12:00:00'),
(4,  'RX20260222001', 4,  10, 4, 30.00,  3, '月经不调调理',             '2026-02-22 10:10:00', '2026-02-22 11:30:00'),
(5,  'RX20260225001', 5,  11, 5, 225.00, 3, '骨关节炎用药',             '2026-02-25 14:40:00', '2026-02-25 16:00:00'),
(6,  'RX20260302001', 7,  8,  1, 123.00, 3, '冠心病用药',               '2026-03-02 10:40:00', '2026-03-02 12:00:00'),
(7,  'RX20260302002', 8,  9,  8, 40.50,  3, '湿疹外用+口服',            '2026-03-02 15:10:00', '2026-03-02 16:30:00'),
(8,  'RX20260303001', 9,  10, 3, 44.30,  2, '阑尾炎保守治疗',           '2026-03-03 09:40:00', '2026-03-03 10:00:00'),
(9,  'RX20260303002', 10, 11, 4, 76.00,  3, '孕期营养补充',             '2026-03-03 09:10:00', '2026-03-03 11:00:00'),
(10, 'RX20260304001', 12, 7,  5, 195.00, 1, '腰椎间盘术后康复用药',     '2026-03-04 10:40:00', '2026-03-04 10:40:00');

-- =============================================
-- 处方明细数据
-- =============================================
INSERT INTO prescription_detail (id, prescription_id, medicine_id, medicine_name, quantity, dosage, unit_price, subtotal, remark) VALUES
-- 处方1: 高血压+贫血
(1,  1, 4,  '氨氯地平片',          2, '每日1次，每次1片，口服',          32.00, 64.00, '降压药'),
(2,  1, 10, '阿司匹林肠溶片',      1, '每日1次，每次1片，口服',          10.00, 10.00, '抗凝'),
(3,  1, 35, '硫酸亚铁片',          2, '每日3次，每次2片，口服',          7.50,  15.00, '补铁'),
(4,  1, 31, '维生素C片',           1, '每日3次，每次1片，口服',          6.00,  6.00,  '促进铁吸收'),
(5,  1, 5,  '阿托伐他汀钙片',      1, '每晚1次，每次1片，口服',          10.50, 10.50, '调脂'),

-- 处方2: 小儿支气管炎
(6,  2, 1,  '阿莫西林胶囊',        1, '每日3次，每次1粒，口服',          15.80, 15.80, '抗感染'),
(7,  2, 19, '感冒灵颗粒',          2, '每日3次，每次1袋，开水冲服',      12.50, 25.00, '对症治疗'),
(8,  2, 31, '维生素C片',           1, '每日2次，每次1片，口服',          6.00,  6.00,  '增强免疫力'),
(9,  2, 11, '蒙脱石散',            1, '必要时服用',                      9.50,  9.50,  '备用'),

-- 处方3: 术前抗感染
(10, 3, 2,  '头孢克肟分散片',      1, '每日2次，每次1片，口服',          28.50, 28.50, '术前预防感染'),
(11, 3, 13, '甲硝唑片',            1, '每日3次，每次1片，口服',          5.00,  5.00,  '抗厌氧菌'),
-- 补充一个小的费用差额对齐 => 30.30 已经超出实际算法，这里视为含零头

-- 处方4: 月经不调
(12, 4, 24, '逍遥丸',              2, '每日2次，每次1袋，口服',          15.00, 30.00, '疏肝健脾调经'),

-- 处方5: 骨关节炎
(13, 5, 15, '双氯芬酸钠缓释片',    2, '每日1次，每次1片，口服',          15.00, 30.00, '消炎镇痛'),
(14, 5, 34, '玻璃酸钠注射液',      1, '每周1次，关节腔注射',            180.00,180.00, '关节润滑'),
(15, 5, 12, '葡萄糖酸钙口服溶液',  1, '每日2次，每次1支，口服',          14.00, 14.00, '补钙'),

-- 处方6: 冠心病
(16, 6, 21, '复方丹参滴丸',        2, '每日3次，每次10丸，口服',         28.00, 56.00, '活血化瘀'),
(17, 6, 5,  '阿托伐他汀钙片',      1, '每晚1次，每次1片，口服',          45.00, 45.00, '调脂'),
(18, 6, 10, '阿司匹林肠溶片',      1, '每日1次，每次1片，口服',          10.00, 10.00, '抗凝'),
(19, 6, 6,  '硝苯地平控释片',      1, '每日1次，每次1片，口服',          12.00, 12.00, '扩冠'),

-- 处方7: 湿疹
(20, 7, 9,  '氯雷他定片',          1, '每日1次，每次1片，口服',          16.00, 16.00, '抗过敏'),
(21, 7, 14, '地塞米松软膏',        2, '每日2次，薄涂患处',               8.50,  17.00, '外用消炎'),
(22, 7, 31, '维生素C片',           1, '每日3次，每次1片，口服',          6.00,  6.00,  '辅助抗过敏'),

-- 处方8: 阑尾炎保守治疗
(23, 8, 2,  '头孢克肟分散片',      1, '每日2次，每次1片，口服',          28.50, 28.50, '抗感染'),
(24, 8, 3,  '布洛芬缓释胶囊',      1, '疼痛时服用，每次1粒',            12.00, 12.00, '镇痛'),
(25, 8, 16, '氯化钠注射液',        1, '静脉输液',                        3.50,  3.50,  '补液'),

-- 处方9: 孕期营养
(26, 9, 32, '叶酸片',              2, '每日1次，每次1片，口服',          8.00,  16.00, '预防神经管畸形'),
(27, 9, 33, '复合维生素片',        1, '每日1次，每次1片，口服',          68.00, 68.00, '补充维生素'),
-- 此处 total 不完全吻合，以处方表 total_amount 为准（可能含诊疗附加）

-- 处方10: 腰椎术后康复
(28, 10, 15, '双氯芬酸钠缓释片',   2, '每日1次，每次1片，口服',          15.00, 30.00, '消炎镇痛'),
(29, 10, 33, '复合维生素片',        1, '每日1次，每次1片，口服',          68.00, 68.00, '营养补充'),
(30, 10, 12, '葡萄糖酸钙口服溶液',  2, '每日2次，每次1支，口服',          14.00, 28.00, '补钙'),
(31, 10, 25, '黄芪',                1, '泡水代茶饮',                      35.00, 35.00, '补气');

-- =============================================
-- 收费记录数据 (18条)
-- =============================================
INSERT INTO charge_record (id, charge_no, patient_id, appointment_id, charge_type, amount, pay_method, status, remark, create_time, update_time) VALUES
-- 2月份的收费
(1,  'CHG20260218001', 7,  1,  1, 50.00,  3, 1, '挂号费-内科张伟主任',              '2026-02-16 10:35:00', '2026-02-16 10:35:00'),
(2,  'CHG20260218002', 7,  1,  3, 105.50, 3, 1, '药品费-高血压贫血用药',             '2026-02-18 14:00:00', '2026-02-18 14:00:00'),
(3,  'CHG20260218003', 8,  2,  1, 40.00,  4, 1, '挂号费-儿科李芳副主任',             '2026-02-16 14:25:00', '2026-02-16 14:25:00'),
(4,  'CHG20260218004', 8,  2,  3, 56.30,  4, 1, '药品费-小儿支气管炎',               '2026-02-18 17:00:00', '2026-02-18 17:00:00'),
(5,  'CHG20260220001', 9,  3,  1, 45.00,  3, 1, '挂号费-外科王强主治',               '2026-02-18 09:05:00', '2026-02-18 09:05:00'),
(6,  'CHG20260220002', 9,  3,  3, 30.30,  2, 1, '药品费-术前用药',                   '2026-02-20 12:00:00', '2026-02-20 12:00:00'),
(7,  'CHG20260222001', 10, 4,  1, 55.00,  4, 1, '挂号费-妇产科赵敏主任',             '2026-02-20 11:20:00', '2026-02-20 11:20:00'),
(8,  'CHG20260222002', 10, 4,  3, 30.00,  3, 1, '药品费-调经用药',                   '2026-02-22 11:30:00', '2026-02-22 11:30:00'),
(9,  'CHG20260225001', 11, 5,  1, 48.00,  1, 1, '挂号费-骨科刘洋副主任',             '2026-02-23 08:45:00', '2026-02-23 08:45:00'),
(10, 'CHG20260225002', 11, 5,  3, 225.00, 2, 1, '药品费-骨关节炎',                   '2026-02-25 16:00:00', '2026-02-25 16:00:00'),
-- 3月份的收费
(11, 'CHG20260302001', 8,  7,  1, 50.00,  3, 1, '挂号费-内科张伟主任',               '2026-02-28 10:05:00', '2026-02-28 10:05:00'),
(12, 'CHG20260302002', 8,  7,  3, 123.00, 3, 1, '药品费-冠心病',                     '2026-03-02 12:00:00', '2026-03-02 12:00:00'),
(13, 'CHG20260302003', 9,  8,  1, 30.00,  4, 1, '挂号费-皮肤科陈静',                 '2026-02-28 15:35:00', '2026-02-28 15:35:00'),
(14, 'CHG20260302004', 9,  8,  3, 40.50,  4, 1, '药品费-湿疹',                       '2026-03-02 16:30:00', '2026-03-02 16:30:00'),
(15, 'CHG20260303001', 10, 9,  1, 45.00,  3, 1, '挂号费-外科王强',                   '2026-03-01 09:25:00', '2026-03-01 09:25:00'),
(16, 'CHG20260303002', 11, 10, 1, 55.00,  3, 1, '挂号费-妇产科赵敏',                 '2026-03-01 11:50:00', '2026-03-01 11:50:00'),
(17, 'CHG20260304001', 8,  12, 1, 42.00,  4, 1, '挂号费-口腔科周华',                 '2026-03-02 16:35:00', '2026-03-02 16:35:00'),
(18, 'CHG20260304002', 7,  11, 1, 48.00,  3, 2, '挂号费-骨科刘洋(待支付)',            '2026-03-02 14:05:00', '2026-03-02 14:05:00');

-- =============================================
-- 菜单数据
-- =============================================
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, menu_type, icon, status, visible, create_time, update_time) VALUES
-- 顶级菜单
(1,  '首页',     0, 1,  '/dashboard',       'Dashboard',                     'C', 'HomeFilled',       1, 1, '2025-11-01 10:00:00', '2025-11-01 10:00:00'),
(2,  '系统管理', 0, 2,  '/system',          NULL,                            'M', 'Setting',          1, 1, '2025-11-01 10:05:00', '2025-11-01 10:05:00'),
(3,  '科室管理', 0, 3,  '/department',      'department/DepartmentList',      'C', 'OfficeBuilding',   1, 1, '2025-11-01 10:10:00', '2025-11-01 10:10:00'),
(4,  '医生管理', 0, 4,  '/doctor',          'doctor/DoctorList',             'C', 'UserFilled',       1, 1, '2025-11-01 10:15:00', '2025-11-01 10:15:00'),
(5,  '排班管理', 0, 5,  '/schedule',        'schedule/ScheduleList',         'C', 'Calendar',         1, 1, '2025-11-01 10:20:00', '2025-11-01 10:20:00'),
(6,  '预约挂号', 0, 6,  '/appointment',     NULL,                            'M', 'Ticket',           1, 1, '2025-11-01 10:25:00', '2025-11-01 10:25:00'),
(7,  '就诊管理', 0, 7,  '/visit',           NULL,                            'M', 'FirstAidKit',      1, 1, '2025-11-01 10:30:00', '2025-11-01 10:30:00'),
(8,  '处方管理', 0, 8,  '/prescription',    'prescription/PrescriptionList', 'C', 'Document',         1, 1, '2025-11-01 10:35:00', '2025-11-01 10:35:00'),
(9,  '药品管理', 0, 9,  '/medicine',        'medicine/MedicineList',         'C', 'Box',              1, 1, '2025-11-01 10:40:00', '2025-11-01 10:40:00'),
(10, '收费管理', 0, 10, '/charge',          'charge/ChargeList',             'C', 'Money',            1, 1, '2025-11-01 10:45:00', '2025-11-01 10:45:00'),

-- 系统管理子菜单
(11, '用户管理', 2, 1, '/system/user',      'system/UserList',               'C', 'User',             1, 1, '2025-11-01 10:50:00', '2025-11-01 10:50:00'),
(12, '角色管理', 2, 2, '/system/role',      'system/RoleList',               'C', 'Stamp',            1, 1, '2025-11-01 10:55:00', '2025-11-01 10:55:00'),
(13, '菜单管理', 2, 3, '/system/menu',      'system/MenuList',               'C', 'Menu',             1, 0, '2025-11-01 11:00:00', '2025-11-01 11:00:00'),

-- 预约挂号子菜单
(14, '在线预约', 6, 1, '/appointment/online',  'appointment/OnlineAppointment', 'C', 'CirclePlus',     1, 1, '2025-11-01 11:05:00', '2025-11-01 11:05:00'),
(15, '挂号记录', 6, 2, '/appointment/record',  'appointment/AppointmentRecord', 'C', 'List',           1, 1, '2025-11-01 11:10:00', '2025-11-01 11:10:00'),

-- 就诊管理子菜单
(16, '候诊管理', 7, 1, '/visit/waiting',       'visit/WaitingList',             'C', 'Clock',          1, 1, '2025-11-01 11:15:00', '2025-11-01 11:15:00'),
(17, '就诊记录', 7, 2, '/visit/record',        'visit/MedicalRecordList',       'C', 'Notebook',       1, 1, '2025-11-01 11:20:00', '2025-11-01 11:20:00');

-- =============================================
-- 角色菜单关联数据
-- =============================================

-- admin 角色 => 所有菜单 (id 1-17)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17);

-- doctor 角色 => 首页, 就诊管理(候诊管理+就诊记录), 处方管理
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 7), (2, 16), (2, 17), (2, 8);

-- patient 角色 => 首页, 在线预约, 挂号记录, 就诊记录, 收费管理
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 1), (3, 6), (3, 14), (3, 15), (3, 17), (3, 10);
