package com.serviceplus.authentication.CustomAnnotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SanitizeRequest {
}

