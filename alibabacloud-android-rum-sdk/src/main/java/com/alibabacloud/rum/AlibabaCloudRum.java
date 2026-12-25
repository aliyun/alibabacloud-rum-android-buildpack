package com.alibabacloud.rum;

import java.util.HashMap;
import java.util.Map;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.alibabacloud.rum.android.sdk.ProfilingConfiguration;
import com.alibabacloud.rum.android.sdk.ProfilingStartResult;
import com.alibabacloud.rum.capture.resource.customResource.Measuring;
import com.alibabacloud.rum.capture.resource.customTrace.TraceContext;
import com.alibabacloud.rum.capture.sessionreplay.privacy.SessionReplayConfiguration;
import com.alibabacloud.rum.core.ResourceSnapshotProvider;
import com.alibabacloud.rum.event.EventInterceptor;
import com.alibabacloud.rum.event.EventInterceptorAdapter;

/**
 * @author yulong.gyl
 * @date 2024/4/19
 * @noinspection unused
 */
public class AlibabaCloudRum {
    private static final String SDK_VERSION_PREFIX = "_sv_";

    private static class Agent extends com.alibabacloud.rum.android.sdk.AlibabaCloudRum {}

    public enum Env {
        NONE(0),
        PROD(1),
        GRAY(2),
        PRE(3),
        DAILY(4),
        LOCAL(5);

        static final Map<Integer, String> sEnvStringMap = new HashMap<Integer, String>() {
            {
                put(Env.NONE.getValue(), "none");
                put(Env.PROD.getValue(), "prod");
                put(Env.GRAY.getValue(), "gray");
                put(Env.PRE.getValue(), "pre");
                put(Env.DAILY.getValue(), "daily");
                put(Env.LOCAL.getValue(), "local");
            }
        };

        private final int value;

        Env(int i) {
            this.value = i;
        }

        public final int getValue() {
            return this.value;
        }

        public final String stringValue() {
            return sEnvStringMap.get(this.value);
        }
    }

    public enum Framework {
        FLUTTER(0),
        REACT_NATIVE(1),
        UNITY(2);

        private final int value;

        Framework(int value) {
            this.value = value;
        }

        public final int getValue() {
            return this.value;
        }

        public final String getDescription() {
            switch (this) {
                case FLUTTER:
                    return "Flutter";
                case REACT_NATIVE:
                    return "ReactNative";
                case UNITY:
                    return "Unity";
            }
            return null;
        }
    }

    private String env = Env.PROD.stringValue();
    private String endpoint = "";
    private String appId = "";

    private static class SingletonHolder {
        private static final AlibabaCloudRum INSTANCE = new AlibabaCloudRum();
    }

    AlibabaCloudRum() {

    }

    public AlibabaCloudRum withConfigAddress(String configAddress) {
        return withEndpoint(configAddress);
    }

    public AlibabaCloudRum withEndpoint(String endpointAddress) {
        if (TextUtils.isEmpty(endpointAddress)) {
            return SingletonHolder.INSTANCE;
        }

        this.endpoint = endpointAddress;
        return SingletonHolder.INSTANCE;
    }

    public AlibabaCloudRum withWorkspace(String workspace) {
        Agent.setWorkspace(workspace);
        return SingletonHolder.INSTANCE;
    }

    public static AlibabaCloudRum withServiceId(String serviceId) {
        Agent.setServiceId(serviceId);
        return SingletonHolder.INSTANCE;
    }

    /** @noinspection UnusedReturnValue*/
    public AlibabaCloudRum withEnvironment(Env env) {
        this.env = env.stringValue();
        Agent.setEnvironment(this.env);
        return SingletonHolder.INSTANCE;
    }

    /** @noinspection UnusedReturnValue*/
    public AlibabaCloudRum withCustomEnvironment(String env) {
        if (TextUtils.isEmpty(env)) {
            return SingletonHolder.INSTANCE;
        }

        this.env = env;
        return SingletonHolder.INSTANCE;
    }

    public AlibabaCloudRum withAppVersion(String appVersion) {
        Agent.setAppVersion(appVersion);
        return SingletonHolder.INSTANCE;
    }

    public AlibabaCloudRum withDeviceID(String deviceID) {
        Agent.setDeviceId(deviceID);
        return SingletonHolder.INSTANCE;
    }

    public AlibabaCloudRum withChannelID(String channelID) {
        Agent.setAppChannel(channelID);
        return SingletonHolder.INSTANCE;
    }

    /**
     * 允许当前非主进程启动 SDK，默认关闭。每个目标进程必须在调用 {@code start} 前设置。
     * 非主进程仅支持 Java fatal、Native crash 和必要的基础能力。
     * 启动期间或启动后设置不生效。
     */
    public static void setSupportMultiProcess(boolean support) {
        Agent.setSupportMultiProcess(support);
    }

    public AlibabaCloudRum start() {
        Agent.start(endpoint, appId);
        return SingletonHolder.INSTANCE;
    }
    public AlibabaCloudRum start(boolean asyncMode) {
        Agent.start(endpoint, appId, asyncMode);
        return SingletonHolder.INSTANCE;
    }
    public AlibabaCloudRum startSync() {
        Agent.start(endpoint, appId);
        return SingletonHolder.INSTANCE;
    }

