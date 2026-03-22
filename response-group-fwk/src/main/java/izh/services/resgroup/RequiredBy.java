package izh.services.resgroup;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Used to annotate on either fields or getter methods to indicate which response groups
 * the annotated fields or properties should be populated.
 * 
 * @author yzhu02
 *
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
@Inherited
public @interface RequiredBy {
	
	String[] responseGroups();
	boolean nestedElemFilterEnabled() default true;
}
