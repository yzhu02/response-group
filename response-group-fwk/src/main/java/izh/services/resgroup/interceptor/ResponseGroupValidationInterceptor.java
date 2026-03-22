package izh.services.resgroup.interceptor;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import javax.ws.rs.core.Response;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.CharEncoding;
import org.apache.commons.lang.StringUtils;
import org.apache.cxf.common.logging.LogUtils;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;

import izh.commons.uri.QueryStringParser;
import izh.services.resgroup.DefaultResponseGroupValidator;
import izh.services.resgroup.ResponseGroupConfigManager;
import izh.services.resgroup.ResponseGroupConsts;
import izh.services.resgroup.ResponseGroupValidator;
import izh.services.resgroup.ResponseGroupValidator.Failure;

/**
 * The inbound interceptor to perform validation on requested 'request_groups' query string parameter.
 * 
 * @author yzhu02
 *
 */
public class ResponseGroupValidationInterceptor extends AbstractPhaseInterceptor<Message> {

	private static final Logger LOG = LogUtils.getLogger(ResponseGroupValidationInterceptor.class);	

	private ResponseGroupConfigManager responseGroupConfigManager = ResponseGroupConfigManager.getInstance();;
	private ResponseGroupValidator responseGroupValidator = new DefaultResponseGroupValidator(responseGroupConfigManager);
	
	public ResponseGroupValidationInterceptor() {
		super(Phase.PRE_INVOKE);
		LOG.info("ResponseGroupValidationInterceptor is registered.");
	}

	public void setResponseGroupConfigManager(ResponseGroupConfigManager responseGroupConfigManager) {
		this.responseGroupConfigManager = responseGroupConfigManager;
		LOG.info("responseGroupConfigManager is injected in ResponseGroupValidationInterceptor.");
		setResponseGroupValidator(new DefaultResponseGroupValidator(responseGroupConfigManager));
	}

	public void setResponseGroupValidator(ResponseGroupValidator responseGroupValidator) {
		this.responseGroupValidator = responseGroupValidator;
		LOG.info("responseGroupValidator is injected in ResponseGroupValidationInterceptor.");
	}

	@Override
	public void handleMessage(Message message) throws Fault {
		LOG.fine("ResponseGroupValidationInterceptor.handleMessage() is processing...");
		String httpMethod = (String) message.get(Message.HTTP_REQUEST_METHOD);
		message.getExchange().put(Message.HTTP_REQUEST_METHOD, httpMethod);
		List<String> appliedHttpMethods = responseGroupConfigManager.getHttpMethods();
		if (appliedHttpMethods != null && !appliedHttpMethods.contains(httpMethod)) {
			return;
		}
		String contentType = (String) message.get(Message.CONTENT_TYPE);
		if (contentType != null) {
			message.getExchange().put(Message.CONTENT_TYPE, contentType);
		}
		String query = (String) message.get(Message.QUERY_STRING);
		if (query != null) {
			if (StringUtils.isNotEmpty(query)) {
				try {
					query = URLDecoder.decode(query, CharEncoding.UTF_8);
				} catch (UnsupportedEncodingException e) {
					LOG.warning(e.getMessage());
				}
			}
			Map<String, String[]> queryParams = QueryStringParser.parse(query, ",");
			String[] responseGroups = queryParams.get(ResponseGroupConsts.QUERY_PARAM_RESPONSE_GROUP);
			if (responseGroups != null) {
				List<Failure> failures = responseGroupValidator.validate(responseGroups);
				if (CollectionUtils.isNotEmpty(failures)) {
					StringBuilder sb = new StringBuilder();
					for (Failure f : failures) {
						sb.append(f.getMessage() + "\n");
					}
					Fault fault = new Fault(sb.toString(), LOG);
					fault.setStatusCode(Response.Status.BAD_REQUEST.getStatusCode());
					throw fault;
				}
				message.getExchange().put(ResponseGroupConsts.QUERY_PARAM_RESPONSE_GROUP, responseGroups);
			}
		}
	}
	
	@Override
	public void handleFault(Message message) {
		super.handleFault(message);
	}
}
