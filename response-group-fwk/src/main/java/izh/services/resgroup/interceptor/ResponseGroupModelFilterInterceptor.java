package izh.services.resgroup.interceptor;

import java.util.List;
import java.util.logging.Logger;

import org.apache.cxf.common.logging.LogUtils;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.Message;
import org.apache.cxf.message.MessageContentsList;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.springframework.util.CollectionUtils;

import izh.platform.soa.common.service.wrappers.ServiceResponse;
import izh.services.resgroup.FilterMode;
import izh.services.resgroup.PredefinedStaticFilter;
import izh.services.resgroup.ResponseGroupConfigManager;
import izh.services.resgroup.ResponseGroupConsts;
import izh.services.resgroup.ResponseGroupModelFilter;

/**
 * The outbound interceptor to perform filtering on response DTO object.
 * 
 * @author yzhu02
 *
 */
public class ResponseGroupModelFilterInterceptor extends AbstractPhaseInterceptor<Message> {

	private static final Logger LOG = LogUtils.getLogger(ResponseGroupModelFilterInterceptor.class);

	private ResponseGroupConfigManager responseGroupConfigManager = ResponseGroupConfigManager.getInstance();
	private ResponseGroupModelFilter responseGroupModelFilter = new ResponseGroupModelFilter(responseGroupConfigManager);
	private PredefinedStaticFilter predefinedStaticFilter = new PredefinedStaticFilter(responseGroupConfigManager);
	
	public ResponseGroupModelFilterInterceptor() {
		super(Phase.PRE_STREAM);
		LOG.info("ResponseGroupModelFilterInterceptor is registered.");
	}

	public void setResponseGroupConfigManager(ResponseGroupConfigManager responseGroupConfigManager) {
		this.responseGroupConfigManager = responseGroupConfigManager;
		LOG.info("responseGroupConfigManager is injected in ResponseGroupModelFilterInterceptor.");
		setResponseGroupModelFilter(new ResponseGroupModelFilter(responseGroupConfigManager));
		setPredefinedStaticFilter(new PredefinedStaticFilter(responseGroupConfigManager));
	}

	public void setResponseGroupModelFilter(ResponseGroupModelFilter<?> responseGroupModelFilter) {
		this.responseGroupModelFilter = responseGroupModelFilter;
		LOG.info("responseGroupModelFilter is injected in ResponseGroupModelFilterInterceptor.");
	}

	public void setPredefinedStaticFilter(PredefinedStaticFilter<?> predefinedStaticFilter) {
		this.predefinedStaticFilter = predefinedStaticFilter;
		LOG.info("predefinedStaticFilter is injected in ResponseGroupModelFilterInterceptor.");
	}
	
	@Override
	public void handleMessage(Message message) throws Fault {
		LOG.fine("ResponseGroupModelFilterInterceptor.handleMessage() is processing...");
		String httpMethod = (String) message.getExchange().get(Message.HTTP_REQUEST_METHOD);
		List<String> appliedHttpMethods = responseGroupConfigManager.getHttpMethods();
		if (appliedHttpMethods != null && !appliedHttpMethods.contains(httpMethod)) {
			return;
		}
		MessageContentsList contentsList = MessageContentsList.getContentsList(message);
		String[] rgStrs = (String[]) message.getExchange().get(ResponseGroupConsts.QUERY_PARAM_RESPONSE_GROUP);
		if (rgStrs == null && responseGroupConfigManager.getFilterMode() == FilterMode.RG_BASED) {
			if (CollectionUtils.isEmpty(responseGroupConfigManager.getAllResponseGroups()) 
					|| CollectionUtils.isEmpty(responseGroupConfigManager.getAllDefaultRGs())) {
				return;
			}
		}
		for (Object content : contentsList) {
			if (content instanceof ServiceResponse) {
				ServiceResponse<?> response = (ServiceResponse<?>) content;
				Object payload = response.getPayload();
				predefinedStaticFilter.filter(payload);
				responseGroupModelFilter.filter(payload, rgStrs);
			}
		}
	}
}
