-- DROP TABLE IF EXISTS schm_sp.login_details;

CREATE TABLE IF NOT EXISTS schm_sp.login_details
(
    user_id bigserial,
    sign_no character varying COLLATE pg_catalog."default",
    passwd character varying COLLATE pg_catalog."default",
    sign_role character varying COLLATE pg_catalog."default",
    spdi_status integer,
    c_date timestamp without time zone,
    created_by integer,
    state_id integer,
    tenant_id character varying COLLATE pg_catalog."default",
    CONSTRAINT login_details_pkey PRIMARY KEY (user_id)
);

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
);


alter table schm_sp.login_details drop column sign_role;
ALTER TABLE schm_sp.user_auth_token ALTER COLUMN user_id TYPE BIGINT;
ALTER TABLE schm_sp.login_details ADD CONSTRAINT uq_login_details_sign_no UNIQUE (sign_no);


----------NEXT JULY-------

CREATE TABLE schm_sp.sso_authentication_log (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           CHARACTER VARYING,
    provider            CHARACTER VARYING NOT NULL,
    issuer              CHARACTER VARYING,
    provider_user_id    CHARACTER VARYING,
    login_type          CHARACTER VARYING,
    authentication_status CHARACTER VARYING NOT NULL,
    remarks             CHARACTER VARYING,
    response_json       JSONB,
    request_time        TIMESTAMP WITH TIME ZONE,
    response_time       TIMESTAMP WITH TIME ZONE,
    created_on          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE schm_sp.user_sso_mapping (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           CHARACTER VARYING,
    provider            CHARACTER VARYING NOT NULL,
    issuer              CHARACTER VARYING,
    provider_user_id    CHARACTER VARYING NOT NULL,
	provider_account_id CHARACTER VARYING NOT NULL,
    internal_user_id    BIGINT NOT NULL,
    mapping_type        CHARACTER VARYING NOT NULL,
    created_on          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);


alter table schm_sp.login_details drop column created_by;
alter table schm_sp.login_details drop column state_id;
alter table schm_sp.login_details drop column tenant_id;


