-- Table: schm_sp.login_details

-- DROP TABLE IF EXISTS schm_sp.login_details;

CREATE TABLE IF NOT EXISTS schm_sp.login_details
(
    user_id bigint NOT NULL DEFAULT nextval('schm_sp.login_details_user_id_seq'::regclass),
    sign_no character varying COLLATE pg_catalog."default",
    passwd character varying COLLATE pg_catalog."default",
    spdi_status integer,
    c_date timestamp without time zone,
    created_by integer,
    state_id integer,
    tenant_id character varying COLLATE pg_catalog."default",
    CONSTRAINT login_details_pkey PRIMARY KEY (user_id),
    CONSTRAINT uq_login_details_sign_no UNIQUE (sign_no)
)


-- Table: schm_sp.user_auth_token

-- DROP TABLE IF EXISTS schm_sp.user_auth_token;

CREATE TABLE IF NOT EXISTS schm_sp.user_auth_token
(
    user_id bigint,
    c_date timestamp with time zone,
    atk character varying COLLATE pg_catalog."default" NOT NULL,
    last_check_time timestamp with time zone,
    sign_no character varying COLLATE pg_catalog."default",
    state_id integer,
    user_identifier character varying COLLATE pg_catalog."default",
    email_id character varying COLLATE pg_catalog."default",
    tenant_id character varying COLLATE pg_catalog."default",
    active boolean,
    CONSTRAINT user_auth_token_pkey PRIMARY KEY (atk)
)
