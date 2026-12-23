package com.alibabacloud.rum;

import org.junit.Test;
import org.mockito.MockedStatic;

import static org.mockito.Mockito.mockStatic;

public class FullyDrawnDelegationTest {

    @Test
    public void reportFullyDrawnDelegatesToEmbeddedEntryPoint() {
        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                     mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            AlibabaCloudRum.reportFullyDrawn();

            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.reportFullyDrawn());
        }
    }
}
