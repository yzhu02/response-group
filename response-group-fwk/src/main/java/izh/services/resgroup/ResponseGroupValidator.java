package izh.services.resgroup;

import java.io.Serializable;
import java.util.List;

/**
 * The class to perform validation based on given response groups.
 * 
 * @author yzhu02
 *
 */
public interface ResponseGroupValidator {

	/**
	 * Perform validation based on given response groups.
	 * 
	 * @param responseGroups the response groups to be validated
	 * @return null or empty if given response groups are valid, otherwise List of Failure indicating detailed message of validation errors
	 */
	List<Failure> validate(String[] responseGroups);
	
	/**
	 * Represent validation failure including code (if indicated) and message of cause.
	 */
	public static class Failure implements Serializable {
		private static final long serialVersionUID = 5797603035783422540L;

		private String code;
		private String message;
		
		public Failure(String code, String message) {
			this.code = code;
			this.message = message;
		}
		
		public String getCode() {
			return code;
		}
		
		public String getMessage() {
			return message;
		}
	}
}
