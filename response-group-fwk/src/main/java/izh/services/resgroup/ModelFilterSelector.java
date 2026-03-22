package izh.services.resgroup;

import java.util.List;

/**
 * 
 * @author yzhu02
 *
 */
public interface ModelFilterSelector {

	List<Object> select(Object root, Class<?> appliedType);
}
