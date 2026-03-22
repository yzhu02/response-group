package izh.services.commons.utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

public class NullifierTest {

	static final List<String> INCLUDED_PROPERTIES = Arrays.asList(
			"id",
			"name",
			"imageAssets[IMAGE_SIZE_60]",
			"imageAssets[IMAGE_SIZE_100]",
			"url"
		);
	
	static final List<String> EXCLUDED_PROPERTIES = Arrays.asList(
			"description",
			"imageAssets[IMAGE_SIZE_30]",
			"imageAssets[IMAGE_SIZE_200]",
			"imageAssets[IMAGE_SIZE_300]",
			"detailContent"
		);
	
	@Test
	public void testNullifyByExcludes() {
		MyItemObj itemObj = createItemObj();
		Nullifier.nullifyByIncludes(itemObj, INCLUDED_PROPERTIES);
		
		Assert.assertNotNull(itemObj.getId());
		Assert.assertNotNull(itemObj.getName());
		Assert.assertNotNull(itemObj.getImageAssets());
		Assert.assertEquals(itemObj.getImageAssets().size(), 2);
		Assert.assertNotNull(itemObj.getImageAssets().get("IMAGE_SIZE_60"));
		Assert.assertNotNull(itemObj.getImageAssets().get("IMAGE_SIZE_100"));
		Assert.assertNotNull(itemObj.getUrl());
		
		Assert.assertNull(itemObj.getDescription());
		Assert.assertNull(itemObj.getDetailContent());
	}

	@Test
	public void testNullifyByIncludes() {
		MyItemObj itemObj = createItemObj();
		Nullifier.nullifyByExcludes(itemObj, EXCLUDED_PROPERTIES);
		
		Assert.assertNotNull(itemObj.getId());
		Assert.assertNotNull(itemObj.getName());
		Assert.assertNotNull(itemObj.getImageAssets());
		Assert.assertEquals(itemObj.getImageAssets().size(), 2);
		Assert.assertNotNull(itemObj.getImageAssets().get("IMAGE_SIZE_60"));
		Assert.assertNotNull(itemObj.getImageAssets().get("IMAGE_SIZE_100"));
		Assert.assertNotNull(itemObj.getUrl());
		
		Assert.assertNull(itemObj.getDescription());
		Assert.assertNull(itemObj.getDetailContent());
	}

	static MyItemObj createItemObj() {
		MyItemObj itemObj = new MyItemObj();
		itemObj.setId(0);
		itemObj.setName("X Item");
		itemObj.setDescription("This is X Item.");
		
		Map<String, String> imageAssets = new HashMap<String, String>();
		imageAssets.put("IMAGE_SIZE_30", "http://images.wm.com/item/x/30_30.jpg");
		imageAssets.put("IMAGE_SIZE_60", "http://images.wm.com/item/x/60_60.jpg");
		imageAssets.put("IMAGE_SIZE_100", "http://images.wm.com/item/x/100_100.jpg");
		imageAssets.put("IMAGE_SIZE_200", "http://images.wm.com/item/x/200_200.jpg");
		imageAssets.put("IMAGE_SIZE_300", "http://images.wm.com/item/x/300_300.jpg");
		itemObj.setImageAssets(imageAssets);
		
		itemObj.setUrl("http://w.wm.com/item/x");
		
		itemObj.setDetailContent("Here is long detailed content for X item...");
		
		return itemObj;
	}

	public static class MyItemObj {
		private Integer id;
		private String name;
		private String description;
		private Map<String, String> imageAssets;
		private String url;
		private String detailContent;
		
		public Integer getId() {
			return id;
		}
		public void setId(Integer id) {
			this.id = id;
		}
		public String getName() {
			return name;
		}
		public void setName(String name) {
			this.name = name;
		}
		public String getDescription() {
			return description;
		}
		public void setDescription(String description) {
			this.description = description;
		}
		public Map<String, String> getImageAssets() {
			return imageAssets;
		}
		public void setImageAssets(Map<String, String> imageAssets) {
			this.imageAssets = imageAssets;
		}
		public String getUrl() {
			return url;
		}
		public void setUrl(String url) {
			this.url = url;
		}
		public String getDetailContent() {
			return detailContent;
		}
		public void setDetailContent(String detailContent) {
			this.detailContent = detailContent;
		}
	}
}
