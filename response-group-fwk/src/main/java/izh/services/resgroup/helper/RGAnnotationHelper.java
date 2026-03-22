package izh.services.resgroup.helper;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import izh.services.resgroup.RequiredBy;
import izh.services.resgroup.ResponseGroupDef;

/**
 * 
 * @author yzhu02
 *
 */
public class RGAnnotationHelper {

	public static ResponseGroupDef extractResponseGroupDef(Class<?> beanClass) {
		return beanClass.getAnnotation(ResponseGroupDef.class);
	}

	public static RequiredBy extractRequiredBy(Class<?> beanClass, PropertyDescriptor propDesc) {
		RequiredBy requiredByAnno = null;
		Method readMethod = propDesc.getReadMethod();
		if (readMethod != null) {
			requiredByAnno = readMethod.getAnnotation(RequiredBy.class);
		}
		if (requiredByAnno == null) {
			try {
				Field field = beanClass.getDeclaredField(propDesc.getName());
				requiredByAnno = field.getAnnotation(RequiredBy.class);
			} catch (Exception e) {
			}
		}
		return requiredByAnno;
	}
	
	public static boolean isNoneRGAnnotatable(Class<?> clazz) {
//		if (clazz == void.class
//				|| clazz.isPrimitive()
//				|| clazz.isAnnotation()
//				|| clazz.isEnum()
//				|| clazz == String.class
//				|| clazz == Boolean.class
//				|| Number.class.isAssignableFrom(clazz)
//				|| clazz.isAnonymousClass()
//				|| clazz.isLocalClass()
//				|| !Modifier.isPublic(clazz.getModifiers())) {
//			return true;
//		}
//		Package pkg = clazz.getPackage();
//		if (pkg == null) {
//			return true;
//		}
//		String pkgName = pkg.getName();
//		return pkgName.startsWith("java.")
//				|| pkgName.startsWith("javax.")
////				|| pkgName.startsWith("org.apache.")
////				|| pkgName.startsWith("org.omg.")
////				|| pkgName.startsWith("org.joda.")
////				|| pkgName.startsWith("org.codehaus.")
//				|| pkgName.startsWith("org.")
//				|| !pkgName.startsWith("com.w");
		
		return !Intro.isFilterIntrospectable(clazz);
	}

}
