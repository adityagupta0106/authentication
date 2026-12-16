package com.serviceplus.authentication.util;

public class ApplicationConstants {

    public static final String LGD_SCHEMA_NAME = "lgd";
    public static final String SP_SCHEMA_NAME = "schm_sp";
    public static final String SP_Custom_NAME = "sp_custom";

    public static final String EMAIL_PATTERN = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@"
            + "[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$";

    public static final String PHONE_PATTERN = "\\d{10}";
    public static final String STATIC_AUTH_TOKEN = "046a347d723b94c639fe19bbde2f1f5ce8b3ffd68c299fb75813bf766c508661";
    public static final String PRESID_HEADER = "Presid";
    public static final String AUTH_TOKEN_KEY = "authKey";
    public static final String REFRESH_COOKIE_NAME = "_r_id";
    public static final String REFRESH_COOKIE_PATH = "/refresh";
    public static final Integer REDIS_KEY_EXIPRATION_DURATION_IN_MINUTES = 360;
    public static final String CSRF_HEADER_KEY = "X-Csrf-Token";
    public static final String HOST_HEADER = "SP-Client-Domain";
    public static final Integer INSTANCE_ADMIN_USER_ROLE = 0;

    public static final String HEADER_USER_DETAILS = "USER-DETAILS";
    public static final String HEADER_CLIENT_IP = "CLIENT_IP_ADDRESS";
    public static final String HEADER_USER_AGENT = "User-Agent";
}
