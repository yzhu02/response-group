package izh.services.resgroup;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Used to annotate on class to indicate which domain the annotated class belongs to,
 * and what the default response group is if no response groups specified.
 * 
 * @author yzhu02
 *
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
@Inherited
public @interface ResponseGroupDef {

	String domain();

	String defaultRG() default "";

	String hierarchy() default "";
}
