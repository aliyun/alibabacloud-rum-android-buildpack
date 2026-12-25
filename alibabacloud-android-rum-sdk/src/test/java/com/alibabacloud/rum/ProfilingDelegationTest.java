package com.alibabacloud.rum;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mockStatic;

import org.junit.Test;
import org.mockito.MockedStatic;

import com.alibabacloud.rum.android.sdk.ProfilingBackend;
import com.alibabacloud.rum.android.sdk.ProfilingConfiguration;
import com.alibabacloud.rum.android.sdk.ProfilingStartResult;

public class ProfilingDelegationTest {

    @Test
    public void startProfilingDelegatesToEmbeddedEntryPoint() {
        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            agent.when(com.alibabacloud.rum.android.sdk.AlibabaCloudRum::startProfiling)
                .thenReturn(ProfilingStartResult.STARTED);

            ProfilingStartResult result = AlibabaCloudRum.startProfiling();

            assertEquals(ProfilingStartResult.STARTED, result);
            agent.verify(com.alibabacloud.rum.android.sdk.AlibabaCloudRum::startProfiling);
        }
    }

    @Test
    public void startProfilingWithConfigurationDelegatesToEmbeddedEntryPoint() {
        ProfilingConfiguration sdkConfig = ProfilingConfiguration.builder()
            .sampleRate(100)
            .backend(ProfilingBackend.SDK)
            .build();
        ProfilingConfiguration systemConfig = ProfilingConfiguration.builder()
            .sampleRate(25)
            .backend(ProfilingBackend.SYSTEM)
            .build();
        assertNotNull(sdkConfig);
        assertNotNull(systemConfig);

        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            agent.when(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(sdkConfig))
                .thenReturn(ProfilingStartResult.BUSY);
            agent.when(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(systemConfig))
                .thenReturn(ProfilingStartResult.SAMPLED_OUT);

            assertEquals(ProfilingStartResult.BUSY, AlibabaCloudRum.startProfiling(sdkConfig));
            assertEquals(ProfilingStartResult.SAMPLED_OUT, AlibabaCloudRum.startProfiling(systemConfig));

            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(sdkConfig));
            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(systemConfig));
        }
    }

    @Test
    public void startProfilingWithNullConfigurationDelegatesNullAndReturnsInvalidArgument() {
        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            agent.when(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(null))
                .thenReturn(ProfilingStartResult.INVALID_ARGUMENT);

            ProfilingStartResult result = AlibabaCloudRum.startProfiling(null);

            assertEquals(ProfilingStartResult.INVALID_ARGUMENT, result);
            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(null));
        }
    }

    @Test
    public void stopProfilingDelegatesToEmbeddedEntryPoint() {
        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            AlibabaCloudRum.stopProfiling();

            agent.verify(com.alibabacloud.rum.android.sdk.AlibabaCloudRum::stopProfiling);
        }
    }
}
