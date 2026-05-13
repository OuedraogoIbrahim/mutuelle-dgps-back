package com.example.gestionmutuelles.Config;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Audit {
    String action();      // ex: CREATE, UPDATE, DELETE, LOGIN, LOGOUT
    String module();      // ex: USER, ROLE, PARAMETRE
    String entite();      // ex: User, Role
}
