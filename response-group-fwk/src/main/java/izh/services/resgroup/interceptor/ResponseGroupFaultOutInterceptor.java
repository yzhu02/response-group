package izh.services.resgroup.interceptor;

import java.util.List;

import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;

import org.apache.cxf.interceptor.AbstractOutDatabindingInterceptor;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.jaxrs.interceptor.JAXRSOutInterceptor;
import org.apache.cxf.message.Message;
import org.apache.cxf.message.MessageContentsList;
import org.apache.cxf.phase.Phase;

import izh.platform.kernel.exception.error.Error;
import izh.platform.soa.common.service.wrappers.ServiceResponse;

/**
 * 
 * @author yzhu02
 *
 */
public class ResponseGroupFaultOutInterceptor extends AbstractOutDatabindingInterceptor {

	@Context
    protected HttpHeaders headers;

	public ResponseGroupFaultOutInterceptor() {
		super(Phase.MARSHAL);
	}
	
	@Override
	public void handleMessage(Message message) throws Fault {
		String contentType = (String) message.getExchange().get(Message.CONTENT_TYPE);
		if (contentType != null && contentType.contains("/json")) {
			Exception ex = message.getContent(Exception.class);
			Response response = toResponse(ex);
			message.setContent(List.class, new MessageContentsList(response));
			new JAXRSOutInterceptor().handleMessage(message);
			message.getInterceptorChain().abort();
		}
	}
	
	static Response toResponse(Exception ex) {
		ServiceResponse<?> sr = new ServiceResponse<Object>();
		int statusCode = Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
		Error err = null;
		if (ex instanceof Fault) {
			Fault fault = (Fault) ex;
			statusCode = fault.getStatusCode();
			err = new Error(String.valueOf(fault.getStatusCode()), "N/A", fault.getMessage(), "Error occurred in response groups.");
		} else {
			err = new Error("N/A", "N/A", ex.getMessage(), "Error occurred in response groups.");
		}
		sr.addError(err);
		return Response.status(statusCode).entity(sr).build();
	}
	
	@Override
    public void handleFault(Message message) throws Fault {
        if (mustPropogateException(message)) {
            throw (Fault) message.getContent(Exception.class);
        }
    }
    
    protected boolean mustPropogateException(Message m) {
        return Boolean.TRUE.equals(m.getExchange().get(Message.PROPOGATE_EXCEPTION));
    }
}
