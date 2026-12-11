CREATE TABLE IF NOT EXISTS Shipyard (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    location VARCHAR(100),
    hq_name VARCHAR(100),
    founded_date DATE
    );

CREATE TABLE IF NOT EXISTS Part (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    spec VARCHAR(100),
    unit VARCHAR(20),
    carbon_factor FLOAT -- kgCO2e 단위
    );

CREATE TABLE IF NOT EXISTS Supplier (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    country VARCHAR(50),
    manager_name VARCHAR(50),
    contact VARCHAR(50),
    esg_grade VARCHAR(10) -- 'A', 'B', 'C', 'D'
    );

CREATE TABLE IF NOT EXISTS Warehouse (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100),
    location VARCHAR(100),
    temp_control BOOLEAN DEFAULT FALSE
    );

CREATE TABLE IF NOT EXISTS TransportMode (
    id SERIAL PRIMARY KEY,
    method_name VARCHAR(50), -- 'Truck', 'Ship', 'Train'
    emission_factor FLOAT -- kgCO2e/km
    );

CREATE TABLE IF NOT EXISTS ShipProject (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    ship_type VARCHAR(50),
    contract_date DATE,
    delivery_due_date DATE,
    status VARCHAR(50),
    shipyard_id INT REFERENCES Shipyard(id)
    );

CREATE TABLE IF NOT EXISTS "User" (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50),
    email VARCHAR(100) UNIQUE,
    affiliation_type VARCHAR(50),
    role VARCHAR(20),
    shipyard_id INT REFERENCES Shipyard(id),
    supplier_id INT REFERENCES Supplier(id)
    );

CREATE TABLE IF NOT EXISTS PartSupplierInfo (
    part_id INT REFERENCES Part(id),
    supplier_id INT REFERENCES Supplier(id),
    unit_price INT,
    lead_time INT,
    min_order_qty INT,
    PRIMARY KEY (part_id, supplier_id)
    );

CREATE TABLE IF NOT EXISTS Inventory (
    warehouse_id INT REFERENCES Warehouse(id),
    part_id INT REFERENCES Part(id),
    quantity INT DEFAULT 0,
    PRIMARY KEY (warehouse_id, part_id)
    );

CREATE TABLE IF NOT EXISTS PurchaseOrder (
    id SERIAL PRIMARY KEY,
    order_date DATE DEFAULT CURRENT_DATE,
    status VARCHAR(20), -- '요청', '발주완료', '취소'
    engineer_name VARCHAR(50),
    project_id INT REFERENCES ShipProject(id),
    supplier_id INT REFERENCES Supplier(id)
    );

CREATE TABLE IF NOT EXISTS PurchaseOrderLine (
    id SERIAL PRIMARY KEY,
    po_id INT REFERENCES PurchaseOrder(id) ON DELETE CASCADE,
    part_id INT REFERENCES Part(id),
    quantity INT NOT NULL,
    unit_price_at_order INT,
    due_date DATE
    );

CREATE TABLE IF NOT EXISTS Delivery (
    id SERIAL PRIMARY KEY,
    arrival_date DATE DEFAULT CURRENT_DATE,
    transport_mode_id INT REFERENCES TransportMode(id),
    distance_km FLOAT,
    status VARCHAR(20) -- '정상', '지연'
    );

CREATE TABLE IF NOT EXISTS DeliveryLine (
    delivery_id INT REFERENCES Delivery(id) ON DELETE CASCADE,
    po_line_id INT REFERENCES PurchaseOrderLine(id),
    quantity INT NOT NULL,
    inspection_result VARCHAR(50),
    PRIMARY KEY (delivery_id, po_line_id)
    );

CREATE TABLE IF NOT EXISTS CarbonEmissionRecord (
    id SERIAL PRIMARY KEY,
    delivery_id INT REFERENCES Delivery(id),
    project_id INT REFERENCES ShipProject(id),
    emission_type VARCHAR(50), -- '운송', '보관'
    co2_amount FLOAT,
    calc_standard VARCHAR(50),
    record_date DATE DEFAULT CURRENT_DATE,
    CONSTRAINT check_reference_exists CHECK (delivery_id IS NOT NULL OR project_id IS NOT NULL)
    );

