package com.magbot.climb.ble;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;

import com.magbot.climb.control.DriveCommand;
import com.magbot.climb.control.RobotTransport;
import com.magbot.climb.control.SafetyPolicy;
import com.magbot.climb.protocol.Protocol;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * BLE 连接层。职责与 E 盘 ble(2).ts 一致：扫描、连接、20Hz 控制、通知订阅、断线处理。
 * 所有 GATT 操作都切到主线程串行执行，避免并发写导致的 onCharacteristicWrite 失败。
 */
public final class BleLink implements RobotTransport {

    public enum Status {
        IDLE, SCANNING, CONNECTING, CONNECTED, ERROR
    }

    public interface Callback {
        void onStatus(Status status, String message);

        void onInfo(Protocol.Info info, String warning);

        void onConfig(Protocol.Config config, String warning);

        void onTelemetry(Protocol.Telemetry telemetry);
    }

    /** 链路诊断快照：用于区分“BLE 已连上”和“控制/遥测数据真正贯通”。 */
    public static final class Diagnostics {
        public final String stage;
        public final boolean serviceFound;
        public final boolean ctrlFound;
        public final boolean notifyEnabled;
        public final boolean infoRead;
        public final boolean configRead;
        public final int telemetryFrames;
        public final int telemetryCrcErrors;
        public final int telemetryGaps;
        public final long telemetryAgeMs;
        public final int ctrlWriteAttempts;
        public final int ctrlWriteAccepted;
        public final int ctrlWriteBusy;
        public final int ctrlWriteCallbacks;
        public final int ctrlWriteFailures;
        public final int lastTelemetrySeq;
        public final int lastCtrlSeq;
        public final int lastCtrlMode;
        public final int lastCtrlThrottle;
        public final int lastCtrlSteer;
        public final boolean lastTelemetryLinkLost;
        public final boolean lastTelemetryEstop;
        public final boolean lastTelemetryRunning;
        public final String lastError;

        Diagnostics(String stage, boolean serviceFound, boolean ctrlFound, boolean notifyEnabled,
                    boolean infoRead, boolean configRead, int telemetryFrames,
                    int telemetryCrcErrors, int telemetryGaps, long telemetryAgeMs,
                    int ctrlWriteAttempts, int ctrlWriteAccepted, int ctrlWriteBusy,
                    int ctrlWriteCallbacks, int ctrlWriteFailures, int lastTelemetrySeq,
                    int lastCtrlSeq, int lastCtrlMode, int lastCtrlThrottle,
                    int lastCtrlSteer, boolean lastTelemetryLinkLost, boolean lastTelemetryEstop,
                    boolean lastTelemetryRunning, String lastError) {
            this.stage = stage;
            this.serviceFound = serviceFound;
            this.ctrlFound = ctrlFound;
            this.notifyEnabled = notifyEnabled;
            this.infoRead = infoRead;
            this.configRead = configRead;
            this.telemetryFrames = telemetryFrames;
            this.telemetryCrcErrors = telemetryCrcErrors;
            this.telemetryGaps = telemetryGaps;
            this.telemetryAgeMs = telemetryAgeMs;
            this.ctrlWriteAttempts = ctrlWriteAttempts;
            this.ctrlWriteAccepted = ctrlWriteAccepted;
            this.ctrlWriteBusy = ctrlWriteBusy;
            this.ctrlWriteCallbacks = ctrlWriteCallbacks;
            this.ctrlWriteFailures = ctrlWriteFailures;
            this.lastTelemetrySeq = lastTelemetrySeq;
            this.lastCtrlSeq = lastCtrlSeq;
            this.lastCtrlMode = lastCtrlMode;
            this.lastCtrlThrottle = lastCtrlThrottle;
            this.lastCtrlSteer = lastCtrlSteer;
            this.lastTelemetryLinkLost = lastTelemetryLinkLost;
            this.lastTelemetryEstop = lastTelemetryEstop;
            this.lastTelemetryRunning = lastTelemetryRunning;
            this.lastError = lastError;
        }
    }

