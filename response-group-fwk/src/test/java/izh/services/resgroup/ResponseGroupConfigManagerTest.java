package izh.services.resgroup;

import static org.testng.AssertJUnit.assertEquals;
import static org.testng.AssertJUnit.assertNotNull;
import static org.testng.AssertJUnit.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.testng.annotations.Test;

import izh.services.resgroup.model.ResponseGroup;

public class ResponseGroupConfigManagerTest {

	@Test
	public void test() {
		ResponseGroupConfigManager mgr = new ResponseGroupConfigManager();
		
		assertNotNull(mgr.getBeanRGConf(Cart.class));
		
		List<String> httpMethods = mgr.getHttpMethods();
		assertNotNull(httpMethods);
		assertTrue(httpMethods.size() == 1);
		assertEquals("GET", httpMethods.get(0));
		
		Set<ResponseGroup> defaultRGs = mgr.getAllDefaultRGs();
		assertNotNull(defaultRGs);
		
		Set<ResponseGroup> expectedDefaultRgSet = new HashSet<ResponseGroup>();
		expectedDefaultRgSet.add(ResponseGroup.parse("full", "cart"));
		assertEquals(expectedDefaultRgSet, defaultRGs);
		
		Set<ResponseGroup> annotatedResponseGroups = mgr.getAllResponseGroups();
		assertNotNull(annotatedResponseGroups);
		
		Set<ResponseGroup> expectedRgSet = new HashSet<ResponseGroup>();
		expectedRgSet.add(ResponseGroup.parse("full", "cart"));
		expectedRgSet.add(ResponseGroup.parse("mini", "cart"));
		expectedRgSet.add(ResponseGroup.parse("count", "cart"));
		assertTrue(annotatedResponseGroups.containsAll(expectedRgSet));
		
		
	}
}