-- 이름으로 검색하기 위해 Unique 조건 추가
ALTER TABLE ShipProject ADD CONSTRAINT uk_project_name UNIQUE (name);
ALTER TABLE Supplier ADD CONSTRAINT uk_supplier_name UNIQUE (name);
ALTER TABLE Warehouse ADD CONSTRAINT uk_warehouse_name UNIQUE (name);
ALTER TABLE Part ADD CONSTRAINT uk_part_name UNIQUE (name);


TRUNCATE TABLE CarbonEmissionRecord, DeliveryLine, Delivery, PurchaseOrderLine, PurchaseOrder, Inventory, PartSupplierInfo, "User", ShipProject, Warehouse, Supplier, Part, TransportMode, Shipyard RESTART IDENTITY CASCADE;

-- [2. 조선소] : 부산(1번) vs 울산(2번) 명확한 구분
INSERT INTO Shipyard (name, location, hq_name, founded_date) VALUES
                                                                 ('부산중공업', '부산', '서울 본사', '1990-05-20'),
                                                                 ('울산조선해양', '울산', '울산 본부', '1985-11-15');

-- [3. 운송 수단]
INSERT INTO TransportMode (method_name, emission_factor) VALUES
                                                             ('트럭', 0.5), ('선박', 0.2), ('철도', 0.1), ('항공', 2.5);

-- [4. 부품] : 고가/저가, 대형/소형 다양화
INSERT INTO Part (name, spec, unit, carbon_factor) VALUES
                                                       ('고강도 강판', '10m x 2m', '톤', 1.5),      -- ID: 1 (기본 자재)
                                                       ('메인 엔진 V12', 'V12 터보', '개', 500.0),    -- ID: 2 (핵심 부품)
                                                       ('프로펠러', '5-blade형', '개', 120.0),       -- ID: 3 (중형 부품)
                                                       ('스마트 네비게이션', 'Digital v2.0', '세트', 50.0), -- ID: 4 (전자 장비)
                                                       ('소형 볼트/너트', 'M10 Standard', '박스', 0.1); -- ID: 5 (소모품)

-- [5. 공급업체] : 국내/해외, 우수/불량 등급 구분
INSERT INTO Supplier (name, country, manager_name, contact, esg_grade) VALUES
                                                                           ('포스코 스틸', '대한민국', '김철수', '000-0000-0000', 'A'),    -- ID: 1 (신뢰)
                                                                           ('글로벌 엔진', '독일', '한스', '+49-1234', 'B'),            -- ID: 2 (해외)
                                                                           ('저가형 부품사', '중국', '왕서방', '+86-9876', 'D'),         -- ID: 3 (리스크)
                                                                           ('퓨처 일렉트릭', '미국', '제임스', '+1-5555', 'A');          -- ID: 4 (신규)

-- [6. 창고]
INSERT INTO Warehouse (name, location, temp_control) VALUES
                                                         ('부산항 1부두 창고', '부산', false),  -- ID: 1 (일반)
                                                         ('부산 정밀재 창고', '부산', true),    -- ID: 2 (냉방)
                                                         ('울산 야적장', '울산', false);        -- ID: 3 (대형)