    private static final String TAG = "BleLink";
    private static final long SCAN_TIMEOUT_MS = 12000;
    private static final long CONNECT_TIMEOUT_MS = 12000;
    private static final long CONTROL_PERIOD_MS = 50; // 20Hz，与固件一致
    private static final long WATCHDOG_MS = 2000;    // UI 超过 2s 无新指令则自动停车
    private static final String DEVICE_PREFIX = "MagBot";
    private static final UUID CLIENT_CONFIG = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

    private final Context context;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Callback callback;

    private BluetoothAdapter adapter;
    private BluetoothLeScanner scanner;
    private BluetoothGatt gatt;
    private BluetoothGattCharacteristic ctrlChar;
    private BluetoothGattCharacteristic cmdChar;
    private BluetoothGattCharacteristic teleChar;
    private BluetoothGattCharacteristic infoChar;
    private BluetoothGattCharacteristic configChar;

    private final Runnable controlLoop = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            if (gatt == null) return;
            if (System.currentTimeMillis() - lastCommandChangeMs > WATCHDOG_MS && !current.isStopLike()) {
                current = DriveCommand.stop();
                notifyStatus(Status.CONNECTED, "看门狗触发：已自动停车");
            }
            writeCtrlFrame();
            mainHandler.postDelayed(this, CONTROL_PERIOD_MS);
        }
    };

    private final Runnable connectTimeout = new Runnable() {
        @Override
        public void run() {
            if (gatt != null && !connected) {
                notifyStatus(Status.ERROR, "连接超时：请确认开发板正在广播");
                closeGatt();
            }
        }
    };

    private volatile boolean destroyed;
    private volatile boolean scanning;
    private volatile boolean connected;
    private volatile int seq;
    private volatile long lastCommandChangeMs = System.currentTimeMillis();
    private volatile DriveCommand current = DriveCommand.stop();
    private volatile boolean estopLatched;
    private volatile Protocol.Telemetry telemetry;
    private volatile Protocol.Info info;
    private volatile Protocol.Config config;
    private volatile SafetyPolicy safetyPolicy = SafetyPolicy.DEFAULT;
    private volatile String scanHint;

    private volatile String diagStage = "idle";
    private volatile String diagError = "";
    private volatile boolean diagServiceFound;
    private volatile boolean diagCtrlFound;
    private volatile boolean diagNotifyEnabled;
    private volatile boolean diagInfoRead;
    private volatile boolean diagConfigRead;
    private volatile boolean diagInfoRequested;
    private volatile boolean diagConfigRequested;
    private volatile int diagTelemetryFrames;
    private volatile int diagTelemetryCrcErrors;
    private volatile int diagTelemetryGaps;
    private volatile long diagLastTelemetryMs;
    private volatile int diagCtrlWriteAttempts;
    private volatile int diagCtrlWriteAccepted;
    private volatile int diagCtrlWriteBusy;
    private volatile int diagCtrlWriteCallbacks;
    private volatile int diagCtrlWriteFailures;
    private volatile int diagLastTelemetrySeq = -1;
    private volatile int diagLastCtrlSeq = -1;
    private volatile int diagLastCtrlMode = -1;
    private volatile int diagLastCtrlThrottle;
    private volatile int diagLastCtrlSteer;
    private volatile boolean diagLastTelemetryLinkLost;
    private volatile boolean diagLastTelemetryEstop;
    private volatile boolean diagLastTelemetryRunning;

    private final ScanCallback scanCallback = new ScanCallback() {
        @Override
        public void onScanResult(int callbackType, ScanResult result) {
            final BluetoothDevice device = result.getDevice();
            if (device == null) return;
            String name = device.getName();
            // 扫描过滤已限定服务 UUID A100；名称缺失时仍允许连接，兼容部分广播包名不完整的固件。
            boolean nameOk = name == null || name.startsWith(DEVICE_PREFIX);
            if (!nameOk) return;
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (!scanning) return;
                    stopScan();
                    attach(device);
                }
            });
        }

        @Override
        public void onScanFailed(int errorCode) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    stopScan();
                    notifyStatus(Status.ERROR, "蓝牙扫描失败（错误码 " + errorCode + "）");
                }
            });
        }
    };

    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(final BluetoothGatt g, final int status, final int newState) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        handleDisconnect("连接失败（GATT " + status + "）", Status.ERROR);
                        return;
                    }
                    if (newState == BluetoothProfile.STATE_CONNECTED) {
                        connected = true;
                        diagStage = "GATT connected: discovering services";
                        notifyStatus(Status.CONNECTING, "发现服务中…");
                        g.discoverServices();
                    } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                        handleDisconnect("连接已断开", Status.IDLE);
                    }
                }
            });
        }

        @Override
        public void onServicesDiscovered(final BluetoothGatt g, final int status) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        notifyStatus(Status.ERROR, "服务发现失败");
                        closeGatt();
                        return;
                    }
                    BluetoothGattService svc = g.getService(UUID.fromString(Protocol.UUID_SVC));
                    if (svc == null) {
                        diagError = "A100 service not found";
                        notifyStatus(Status.ERROR, "未找到 A100 服务，开发板固件不匹配");
                        closeGatt();
                        return;
                    }
                    diagServiceFound = true;
                    diagStage = "service A100 found";
                    // ESP32-S3 固件文档要求：连接后先提升连接优先级。
                    g.requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_HIGH);

                    ctrlChar = svc.getCharacteristic(UUID.fromString(Protocol.UUID_CTRL));
                    cmdChar = svc.getCharacteristic(UUID.fromString(Protocol.UUID_CMD));
                    teleChar = svc.getCharacteristic(UUID.fromString(Protocol.UUID_TELE));
                    infoChar = svc.getCharacteristic(UUID.fromString(Protocol.UUID_INFO));
                    configChar = svc.getCharacteristic(UUID.fromString(Protocol.UUID_CFG));
                    if (ctrlChar == null) {
                        diagError = "A101 control characteristic not found";
                        notifyStatus(Status.ERROR, "未找到 A101 控制特征，开发板固件不匹配");
                        closeGatt();
                        return;
                    }
                    diagCtrlFound = true;
                    diagStage = "A101 control found";
                    ctrlChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
                    if (cmdChar != null) {
                        cmdChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
                    }

                    // GATT 同一时刻只允许一个操作：先开通知，再在回调里依次读 A104/A103。
                    boolean descriptorStarted = false;
                    if (teleChar != null) {
                        g.setCharacteristicNotification(teleChar, true);
                        BluetoothGattDescriptor descriptor = teleChar.getDescriptor(CLIENT_CONFIG);
                        if (descriptor != null) {
                            descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
                            descriptorStarted = g.writeDescriptor(descriptor);
                            if (!descriptorStarted) {
                                diagError = "A102 notification descriptor write rejected";
                                callback.onConfig(null, "A102 通知订阅写入被拒绝");
                            }
                        } else {
                            diagError = "A102 CCCD descriptor missing";
                            callback.onConfig(null, "A102 缺少通知描述符");
                        }
                    } else {
                        diagError = "A102 telemetry characteristic missing";
                        callback.onConfig(null, "开发板未提供 A102 遥测特征");
                    }

                    // 没有可等待的描述符回调时立即启动读取，避免链路停在半途。
                    if (!descriptorStarted) {
                        requestInfoRead(g);
                    }

                    mainHandler.removeCallbacks(connectTimeout);
                    connected = true;
                    current = DriveCommand.stop();
                    lastCommandChangeMs = System.currentTimeMillis();
                    startLoop();
                    if ("GATT connected: discovering services".equals(diagStage)
                            || "service A100 found".equals(diagStage)
                            || "A101 control found".equals(diagStage)) {
                        diagStage = "control loop running";
                    }
                    scanHint = null;
                    notifyStatus(Status.CONNECTED, "已连接");
                }
            });
        }

        @Override
        public void onDescriptorWrite(final BluetoothGatt g, final BluetoothGattDescriptor descriptor, final int status) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    boolean isTelemetry = teleChar != null
                            && descriptor.getCharacteristic() != null
                            && descriptor.getCharacteristic().equals(teleChar);
                    if (isTelemetry) {
                        if (status == BluetoothGatt.GATT_SUCCESS) {
                            diagNotifyEnabled = true;
                            diagStage = "A102 notify enabled";
                        } else {
                            diagError = "A102 notify descriptor status " + status;
                            callback.onConfig(null, "A102 通知订阅失败，遥测不可用");
                        }
                        requestInfoRead(g);
                    }
                }
            });
        }

        @Override
        public void onCharacteristicRead(final BluetoothGatt g, final BluetoothGattCharacteristic ch, final int status) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (status != BluetoothGatt.GATT_SUCCESS || ch.getValue() == null) {
                        if (configChar != null && ch.equals(configChar)) {
                            diagError = "A103 read failed status " + status;
                            callback.onConfig(null, "A103 配置读取失败");
                        } else {
                            diagError = "A104 read failed status " + status;
                            notifyInfo(null, "A104 设备信息读取失败，按协议 v1 兼容模式运行");
                            requestConfigRead(g);
                        }
                        return;
                    }
                    if (configChar != null && ch.equals(configChar)) {
                        diagConfigRead = true;
                        Protocol.Config cfg = Protocol.parseConfig(ch.getValue());
                        if (cfg == null) {
                            diagError = "A103 CRC/format error";
                            callback.onConfig(null, "A103 配置帧校验失败");
                            return;
                        }
                        config = cfg;
                        diagStage = "ready: control + telemetry + config";
                        callback.onConfig(cfg, "");
                        return;
                    }
                    diagInfoRead = true;
                    Protocol.Info parsed = Protocol.parseInfo(ch.getValue());
                    if (parsed == null) {
                        diagError = "A104 CRC/format error";
                        notifyInfo(null, "A104 数据校验失败，按协议 v1 兼容模式运行");
                    } else {
                        info = parsed;
                        String warning = null;
                        if (!parsed.compatible) {
                            warning = "开发板协议 v" + parsed.protoVer + "，App 按 v1 兼容模式运行";
                        }
                        notifyInfo(parsed, warning);
                    }
                    requestConfigRead(g);
                }
            });
        }

        @Override
        public void onCharacteristicWrite(final BluetoothGatt g, final BluetoothGattCharacteristic ch, final int status) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (ctrlChar != null && ch.equals(ctrlChar)) {
                        diagCtrlWriteCallbacks++;
                        if (status != BluetoothGatt.GATT_SUCCESS) {
                            diagCtrlWriteFailures++;
                            diagError = "A101 write callback status " + status;
                        }
                    }
                }
            });
        }

        @Override
        public void onCharacteristicChanged(final BluetoothGatt g, final BluetoothGattCharacteristic ch) {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (ch.getValue() == null) return;
                    Protocol.Telemetry parsed = Protocol.parseTelemetry(ch.getValue());
                    if (parsed == null) {
                        diagTelemetryCrcErrors++;
                        diagError = "A102 telemetry CRC/format error";
                        return;
                    }
                    diagTelemetryFrames++;
                    if (diagLastTelemetrySeq >= 0
                            && parsed.seq != ((diagLastTelemetrySeq + 1) & 0xff)) {
                        diagTelemetryGaps++;
                    }
                    diagLastTelemetrySeq = parsed.seq;
                    diagLastTelemetryMs = System.currentTimeMillis();
                    diagLastTelemetryLinkLost = parsed.linkLost;
                    diagLastTelemetryEstop = parsed.estop;
                    diagLastTelemetryRunning = parsed.running;
                    if (diagNotifyEnabled) diagStage = "streaming telemetry";
                    telemetry = parsed;
                    callback.onTelemetry(parsed);
                }
            });
        }
    };

    public BleLink(Context context, Callback callback) {
        this.context = context.getApplicationContext();
        this.callback = callback;
        BluetoothManager manager = (BluetoothManager) this.context.getSystemService(Context.BLUETOOTH_SERVICE);
        adapter = manager == null ? null : manager.getAdapter();
    }

    /* ---------------- 权限与环境检查 ---------------- */

    public static String[] requiredPermissions() {
        if (Build.VERSION.SDK_INT >= 31) {
            return new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT};
        }
        return new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };
    }

    public static boolean hasPermissions(Context context) {
        for (String p : requiredPermissions()) {
            if (context.checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }

    public static boolean isBluetoothReady(Context context) {
        BluetoothManager manager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
        BluetoothAdapter a = manager == null ? null : manager.getAdapter();
        if (a == null || !a.isEnabled()) return false;
        if (Build.VERSION.SDK_INT >= 31) return true;
        return isLocationEnabled(context);
    }

    /** 小米/红米 HyperOS 即便在 Android 12+ 也可能要求定位服务开启才能扫到 BLE 设备。 */
    public static boolean isLocationEnabled(Context context) {
        LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return false;
        if (Build.VERSION.SDK_INT >= 28) return lm.isLocationEnabled();
        try {
            return Settings.Secure.getInt(context.getContentResolver(), Settings.Secure.LOCATION_MODE) != 0;
        } catch (Settings.SettingNotFoundException e) {
            return false;
        }
    }

    /* ---------------- RobotTransport 实现 ---------------- */

    @Override
    public void connect() {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                if (!hasPermissions(context)) {
                    notifyStatus(Status.ERROR, "蓝牙权限未授予，请在系统设置中开启");
                    return;
                }
                if (adapter == null || !adapter.isEnabled()) {
                    notifyStatus(Status.ERROR, "请先开启手机蓝牙");
                    return;
                }
                if (!isBluetoothReady(context)) {
                    notifyStatus(Status.ERROR, "请先开启手机定位服务（Android 11 及以下要求）");
                    return;
                }
                if (connected) {
                    notifyStatus(Status.CONNECTED, "已连接");
                    return;
                }
                // 小米 17 / 澎湃 OS 4：定位开关会影响 BLE 扫描，给出提示但不阻断扫描。
                scanHint = (!isLocationEnabled(context))
                        ? "小米/红米手机请同时开启定位服务" : null;
                startScan();
            }
        });
    }

    @Override
    public void disconnect() {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                stopScan();
                // 急停锁存期间不能发 mode=0，否则会提前解除固件锁存。
                current = estopLatched ? DriveCommand.estop() : DriveCommand.stop();
                writeCtrlFrame(); // 尽力发出最后一帧
                stopLoop();
                closeGatt();
                connected = false;
                notifyStatus(Status.IDLE, "已断开");
            }
        });
    }

    @Override
    public void setDrive(DriveCommand command) {
        if (command == null) return;
        DriveCommand effective = command;
        if (estopLatched && command.mode == Protocol.MODE_RUN) {
            // 固件约定：只有显式 mode=0 才解除急停锁存。锁存期间持续发 mode=2。
            effective = DriveCommand.estop();
        }
        if (effective.mode == Protocol.MODE_RUN) {
            int limit = safetyPolicy.speedLimit(telemetry);
            int t = clampMagnitude(effective.throttle, limit);
            int s = clampMagnitude(effective.steer, limit);
            effective = new DriveCommand(effective.mode, t, s, effective.createdAtMs);
        }
        if (!safetyPolicy.allow(effective, telemetry)) {
            effective = DriveCommand.stop();
        }
        current = effective;
        lastCommandChangeMs = System.currentTimeMillis();
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                writeCtrlFrame();
            }
        });
    }

    @Override
    public void release() {
        // 松手停车；锁存期间保持 mode=2，绝不误发 mode=0。锁存只能由 clearFault() 解除。
        current = estopLatched ? DriveCommand.estop() : DriveCommand.stop();
        lastCommandChangeMs = System.currentTimeMillis();
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                writeCtrlFrame();
            }
        });
    }

    @Override
    public void estop() {
        estopLatched = true;
        current = DriveCommand.estop();
        lastCommandChangeMs = System.currentTimeMillis();
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                writeCtrlFrame();
            }
        });
    }

    @Override
    public void clearFault() {
        estopLatched = false;
        current = DriveCommand.stop();
        lastCommandChangeMs = System.currentTimeMillis();
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                writeCtrlFrame();
                writeCmdFrame(Protocol.CMD_CLEAR_FAULT);
            }
        });
    }

    @Override
    public void sendCommand(int cmd) {
        final int c = cmd;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                writeCmdFrame(c);
            }
        });
    }

    @Override
    public void setSafetyPolicy(SafetyPolicy policy) {
        if (policy != null) safetyPolicy = policy;
    }

    @Override
    public Protocol.Telemetry getTelemetry() {
        return telemetry;
    }

    @Override
    public Protocol.Info getInfo() {
        return info;
    }

    public Protocol.Config getConfig() {
        return config;
    }

    public Diagnostics getDiagnostics() {
        long age = diagLastTelemetryMs == 0 ? -1 : System.currentTimeMillis() - diagLastTelemetryMs;
        return new Diagnostics(diagStage, diagServiceFound, diagCtrlFound, diagNotifyEnabled,
                diagInfoRead, diagConfigRead, diagTelemetryFrames, diagTelemetryCrcErrors,
                diagTelemetryGaps, age, diagCtrlWriteAttempts, diagCtrlWriteAccepted,
                diagCtrlWriteBusy, diagCtrlWriteCallbacks, diagCtrlWriteFailures,
                diagLastTelemetrySeq, diagLastCtrlSeq, diagLastCtrlMode,
                diagLastCtrlThrottle, diagLastCtrlSteer, diagLastTelemetryLinkLost,
                diagLastTelemetryEstop, diagLastTelemetryRunning, diagError);
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    public void destroy() {
        destroyed = true;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                stopScan();
                stopLoop();
                closeGatt();
            }
        });
    }

    /* ---------------- 内部实现 ---------------- */

    private void resetDiagnostics(String stage) {
        diagStage = stage;
        diagError = "";
        diagServiceFound = false;
        diagCtrlFound = false;
        diagNotifyEnabled = false;
        diagInfoRead = false;
        diagConfigRead = false;
        diagInfoRequested = false;
        diagConfigRequested = false;
        diagTelemetryFrames = 0;
        diagTelemetryCrcErrors = 0;
        diagTelemetryGaps = 0;
        diagLastTelemetryMs = 0;
        diagCtrlWriteAttempts = 0;
        diagCtrlWriteAccepted = 0;
        diagCtrlWriteBusy = 0;
        diagCtrlWriteCallbacks = 0;
        diagCtrlWriteFailures = 0;
        diagLastTelemetrySeq = -1;
        diagLastCtrlSeq = -1;
        diagLastCtrlMode = -1;
        diagLastCtrlThrottle = 0;
        diagLastCtrlSteer = 0;
        diagLastTelemetryLinkLost = false;
        diagLastTelemetryEstop = false;
        diagLastTelemetryRunning = false;
    }

    private void requestInfoRead(BluetoothGatt g) {
        if (g == null || diagInfoRequested) return;
        if (infoChar != null) {
            diagInfoRequested = true;
            diagStage = "reading A104 device info";
            if (!g.readCharacteristic(infoChar)) {
                diagError = "A104 read request rejected";
                notifyInfo(null, "A104 读取请求被 GATT 拒绝");
            }
        } else {
            notifyInfo(null, "开发板未提供 A104 设备信息，按协议 v1 兼容模式运行");
            requestConfigRead(g);
        }
    }

    private void requestConfigRead(BluetoothGatt g) {
        if (g == null || diagConfigRequested) return;
        if (configChar != null) {
            diagConfigRequested = true;
            diagStage = "reading A103 configuration";
            if (!g.readCharacteristic(configChar)) {
                diagError = "A103 read request rejected";
                callback.onConfig(null, "A103 读取请求被 GATT 拒绝");
            }
        } else {
            callback.onConfig(null, "开发板未提供 A103 配置特征");
        }
    }

    private void startScan() {
        resetDiagnostics("scanning");
        if (scanner == null) {
            scanner = adapter.getBluetoothLeScanner();
        }
        if (scanner == null) {
            notifyStatus(Status.ERROR, "手机不支持 BLE 扫描");
            return;
        }
        List<ScanFilter> filters = new ArrayList<>();
        filters.add(new ScanFilter.Builder()
                .setServiceUuid(android.os.ParcelUuid.fromString(Protocol.UUID_SVC))
                .build());
        ScanSettings settings = new ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build();
        scanning = true;
        notifyStatus(Status.SCANNING,
                scanHint == null ? "搜索开发板…" : scanHint + "；搜索开发板…");
        try {
            scanner.startScan(filters, settings, scanCallback);
        } catch (SecurityException e) {
            scanning = false;
            notifyStatus(Status.ERROR, "缺少蓝牙扫描权限");
            return;
        }
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (scanning) {
                    stopScan();
                    String hint = scanHint == null ? "" : "；" + scanHint;
                    notifyStatus(Status.ERROR, "扫描超时：确认开发板已上电并在广播" + hint);
                    scanHint = null;
                }
            }
        }, SCAN_TIMEOUT_MS);
    }

    private void stopScan() {
        if (!scanning) return;
        scanning = false;
        if (scanner != null) {
            try {
                scanner.stopScan(scanCallback);
            } catch (SecurityException ignored) {
                Log.w(TAG, "stopScan without permission");
            }
        }
    }

    private void attach(BluetoothDevice device) {
        notifyStatus(Status.CONNECTING, "连接中…");
        try {
            gatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE);
        } catch (SecurityException e) {
            notifyStatus(Status.ERROR, "缺少蓝牙连接权限");
            return;
        }
        if (gatt == null) {
            notifyStatus(Status.ERROR, "连接失败，请重试");
            return;
        }
        mainHandler.postDelayed(connectTimeout, CONNECT_TIMEOUT_MS);
    }

    private void startLoop() {
        stopLoop();
        mainHandler.post(controlLoop);
    }

    private void stopLoop() {
        mainHandler.removeCallbacks(controlLoop);
    }

    private void writeCtrlFrame() {
        if (gatt == null || ctrlChar == null) return;
        int frameSeq = seq++ & 0xff;
        byte[] frame = Protocol.buildCtrl(frameSeq, current.mode, current.throttle, current.steer);
        ctrlChar.setValue(frame);
        diagCtrlWriteAttempts++;
        diagLastCtrlSeq = frameSeq;
        diagLastCtrlMode = current.mode;
        diagLastCtrlThrottle = current.throttle;
        diagLastCtrlSteer = current.steer;
        try {
            boolean ok = gatt.writeCharacteristic(ctrlChar);
            if (ok) {
                diagCtrlWriteAccepted++;
            } else {
                diagCtrlWriteBusy++;
                Log.d(TAG, "write ctrl busy, drop frame");
            }
        } catch (Exception e) {
            diagCtrlWriteFailures++;
            diagError = "A101 write exception: " + e.getMessage();
            Log.d(TAG, "write ctrl failed: " + e.getMessage());
        }
    }

    private void writeCmdFrame(int cmd) {
        if (gatt == null || cmdChar == null) return;
        cmdChar.setValue(Protocol.buildCmd(cmd));
        try {
            gatt.writeCharacteristic(cmdChar);
        } catch (Exception e) {
            Log.d(TAG, "write cmd failed: " + e.getMessage());
        }
    }

    private void closeGatt() {
        stopLoop();
        mainHandler.removeCallbacks(connectTimeout);
        if (gatt != null) {
            try {
                gatt.disconnect();
                gatt.close();
            } catch (Exception ignored) {
                Log.d(TAG, "close gatt exception");
            }
            gatt = null;
        }
        ctrlChar = null;
        cmdChar = null;
        teleChar = null;
        infoChar = null;
        configChar = null;
    }

    private void handleDisconnect(String message, Status status) {
        stopLoop();
        closeGatt();
        connected = false;
        estopLatched = false;
        current = DriveCommand.stop();
        telemetry = null;
        info = null;
        config = null;
        diagStage = "disconnected";
        diagError = message;
        notifyStatus(status, message);
    }

    private void notifyStatus(Status status, String message) {
        if (callback != null) {
            callback.onStatus(status, message == null ? "" : message);
        }
    }

    private void notifyInfo(Protocol.Info info, String warning) {
        if (callback != null) {
            callback.onInfo(info, warning == null ? "" : warning);
        }
    }

    private static int clampMagnitude(int value, int limit) {
        int l = Math.max(0, Math.min(100, limit));
        int a = Math.min(Math.abs(value), l);
        return value < 0 ? -a : a;
    }
}
