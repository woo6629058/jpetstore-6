--
--    Copyright 2010-2026 the original author or authors.
--
--    Licensed under the Apache License, Version 2.0 (the "License");
--    you may not use this file except in compliance with the License.
--    You may obtain a copy of the License at
--
--       https://www.apache.org/licenses/LICENSE-2.0
--
--    Unless required by applicable law or agreed to in writing, software
--    distributed under the License is distributed on an "AS IS" BASIS,
--    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
--    See the License for the specific language governing permissions and
--    limitations under the License.
--

-- MySQL용 스크립트입니다. 앱 시작 시 실행되며, 이미 있는 테이블은 건너뜁니다. 단위 테스트용 HSQLDB 스크립트(../jpetstore-hsqldb-schema.sql)와 내용을 함께 맞춥니다.
SET NAMES utf8mb4;

create table if not exists supplier (
    suppid int not null,
    name varchar(80) null,
    status varchar(2) not null,
    addr1 varchar(80) null,
    addr2 varchar(80) null,
    city varchar(80) null,
    state varchar(80) null,
    zip varchar(5) null,
    phone varchar(80) null,
    constraint pk_supplier primary key (suppid)
);

create table if not exists signon (
    username varchar(25) not null,
    password varchar(25)  not null,
    constraint pk_signon primary key (username)
);

create table if not exists account (
    userid varchar(80) not null,
    email varchar(80) not null,
    firstname varchar(80) not null,
    lastname varchar(80) not null,
    status varchar(2)  null,
    addr1 varchar(80) not null,
    addr2 varchar(40) null,
    city varchar(80) not  null,
    state varchar(80) not null,
    zip varchar(20) not null,
    country varchar(20) not null,
    phone varchar(80) not null,
    constraint pk_account primary key (userid)
);

create table if not exists profile (
    userid varchar(80) not null,
    langpref varchar(80) not null,
    favcategory varchar(30),
    mylistopt int,
    banneropt int,
    constraint pk_profile primary key (userid)
);

create table if not exists bannerdata (
    favcategory varchar(80) not null,
    bannername varchar(255)  null,
    constraint pk_bannerdata primary key (favcategory)
);

create table if not exists orders (
      orderid int not null,
      userid varchar(80) not null,
      orderdate date not null,
      shipaddr1 varchar(80) not null,
      shipaddr2 varchar(80) null,
      shipcity varchar(80) not null,
      shipstate varchar(80) not null,
      shipzip varchar(20) not null,
      shipcountry varchar(20) not null,
      billaddr1 varchar(80) not null,
      billaddr2 varchar(80)  null,
      billcity varchar(80) not null,
      billstate varchar(80) not null,
      billzip varchar(20) not null,
      billcountry varchar(20) not null,
      courier varchar(80) not null,
      totalprice decimal(10,2) not null,
      billtofirstname varchar(80) not null,
      billtolastname varchar(80) not null,
      shiptofirstname varchar(80) not null,
      shiptolastname varchar(80) not null,
      creditcard varchar(80) not null,
      exprdate varchar(7) not null,
      cardtype varchar(80) not null,
      locale varchar(80) not null,
      constraint pk_orders primary key (orderid)
);

create table if not exists orderstatus (
      orderid int not null,
      linenum int not null,
      timestamp date not null,
      status varchar(2) not null,
      constraint pk_orderstatus primary key (orderid, linenum)
);

create table if not exists lineitem (
      orderid int not null,
      linenum int not null,
      itemid varchar(10) not null,
      quantity int not null,
      unitprice decimal(10,2) not null,
      constraint pk_lineitem primary key (orderid, linenum)
);

create table if not exists category (
	catid varchar(10) not null,
	name varchar(80) null,
	descn varchar(255) null,
	constraint pk_category primary key (catid)
);

create table if not exists product (
    productid varchar(10) not null,
    category varchar(10) not null,
    name varchar(80) null,
    descn varchar(255) null,
    index productCat (category),
    index productName (name),
    constraint pk_product primary key (productid),
        constraint fk_product_1 foreign key (category)
        references category (catid)
);

create table if not exists item (
    itemid varchar(10) not null,
    productid varchar(10) not null,
    listprice decimal(10,2) null,
    unitcost decimal(10,2) null,
    supplier int null,
    status varchar(2) null,
    attr1 varchar(80) null,
    attr2 varchar(80) null,
    attr3 varchar(80) null,
    attr4 varchar(80) null,
    attr5 varchar(80) null,
    index itemProd (productid),
    constraint pk_item primary key (itemid),
        constraint fk_item_1 foreign key (productid)
        references product (productid),
        constraint fk_item_2 foreign key (supplier)
        references supplier (suppid)
);

create table if not exists inventory (
    itemid varchar(10) not null,
    qty int not null,
    constraint pk_inventory primary key (itemid)
);

create table if not exists sequence
(
    name               varchar(30)  not null,
    nextid             int          not null,
    constraint pk_sequence primary key (name)
);