-- [7. 사용자] : 역할 및 소속별 시나리오 테스트용
INSERT INTO "User" (name, email, affiliation_type, role, shipyard_id, supplier_id) VALUES
                                                                                       -- 관리자 (모두 접근 가능해야 함)
                                                                                       ('총괄관리자', 'demo1@example.com', '조선소', 'Admin', 1, NULL),

                                                                                       -- 부산 조선소 직원 (부산 프로젝트만 보여야 함)
                                                                                       ('부산엔지니어', 'demo2@example.com', '조선소', 'Engineer', 1, NULL),
                                                                                       ('부산관리자', 'demo3@example.com', '조선소', 'Manager', 1, NULL),

                                                                                       -- 울산 조선소 직원 (울산 프로젝트만 보여야 함)
                                                                                       ('울산엔지니어', 'demo7@example.com', '조선소', 'Engineer', 2, NULL),

                                                                                       -- 공급사 직원 (자기 회사 발주만 보여야 함)
                                                                                       ('포스코담당', 'demo6@example.com', '공급사', 'Manager', NULL, 1),
                                                                                       ('독일엔진담당', 'demo5@example.com', '공급사', 'Manager', NULL, 2);

-- [8. 계약 정보 (PartSupplierInfo)] : 유효성 검사 테스트용 (MOQ, 취급여부)
INSERT INTO PartSupplierInfo (part_id, supplier_id, unit_price, lead_time, min_order_qty) VALUES
                                                                                              (1, 1, 1000000, 7, 10),   -- 포스코: 강판 (최소 10개 주문 필요)
                                                                                              (5, 1, 50000, 3, 100),    -- 포스코: 볼트 (최소 100박스)
                                                                                              (2, 2, 50000000, 30, 1),  -- 독일: 엔진 (1개도 가능, 비쌈)
                                                                                              (3, 3, 500000, 14, 5),    -- 중국: 프로펠러 (최소 5개)
                                                                                              (4, 4, 3000000, 10, 2);   -- 미국: 네비게이션

-- [9. 프로젝트] : 조선소별 프로젝트 분리
INSERT INTO ShipProject (name, ship_type, contract_date, delivery_due_date, status, shipyard_id) VALUES
                                                                                                     -- 부산중공업 프로젝트 (ID: 1, 3)
                                                                                                     ('알파 테스트 (부산)', 'LNG 운반선', '2023-01-01', '2025-12-31', '건조 중', 1),
                                                                                                     ('감마 친환경 (부산)', '전기 추진선', '2024-01-01', '2026-06-30', '설계 단계', 1),

                                                                                                     -- 울산조선해양 프로젝트 (ID: 2, 4)
                                                                                                     ('베타 테스트 (울산)', '컨테이너선', '2023-06-01', '2026-06-30', '블록 조립', 2),
                                                                                                     ('델타 구축함 (울산)', '군함', '2023-09-01', '2027-01-01', '발주 진행', 2);

-- [10. 초기 재고]
INSERT INTO Inventory (warehouse_id, part_id, quantity) VALUES
                                                            (1, 1, 500), -- 부산항 창고: 강판 500개
                                                            (1, 5, 1000),-- 부산항 창고: 볼트 1000개
                                                            (2, 4, 10),  -- 부산 정밀 창고: 네비게이션 10개
                                                            (3, 1, 200); -- 울산 야적장: 강판 200개

-- [11. 트랜잭션 데이터] : 다양한 시나리오 (정상, 지연, 취소 등)

-- 시나리오 A: 부산 조선소 - 정상 납품 완료 (포스코 강판)
INSERT INTO PurchaseOrder (order_date, status, engineer_name, project_id, supplier_id) VALUES
    ('2023-02-01', '발주완료', '부산엔지니어', 1, 1); -- PO ID: 1

INSERT INTO PurchaseOrderLine (po_id, part_id, quantity, unit_price_at_order, due_date) VALUES
    (1, 1, 100, 1000000, '2023-02-15'); -- 100개 주문

INSERT INTO Delivery (arrival_date, transport_mode_id, distance_km, status) VALUES
    ('2023-02-14', 1, 50.5, '정상'); -- Delivery ID: 1 (하루 일찍 도착)

INSERT INTO DeliveryLine (delivery_id, po_line_id, quantity, inspection_result) VALUES
    (1, 1, 100, '합격');

INSERT INTO CarbonEmissionRecord (delivery_id, emission_type, co2_amount, calc_standard, record_date) VALUES
    (1, '운송', 25.25, '트럭 50km', '2023-02-14');


