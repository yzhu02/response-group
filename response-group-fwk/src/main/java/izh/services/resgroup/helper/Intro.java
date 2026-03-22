package izh.services.resgroup.helper;

import java.lang.reflect.Modifier;

/**
 * 
 * @author yzhu02
 *
 */
public class Intro {

	public static boolean isFilterIntrospectable(Class<?> clazz) {
		if (clazz == void.class
				|| clazz.isPrimitive()
				|| clazz.isAnnotation()
				|| clazz.isEnum()
				|| clazz == String.class
				|| clazz == Boolean.class
				|| Number.class.isAssignableFrom(clazz)
				|| clazz.isAnonymousClass()
				|| clazz.isLocalClass()
				|| !Modifier.isPublic(clazz.getModifiers())) {
			return false;
		}
		Package pkg = clazz.getPackage();
		if (pkg == null) {
			return false;
		}
		return pkg.getName().startsWith("izh.services");
	}
}
