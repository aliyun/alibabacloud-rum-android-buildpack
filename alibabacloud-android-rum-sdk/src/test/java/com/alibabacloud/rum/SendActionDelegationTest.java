package com.alibabacloud.rum;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;
import org.mockito.MockedStatic;

import static org.mockito.Mockito.mockStatic;

public class SendActionDelegationTest {
    @Test
    public void testSendAction_ForwardsNameGroupAndMutableSnapshotToEmbeddedSdk() {
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("order_id", "ORDER-1001");
        properties.put("amount", 299);
        properties.put("is_member", true);

        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            AlibabaCloudRum.sendAction("提交订单", "交易", properties);
            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.sendAction(
                "提交订单", "交易", properties));
        }
    }

    @Test
    public void testSendAction_KeepsNullableGroupAndPropertiesParameterPositions() {
        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            AlibabaCloudRum.sendAction("提交订单", null, null);
            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.sendAction(
                "提交订单", null, null));
        }
    }
}