-- 시나리오 B: 부산 조선소 - 부분 납품 및 지연 (중국 프로펠러)
INSERT INTO PurchaseOrder (order_date, status, engineer_name, project_id, supplier_id) VALUES
    ('2023-03-01', '발주완료', '부산엔지니어', 1, 3); -- PO ID: 2

INSERT INTO PurchaseOrderLine (po_id, part_id, quantity, unit_price_at_order, due_date) VALUES
    (2, 3, 20, 500000, '2023-03-10'); -- 20개 주문

-- 1차 납품 (10개만 옴, 제때 도착)
INSERT INTO Delivery (arrival_date, transport_mode_id, distance_km, status) VALUES
    ('2023-03-10', 2, 800.0, '부분입고'); -- Delivery ID: 2
INSERT INTO DeliveryLine (delivery_id, po_line_id, quantity, inspection_result) VALUES
    (2, 2, 10, '합격');
INSERT INTO CarbonEmissionRecord (delivery_id, emission_type, co2_amount, calc_standard, record_date) VALUES
    (2, '운송', 160.0, '선박 800km', '2023-03-10');

-- 2차 납품 (나머지 10개, 지연 도착)
INSERT INTO Delivery (arrival_date, transport_mode_id, distance_km, status) VALUES
    ('2023-03-20', 2, 800.0, '지연'); -- Delivery ID: 3 (10일 지연)
INSERT INTO DeliveryLine (delivery_id, po_line_id, quantity, inspection_result) VALUES
    (3, 2, 10, '양호');


-- 시나리오 C: 울산 조선소 - 고가 장비 발주 (독일 엔진)
INSERT INTO PurchaseOrder (order_date, status, engineer_name, project_id, supplier_id) VALUES
    ('2023-06-15', '요청', '울산엔지니어', 2, 2); -- PO ID: 3 (아직 납품 안됨)

INSERT INTO PurchaseOrderLine (po_id, part_id, quantity, unit_price_at_order, due_date) VALUES
    (3, 2, 2, 50000000, '2023-08-01'); -- 엔진 2개

-- 시나리오 D: 탄소 배출량 (보관 중 발생)
INSERT INTO CarbonEmissionRecord (project_id, emission_type, co2_amount, calc_standard, record_date) VALUES
                                                                                                         (1, '보관', 120.5, '창고 냉방', '2023-04-01'),
                                                                                                         (2, '보관', 80.0, '야적장 장비', '2023-04-01');

-- ============================================================
-- [추가 데이터셋] : 볼륨 테스트 및 미사용 프로젝트 활성화
-- ============================================================

-- 1. [페이징/최근 내역 테스트] 포스코 스틸(ID:1)에 발주 폭탄 투하 (ID 10~19)
-- 목적: 상세 화면에서 '최근 N개' 로직이 잘 잘리는지, 스크롤이 생기는지 확인

INSERT INTO PurchaseOrder (id, order_date, status, engineer_name, project_id, supplier_id) VALUES
                                                                                               (10, '2023-01-05', '발주완료', '부산엔지니어', 1, 1),
                                                                                               (11, '2023-02-10', '발주완료', '부산엔지니어', 1, 1),
                                                                                               (12, '2023-03-15', '발주완료', '부산엔지니어', 1, 1),
                                                                                               (13, '2023-04-20', '발주완료', '부산엔지니어', 1, 1),
                                                                                               (14, '2023-05-25', '발주완료', '부산엔지니어', 1, 1),
                                                                                               (15, '2023-06-30', '발주완료', '부산엔지니어', 1, 1), -- 지연 시킬 예정
                                                                                               (16, '2023-07-05', '발주완료', '부산엔지니어', 1, 1), -- 부분 납품 예정
                                                                                               (17, '2023-08-10', '요청',    '부산엔지니어', 1, 1), -- 아직 승인 안됨
                                                                                               (18, '2023-09-15', '취소',    '부산엔지니어', 1, 1), -- 취소된 건
                                                                                               (19, '2023-10-01', '발주완료', '부산엔지니어', 1, 1); -- 가장 최근