    public AlibabaCloudRum start(Context context) {
        Agent.start(context, endpoint, appId);
        return SingletonHolder.INSTANCE;
    }
    public AlibabaCloudRum start(Context context, boolean asyncMode) {
        Agent.start(context, endpoint, appId, asyncMode);
        return SingletonHolder.INSTANCE;
    }
    public static void stop() {
        Agent.stop();
    }

    /**
     * 注册、替换或清除已接入原生 Custom、Resource 与 View 加工规则，任何生命周期阶段均可调用。
     * null 清除注册；成功返回 true，实际失败返回 false 并保留原注册。
     * 以实际回调入口的当前注册为准，启动后设置不会补调已经处理的事件。
     * 回调并发、候选提交与业务 API 调用限制见 {@link EventInterceptor}。
     */
    public static boolean setEventInterceptor(@Nullable EventInterceptor interceptor) {
        return EventInterceptorAdapter.register(interceptor);
    }

    /**
     * Starts Session Replay recording with the default configuration.
     */
    public static void startSessionReplay() {
        Agent.startSessionReplay();
    }

    /**
     * Starts Session Replay recording with the specified configuration.
     *
     * @param config Session Replay configuration
     */
    public static void startSessionReplay(SessionReplayConfiguration config) {
        Agent.startSessionReplay(config);
    }

    /**
     * Stops Session Replay recording and releases its resources.
     */
    public static void stopSessionReplay() {
        Agent.stopSessionReplay();
    }

    // region ===== profiling =====
    /**
     * Starts continuous Profiling in SDK-managed 10-second chunks using the {@code AUTO} backend
     * policy and remote sampling rate (defaulting to 1%).
     *
     * <p>Collection pauses on background and automatically resumes in a new independent chunk when
     * returning to the foreground, re-evaluating the current Session sampling gate on each chunk.
     * Requests retain SDK readiness, main-process, global enablement, Session sampling, and
     * single-session limits. {@code STARTED} indicates only synchronous acceptance.</p>
     *
     * @return synchronous request acceptance result
     */
    public static ProfilingStartResult startProfiling() {
        return Agent.startProfiling();
    }

    /**
     * Starts continuous Profiling in SDK-managed 10-second chunks using an explicit configuration.
     *
     * <p>An explicit sample rate overrides remote module sampling while retaining SDK readiness,
     * main-process, global enablement, parent Session sampling, and single-session limits.
     * Explicit {@code SDK} and {@code SYSTEM} backends never switch to another backend.</p>
     *
     * @param configuration explicit Profiling configuration; {@code null} returns {@code INVALID_ARGUMENT}
     * @return synchronous request acceptance result; {@code STARTED} indicates acceptance only
     */
    public static ProfilingStartResult startProfiling(@Nullable ProfilingConfiguration configuration) {
        return Agent.startProfiling(configuration);
    }

    /**
     * Idempotently stops continuous Profiling and ends any active chunk. Safe to call when the
     * SDK is not initialized or no collection is active.
     *
     * <p>Stops Profiling only and does not stop the RUM SDK.</p>
     */
    public static void stopProfiling() {
        Agent.stopProfiling();
    }
    // endregion

    public static void setUserName(String userID) {
        Agent.setUserName(userID);
    }

    public static void setExtraInfo(Map<String, Object> extraInfo) {
        Agent.setExtraInfo(extraInfo);
    }

    public static void addExtraInfo(Map<String, Object> extraInfo) {
        Agent.addExtraInfo(extraInfo);
    }

    public static void setUserExtraInfo(Map<String, Object> extraInfo) {
        Agent.setUserExtraInfo(extraInfo);
    }

    public static void addUserExtraInfo(Map<String, Object> extraInfo) {
        Agent.setUserExtraInfo(extraInfo);
    }

    public static void setAppFramework(Framework framework) {
        Agent.setAppFramework(framework.getDescription());
    }

    // region ===== exception =====
    public static void setCustomException(Throwable exception) {
        Agent.setCustomException(exception);
    }

    public static void setCustomException(String type, String caseBy, String message) {
        Agent.setCustomException(type, caseBy, message);
    }

    public static String getSessionId() {
        return Agent.getSessionId();
    }

    /**
     * 通知 RUM 应用已完全展示（TTFD），只影响 RUM 内部采集，
     * 不调用或 hook 系统 {@code Activity.reportFullyDrawn()}。
     * SDK 未就绪、已停止、初始化失败或采集禁用时安全 no-op。
     */
    public static void reportFullyDrawn() {
        Agent.reportFullyDrawn();
    }
    public static String getLastTraceId() {
        return Agent.getLastTraceId();
    }
    // endregion

    // region ===== metric =====
    public static void setCustomMetric(String name, long value) {
        // todo do nothing
    }

    public static void setCustomMetric(String name, long value, String param) {
        // todo do nothing
    }
    // endregion

