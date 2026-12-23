package com.alibabacloud.rum;

import org.junit.Test;
import org.mockito.MockedStatic;

import com.alibabacloud.rum.android.sdk.ProfilingBackend;
import com.alibabacloud.rum.android.sdk.ProfilingStartResult;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mockStatic;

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
    public void startProfilingWithBackendDelegatesToEmbeddedEntryPoint() {
        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            agent.when(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(
                ProfilingBackend.SDK)).thenReturn(ProfilingStartResult.BUSY);
            agent.when(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(
                ProfilingBackend.SYSTEM)).thenReturn(ProfilingStartResult.SAMPLED_OUT);

            assertEquals(ProfilingStartResult.BUSY,
                AlibabaCloudRum.startProfiling(ProfilingBackend.SDK));
            assertEquals(ProfilingStartResult.SAMPLED_OUT,
                AlibabaCloudRum.startProfiling(ProfilingBackend.SYSTEM));

            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(
                ProfilingBackend.SDK));
            agent.verify(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(
                ProfilingBackend.SYSTEM));
        }
    }

    @Test
    public void startProfilingWithNullBackendDelegatesNullToEmbeddedEntryPoint() {
        try (MockedStatic<com.alibabacloud.rum.android.sdk.AlibabaCloudRum> agent =
                 mockStatic(com.alibabacloud.rum.android.sdk.AlibabaCloudRum.class)) {
            agent.when(() -> com.alibabacloud.rum.android.sdk.AlibabaCloudRum.startProfiling(null))
                .thenReturn(ProfilingStartResult.NOT_READY);

            ProfilingStartResult result = AlibabaCloudRum.startProfiling(null);

            assertEquals(ProfilingStartResult.NOT_READY, result);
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