-- 발주 품목 매핑 (강판 대량 구매)
INSERT INTO PurchaseOrderLine (po_id, part_id, quantity, unit_price_at_order, due_date) VALUES
                                                                                            (10, 1, 100, 1000000, '2023-01-20'),
                                                                                            (11, 1, 120, 1000000, '2023-02-25'),
                                                                                            (12, 1, 150, 950000,  '2023-03-30'), -- 단가 할인
                                                                                            (13, 1, 100, 1000000, '2023-05-05'),
                                                                                            (14, 1, 100, 1000000, '2023-06-10'),
                                                                                            (15, 1, 200, 1000000, '2023-07-15'),
                                                                                            (16, 1, 300, 900000,  '2023-07-20'),
                                                                                            (17, 5, 500, 50000,   '2023-08-25'), -- 볼트 주문
                                                                                            (18, 1, 50,  1100000, '2023-09-30'),
                                                                                            (19, 1, 100, 1000000, '2023-10-15');

-- 납품 기록 (일부는 정상, 일부는 지연)
INSERT INTO Delivery (id, arrival_date, transport_mode_id, distance_km, status) VALUES
                                                                                    (10, '2023-01-19', 1, 50.0, '정상'), -- ID 10번 주문용 (빠름)
                                                                                    (11, '2023-02-25', 1, 50.0, '정상'), -- ID 11번 주문용 (딱 맞춤)
                                                                                    (12, '2023-04-05', 1, 50.0, '지연'), -- ID 12번 주문용 (늦음!)
                                                                                    (13, '2023-05-05', 1, 50.0, '정상'),
                                                                                    (14, '2023-06-10', 1, 50.0, '정상'),
                                                                                    (15, '2023-07-20', 1, 50.0, '지연'), -- ID 15번 주문용 (5일 지연)
                                                                                    (16, '2023-07-20', 1, 50.0, '부분입고'); -- ID 16번 주문용 (300개 중 150개만 옴)

-- 납품 상세 매핑
INSERT INTO DeliveryLine (delivery_id, po_line_id, quantity, inspection_result) VALUES
                                                                                    (10, (SELECT id FROM PurchaseOrderLine WHERE po_id=10), 100, '양호'),
                                                                                    (11, (SELECT id FROM PurchaseOrderLine WHERE po_id=11), 120, '양호'),
                                                                                    (12, (SELECT id FROM PurchaseOrderLine WHERE po_id=12), 150, '녹 발생(경미)'), -- 품질 이슈
                                                                                    (13, (SELECT id FROM PurchaseOrderLine WHERE po_id=13), 100, '양호'),
                                                                                    (14, (SELECT id FROM PurchaseOrderLine WHERE po_id=14), 100, '양호'),
                                                                                    (15, (SELECT id FROM PurchaseOrderLine WHERE po_id=15), 200, '양호'),
                                                                                    (16, (SELECT id FROM PurchaseOrderLine WHERE po_id=16), 150, '양호'); -- 부분 납품


-- 2. [프로젝트 활성화] 베타(ID:2, 울산), 감마(ID:3, 부산), 델타(ID:4, 울산) 채우기
-- 목적: 대시보드 및 프로젝트 검색 시 텅 빈 화면 방지

-- [베타 프로젝트 - 울산] : 글로벌 엔진(ID:2)에서 대형 엔진 수입
INSERT INTO PurchaseOrder (id, order_date, status, engineer_name, project_id, supplier_id) VALUES
                                                                                               (20, '2023-06-01', '발주완료', '울산엔지니어', 2, 2), -- 독일 엔진
                                                                                               (21, '2023-06-15', '발주완료', '울산엔지니어', 2, 4); -- 미국 전자장비

