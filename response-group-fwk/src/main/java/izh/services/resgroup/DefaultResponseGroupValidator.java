package izh.services.resgroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.ArrayUtils;

import izh.services.resgroup.model.ResponseGroup;

/**
 * Default implementation of {@link ResponseGroupValidator}.
 * 
 * @author yzhu02
 *
 */
public class DefaultResponseGroupValidator implements ResponseGroupValidator {

//	private static final Logger logger = LoggerFactory.getLogger(DefaultResponseGroupValidator.class);
	
	private ResponseGroupConfigManager responseGroupConfigManager = null;
	
	public DefaultResponseGroupValidator(ResponseGroupConfigManager responseGroupConfigManager) {
		this.responseGroupConfigManager = responseGroupConfigManager;
	}
	
	@Override
	public List<Failure> validate(String[] rgStrs) {
		List<Failure> failures = new ArrayList<Failure>();
		Set<ResponseGroup> validResponseGroups = getValidResponseGroups();
		if (validResponseGroups != null && !validResponseGroups.isEmpty() && ArrayUtils.isNotEmpty(rgStrs)) {
			List<String> invalidFormats = new ArrayList<String>();
			List<String> invalidRGs = new ArrayList<String>();
			Map<String, Integer> domainOccurs = new HashMap<String, Integer>();
			for (String rgStr : rgStrs) {
				ResponseGroup rg = ResponseGroup.parse(rgStr);
				if (rg == null) {
					invalidFormats.add(rgStr);
				} else {
					if (!validResponseGroups.contains(rg)) {
						invalidRGs.add(rgStr);
					}
					Integer n = domainOccurs.get(rg.getDomain());
					if (n == null) {
						domainOccurs.put(rg.getDomain(), 1);
					} else {
						domainOccurs.put(rg.getDomain(), n.intValue() + 1);
					}
				}
			}
			if (CollectionUtils.isNotEmpty(invalidFormats)) {
				failures.add(new Failure("", "Invalid response group format: '" + invalidFormats + "', must be form of: <domain>.<response_group> "));
			}
			if (CollectionUtils.isNotEmpty(invalidRGs)) {
				failures.add(new Failure("", "Invalid response groups: " + invalidRGs));
			}
			if (!responseGroupConfigManager.isMultiRGsPerDomainSupported() && !domainOccurs.isEmpty()) {
				for (Map.Entry<String, Integer> entry : domainOccurs.entrySet()) {
					if (entry.getValue() > 1) {
						failures.add(new Failure("", "More than 1 response groups appear for domain: '" + entry.getKey() + "', must be 1 response group per domain."));
					}
				}
			}
		}
		return failures.isEmpty() ? null : failures;
	}

	private Set<ResponseGroup> getValidResponseGroups() {
		return responseGroupConfigManager.getAllResponseGroups();
	}
}
