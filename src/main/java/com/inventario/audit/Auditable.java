package com.inventario.audit;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Auditable {
    String accion();
    String entidad();
    String detalle() default "";
}