INSERT INTO PurchaseOrderLine (po_id, part_id, quantity, unit_price_at_order, due_date) VALUES
                                                                                            (20, 2, 4, 50000000, '2023-08-01'), -- 엔진 4개 (2억원)
                                                                                            (21, 4, 10, 3000000, '2023-08-10'); -- 네비게이션 10개

INSERT INTO Delivery (id, arrival_date, transport_mode_id, distance_km, status) VALUES
                                                                                    (20, '2023-07-30', 2, 8000.0, '정상'), -- 독일에서 배타고 옴 (탄소 배출 많음)
                                                                                    (21, '2023-08-15', 4, 10000.0, '지연'); -- 미국에서 비행기타고 옴 (탄소 폭탄 + 지연)

INSERT INTO DeliveryLine (delivery_id, po_line_id, quantity, inspection_result) VALUES
                                                                                    (20, (SELECT id FROM PurchaseOrderLine WHERE po_id=20), 4, '양호'),
                                                                                    (21, (SELECT id FROM PurchaseOrderLine WHERE po_id=21), 10, '파손 흔적');

INSERT INTO CarbonEmissionRecord (delivery_id, emission_type, co2_amount, calc_standard, record_date) VALUES
                                                                                                          (20, '운송', 5000.5, '선박 8000km', '2023-07-30'),
                                                                                                          (21, '운송', 12000.0, '항공 10000km', '2023-08-15'); -- 비행기가 탄소 배출 심함


-- [감마 프로젝트 - 부산] : 친환경 선박, 아직 초기 단계
INSERT INTO PurchaseOrder (id, order_date, status, engineer_name, project_id, supplier_id) VALUES
                                                                                               (30, '2024-01-10', '요청', '부산엔지니어', 3, 1), -- 포스코 강판 요청만 해둠
                                                                                               (31, '2024-01-15', '발주완료', '부산엔지니어', 3, 4); -- 퓨처 일렉트릭(미국)

INSERT INTO PurchaseOrderLine (po_id, part_id, quantity, unit_price_at_order, due_date) VALUES
                                                                                            (30, 1, 500, 1000000, '2024-03-01'),
                                                                                            (31, 4, 5, 3000000, '2024-02-20');

-- 감마는 아직 납품된게 하나도 없음 (Delivery 데이터 없음)


-- [델타 프로젝트 - 울산] : 군함 건조, 보안 중요
INSERT INTO PurchaseOrder (id, order_date, status, engineer_name, project_id, supplier_id) VALUES
    (40, '2023-11-01', '발주완료', '울산엔지니어', 4, 1);

INSERT INTO PurchaseOrderLine (po_id, part_id, quantity, unit_price_at_order, due_date) VALUES
    (40, 1, 50, 1200000, '2023-11-15'); -- 특수 강판이라 비쌈

INSERT INTO Delivery (id, arrival_date, transport_mode_id, distance_km, status) VALUES
    (40, '2023-11-14', 1, 100.0, '정상');

INSERT INTO DeliveryLine (delivery_id, po_line_id, quantity, inspection_result) VALUES
    (40, (SELECT id FROM PurchaseOrderLine WHERE po_id=40), 50, '정밀검사 합격');

INSERT INTO ShipProject (id, name, ship_type, contract_date, delivery_due_date, status, shipyard_id) VALUES
    (999, '시연용 친환경 선박', 'LNG선', '2025-01-01', '2027-12-31', '설계', 1);

INSERT INTO "User" (name, email, affiliation_type, role, shipyard_id, supplier_id) VALUES
    ('김환경', 'demo4@example.com', 'External', 'Verifier', NULL, NULL);

-- 3. [시퀀스 동기화]
-- ID를 강제로 10, 20, 30 등으로 넣었으므로, 다음 INSERT시 충돌나지 않게 시퀀스를 점프시킴
SELECT setval(pg_get_serial_sequence('PurchaseOrder', 'id'), 100);
SELECT setval(pg_get_serial_sequence('Delivery', 'id'), 100);