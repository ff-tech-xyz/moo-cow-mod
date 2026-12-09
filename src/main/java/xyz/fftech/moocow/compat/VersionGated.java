package xyz.fftech.moocow.compat;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks code that only applies to some Minecraft versions (the value says which).
 * tools/LinkCheck.java skips anything carrying an annotation with this name.
 */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR})
public @interface VersionGated {
    String value();
}