    // region ===== log =====
    public static void setCustomLog(String content) {
        setCustomLog(content, null);
    }

    public static void setCustomLog(String content, String name) {
        setCustomLog(content, name, null);
    }

    public static void setCustomLog(String content, String name, String snapshots) {
        setCustomLog(content, name, snapshots, "INFO", null);
    }

    public static void setCustomLog(String content, String name, String snapshots, String level,
        Map<String, Object> attributes) {
        Agent.setCustomLog(content, name, level, snapshots, attributes);
    }
    // endregion

    // region ===== event =====
    public static void setCustomEvent(String eventName) {
        setCustomEvent(eventName, null);
    }

    public static void setCustomEvent(String eventName, String group) {
        setCustomEvent(eventName, group, (String)null);
    }

    public static void setCustomEvent(String eventName, String group, String snapshots) {
        setCustomEvent(eventName, group, snapshots, 0);
    }

    public static void setCustomEvent(String eventName, String group, double value) {
        setCustomEvent(eventName, group, null, value);
    }

    public static void setCustomEvent(String eventName, String group, Map<String, Object> attributes) {
        setCustomEvent(eventName, group, null, attributes);
    }

    public static void setCustomEvent(String eventName, String group, String snapshots, double value) {
        setCustomEvent(eventName, group, snapshots, value, null);
    }

    public static void setCustomEvent(String eventName, String group, String snapshots,
        Map<String, Object> attributes) {
        setCustomEvent(eventName, group, snapshots, 0, attributes);
    }

    public static void setCustomEvent(String eventName, String group, double value, Map<String, Object> info) {
        setCustomEvent(eventName, group, null, value, info);
    }

    public static void setCustomEvent(String eventName, String group, String snapshots, double value,
        Map<String, Object> attributes) {
        Agent.setCustomEvent(eventName, String.valueOf(value), group, snapshots, attributes);
    }

    /**
     * Records one Product Analytics business Action. Never throws to the host.
     *
     * <p>{@code name} must be non-empty and is truncated to 100 UTF-16 code units without trimming;
     * {@code group} is optional; action properties override same-named global properties for this
     * event without changing the global state.</p>
     */
    public static void sendAction(String name, String group, Map<String, Object> properties) {
        Agent.sendAction(name, group, properties);
    }

    /**
     * Sets the Product Analytics business identity for the current Session. Never throws to the
     * host.
     *
     * <p>{@code name} must be a non-empty string and is neither trimmed nor truncated. Set and
     * set-once properties are separate optional maps; the first login emits one Identify even
     * without properties and carries only this call's operations, while a same-name call without a
     * valid operation emits nothing. Historical anonymous property calls are not replayed.</p>
     */
    public static void setUser(String name, Map<String, Object> properties,
        Map<String, Object> propertiesOnce) {
        Agent.setUser(name, properties, propertiesOnce);
    }
    /**
     * Applies Product Analytics user property operations. Every valid call emits its own Identify;
     * anonymous events omit the business user name. Never throws to the host.
     */
    public static void setUserProperties(Map<String, Object> properties,
        Map<String, Object> propertiesOnce) {
        Agent.setUserProperties(properties, propertiesOnce);
    }

    /**
     * Removes Product Analytics user properties with the fixed Web unset limits. Every valid call
     * emits its own Identify; anonymous events omit the business user name. Never throws to the
     * host.
     */
    public static void unsetUserProperties(String... keys) {
        Agent.unsetUserProperties(keys);
    }

    /**
     * Clears Product Analytics name, legacy pending state and any anonymous interval, then forces a
     * new Session without emitting an event. Never throws to the host.
     */
    public static void resetUser() {
        Agent.resetUser();
    }
    // endregion

    public static String getDeviceId() {
        return Agent.getDeviceId();
    }

    public static void setDebuggable(boolean debuggable) {
        Agent.setDebuggable(debuggable);
    }

    /**
     * 开启/关闭 SDK 自监控。
     *
     * <p>默认开启。关闭后仅影响 SDK 自监控的 /rum/monitor 上报，不影响业务 RUM 数据采集。</p>
     */
    public static void setSelfMonitor(boolean enabled) {
        Agent.setSelfMonitor(enabled);
    }

    public static void reportCustomResource(String type, String url, String method, int statusCode, String errorMessage, boolean success, String provider, TraceContext traceContext, Measuring measuring) {
        if (measuring == null) {
            measuring = new Measuring();
        }
        Agent.reportCustomResource(type, url, method, statusCode, errorMessage, success, provider, traceContext, measuring);
    }

    public static void setOkHttp2ResourceSnapshotProvider(ResourceSnapshotProvider provider) {
        Agent.setOkHttp2ResourceSnapshotProvider(provider);
    }

    public static void setOkHttp3ResourceSnapshotProvider(ResourceSnapshotProvider provider) {
        Agent.setOkHttp3ResourceSnapshotProvider(provider);
    }

    public static void setHttpUrlConnectionResourceSnapshotProvider(ResourceSnapshotProvider provider) {
        Agent.setHttpUrlConnectionResourceSnapshotProvider(provider);
    }
}
