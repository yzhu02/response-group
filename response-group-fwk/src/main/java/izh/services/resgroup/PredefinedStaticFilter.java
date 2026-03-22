package izh.services.resgroup;

import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;

import izh.services.commons.utils.Nullifier;

/**
 * 
 * @author yzhu02
 *
 */
public class PredefinedStaticFilter<T> {

	private ResponseGroupConfigManager rgConfigMgr = null;

	public PredefinedStaticFilter(ResponseGroupConfigManager rgConfigMgr) {
		this.rgConfigMgr = rgConfigMgr;
	}

	public T filter(T srcBean) {
		if (rgConfigMgr.getFilterMode() != FilterMode.PREDEFINED 
				&& rgConfigMgr.getFilterMode() != FilterMode.RG_BASED_AND_PREDEFINED) {
			return srcBean;
		}
		Map<Class<?>, ModelFilterSelector> staticFilterSelectors = rgConfigMgr.getStaticFilterSelectors();
		if (MapUtils.isEmpty(staticFilterSelectors)) {
			return srcBean;
		}
		for (Map.Entry<Class<?>, ModelFilterSelector> entry : staticFilterSelectors.entrySet()) {
			Class<?> filterClass = entry.getKey();
			ModelFilterSelector filterSelector = entry.getValue();
			List<Object> selectedNestedBeans = filterSelector.select(srcBean, filterClass);
			if (CollectionUtils.isNotEmpty(selectedNestedBeans)) {
				for (Object nestedBean : selectedNestedBeans) {
					List<String> inclPropNames = this.rgConfigMgr.getIncludedPropertyNames(filterClass);
					if (CollectionUtils.isNotEmpty(inclPropNames)) {
						Nullifier.nullifyByIncludes(nestedBean, inclPropNames);
					} else {
						List<String> exclPropNames = this.rgConfigMgr.getExcludedPropertyNames(filterClass);
						if (CollectionUtils.isNotEmpty(exclPropNames)) {
							Nullifier.nullifyByExcludes(nestedBean, exclPropNames);
						}
					}
				}
			}
		}
		return srcBean;
	}
	

}
