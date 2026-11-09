package com.alibabacloud.rum;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;
import org.mockito.MockedStatic;

import static org.mockito.Mockito.mockStatic;

public class SetUserDelegationTest {
    @Test
    public void setUserForwardsNameAndBothPropertyMaps() {
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("plan", "pro");
        properties.put("is_member", true);
        Map<String, Object> propertiesOnce = new LinkedHashMap<>();
        propertiesOnce.put("source", "AppStore");

        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            AlibabaCloudRum.setUser("user_A", properties, propertiesOnce);
            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.setUser(
                "user_A", properties, propertiesOnce));
        }
    }

    @Test
    public void setUserKeepsNullablePropertyParameterPositions() {
        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            AlibabaCloudRum.setUser("user_A", null, null);
            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.setUser(
                "user_A", null, null));
        }
    }
}