-- Pet License AI

create table if not exists pet_knowledge (
    knowledge_id bigint not null auto_increment,
    productid varchar(10) not null,
    area varchar(20) not null,
    title varchar(200) not null,
    content text not null,
    importance varchar(10) not null,
    difficulty varchar(10) not null,
    key_concepts text null,
    source varchar(500) null,
    verified boolean not null default false,
    constraint pk_pet_knowledge primary key (knowledge_id),
    constraint fk_pet_knowledge_1 foreign key (productid) references product (productid)
);

create table if not exists pet_question (
    question_id bigint not null auto_increment,
    productid varchar(10) not null,
    knowledge_id bigint not null,
    area varchar(20) not null,
    type varchar(20) not null,
    difficulty varchar(10) not null,
    points int not null,
    question text not null,
    options text null,
    answer text not null,
    key_concepts text null,
    explanation text null,
    status varchar(20) not null default 'DRAFT',
    source_type varchar(10) not null,
    created_at datetime not null,
    reviewed_by varchar(80) null,
    reviewed_at datetime null,
    published_at datetime null,
    reject_reason varchar(500) null,
    index pet_question_product_status (productid, status),
    constraint pk_pet_question primary key (question_id),
    constraint fk_pet_question_1 foreign key (productid) references product (productid),
    constraint fk_pet_question_2 foreign key (knowledge_id) references pet_knowledge (knowledge_id),
    constraint fk_pet_question_3 foreign key (reviewed_by) references account (userid)
);

create table if not exists pet_study_log (
    userid varchar(80) not null,
    productid varchar(10) not null,
    completed_at datetime not null,
    constraint pk_pet_study_log primary key (userid, productid),
    constraint fk_pet_study_log_1 foreign key (userid) references account (userid),
    constraint fk_pet_study_log_2 foreign key (productid) references product (productid)
);

create table if not exists pet_exam (
    exam_id bigint not null auto_increment,
    userid varchar(80) not null,
    productid varchar(10) not null,
    status varchar(20) not null,
    total_score int null,
    pass_score int not null,
    result varchar(10) null,
    started_at datetime not null,
    submitted_at datetime null,
    retry_available_at datetime null,
    index pet_exam_user_product (userid, productid),
    constraint pk_pet_exam primary key (exam_id),
    constraint fk_pet_exam_1 foreign key (userid) references account (userid),
    constraint fk_pet_exam_2 foreign key (productid) references product (productid)
);

create table if not exists pet_exam_question (
    exam_question_id bigint not null auto_increment,
    exam_id bigint not null,
    question_id bigint not null,
    seq int not null,
    knowledge_id bigint not null,
    area varchar(20) not null,
    type varchar(20) not null,
    question text not null,
    options text null,
    answer text not null,
    key_concepts text null,
    explanation text null,
    difficulty varchar(10) not null,
    points int not null,
    constraint pk_pet_exam_question primary key (exam_question_id),
    constraint uk_pet_exam_question_1 unique (exam_id, seq),
    constraint fk_pet_exam_question_1 foreign key (exam_id) references pet_exam (exam_id),
    constraint fk_pet_exam_question_2 foreign key (question_id) references pet_question (question_id)
);

create table if not exists pet_answer (
    exam_question_id bigint not null,
    user_answer text null,
    correct boolean null,
    score int null,
    included_concepts text null,
    missing_concepts text null,
    feedback text null,
    off_topic boolean not null default false,
    constraint pk_pet_answer primary key (exam_question_id),
    constraint fk_pet_answer_1 foreign key (exam_question_id) references pet_exam_question (exam_question_id)
);

create table if not exists pet_certificate (
    cert_id bigint not null auto_increment,
    cert_no varchar(20) not null,
    exam_id bigint not null,
    userid varchar(80) not null,
    productid varchar(10) not null,
    score int not null,
    issued_at datetime not null,
    constraint pk_pet_certificate primary key (cert_id),
    constraint uk_pet_certificate_1 unique (cert_no),
    constraint uk_pet_certificate_2 unique (exam_id),
    constraint fk_pet_certificate_1 foreign key (exam_id) references pet_exam (exam_id),
    constraint fk_pet_certificate_2 foreign key (userid) references account (userid),
    constraint fk_pet_certificate_3 foreign key (productid) references product (productid)
);

create table if not exists pet_exam_policy (
    productid varchar(10) not null,
    risk_level varchar(20) not null,
    pass_score int not null,
    area_weights varchar(200) null,
    constraint pk_pet_exam_policy primary key (productid),
    constraint fk_pet_exam_policy_1 foreign key (productid) references product (productid)
);

create table if not exists pet_admin (
    userid varchar(80) not null,
    created_at datetime not null,
    constraint pk_pet_admin primary key (userid),
    constraint fk_pet_admin_1 foreign key (userid) references account (userid)
);
