package com.magbot.climb;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.magbot.climb.ble.BleLink;
import com.magbot.climb.control.Direction;
import com.magbot.climb.control.DriveCommand;
import com.magbot.climb.protocol.Protocol;
import com.magbot.climb.ui.DpadView;

/**
 * 纯 Android 遥控界面。无网络、无存储、无 WebView；所有数据只在进程内使用。
 */
public final class MainActivity extends Activity implements BleLink.Callback {

    private static final int REQ_PERMISSIONS = 1001;
    private static final int REQ_ENABLE_BT = 1002;

    private static final int C_BG = Color.parseColor("#000000");
    private static final int C_SURFACE = Color.parseColor("#383838");
    private static final int C_SURFACE_2 = Color.parseColor("#3C3C3C");
    private static final int C_TEXT = Color.parseColor("#F5F5F5");
    private static final int C_DIM = Color.parseColor("#B8B8B8");
    private static final int C_MUTE = Color.parseColor("#949494");
    private static final int C_ACCENT = Color.parseColor("#FFFFFF");
    private static final int C_ON_ACCENT = Color.parseColor("#0E0E0E");
    private static final int C_DANGER = Color.parseColor("#FF7272");
    private static final int C_WARN = Color.parseColor("#FFC66D");

    private BleLink link;
    private TextView tvStatus;
    private TextView tvInfo;
    private TextView tvMessage;
    private TextView tvLeft;
    private TextView tvRight;
    private TextView tvBattery;
    private TextView tvFlags;
    private TextView tvDiag;
    private TextView tvFooter;
    private Button btnConnect;
    private Button btnClearFault;
    private Button[] speedButtons;
    private int speedLevel = 100;
    private String configSummary = "双路差速 · 等待参数";

    private static final class PressState {
        Drawable background;
        ColorStateList textColors;
    }

    private final Runnable restoreClearFaultLabel = new Runnable() {
        @Override
        public void run() {
            if (btnClearFault != null) btnClearFault.setText("清故障");
        }
    };

    private final Handler diagHandler = new Handler(Looper.getMainLooper());
    private final Runnable diagTick = new Runnable() {
        @Override
        public void run() {
            updateDiagnostics();
            diagHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.app_name);
        link = new BleLink(this, this);
        setContentView(buildUi());
        onStatus(BleLink.Status.IDLE, "");
        diagHandler.post(diagTick);
    }

    private View buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(C_BG);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(C_BG);
        int pad = dp(16);
        root.setPadding(pad, dp(20), pad, dp(20));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Android 15+/17 强制边到边显示；主动吸收状态栏高度，避免内容被遮挡。
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public android.view.WindowInsets onApplyWindowInsets(View v, android.view.WindowInsets insets) {
                int top = insets.getSystemWindowInsetTop();
                root.setPadding(pad, top + dp(20), pad, dp(20));
                return insets.consumeSystemWindowInsets();
            }
        });

        // 顶部：标题 + 状态胶囊
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header, matchWrap());

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        header.addView(titleBox, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = text("磁吸爬壁车 · 双路差速", 21, C_TEXT, true);
        titleBox.addView(title);
        tvInfo = text("读取设备信息中…", 12, C_MUTE, false);
        tvInfo.setMaxLines(2);
        titleBox.addView(tvInfo, wrapWithTop(4));

        tvStatus = text("未连接", 12.5f, C_DIM, true);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setBackground(rounded(C_SURFACE_2, 48));
        tvStatus.setPadding(dp(14), dp(6), dp(14), dp(6));
        header.addView(tvStatus, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tvMessage = text("", 12, C_DANGER, false);
        tvMessage.setMinHeight(dp(18));
        root.addView(tvMessage, wrapWithTop(10));

        // 三个读数
        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.HORIZONTAL);
        metrics.setWeightSum(3);
        root.addView(metrics, wrapWithTop(14));

        tvLeft = metric(metrics, "左轮", "--");
        tvRight = metric(metrics, "右轮", "--");
        tvBattery = metric(metrics, "电池", "--");

        // 状态灯文字
        tvFlags = text("运行 ○ 编码器 ○ ToF ○ 摄像头 ○ IMU ○ 堵转 ○ 超时 ○ 急停 ○", 11f, C_MUTE, false);
        tvFlags.setGravity(Gravity.CENTER);
        root.addView(tvFlags, wrapWithTop(12));

        tvDiag = text("链路诊断：等待连接", 10.5f, C_MUTE, false);
        tvDiag.setGravity(Gravity.CENTER);
        tvDiag.setLineSpacing(0, 1.18f);
        root.addView(tvDiag, wrapWithTop(8));

        // 中央九宫格控制区
        DpadView dpad = new DpadView(this);
        dpad.setListener(new DpadView.Listener() {
            @Override
            public void onDirection(Direction direction) {
                if (direction == Direction.NONE) return;
                haptic(dpad);
                DriveCommand cmd = commandFor(direction, speedLevel);
                link.setDrive(cmd);
            }

            @Override
            public void onRelease() {
                link.release();
            }

            @Override
            public void onEmergencyStop() {
                haptic(dpad);
                link.estop();
                Toast.makeText(MainActivity.this, "急停已锁存，请点“清故障”解除", Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(dpad, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(360)));

        // 速度档位（可选功能，不影响基础四向）
        LinearLayout speeds = new LinearLayout(this);
        speeds.setOrientation(LinearLayout.HORIZONTAL);
        speeds.setGravity(Gravity.CENTER);
        root.addView(speeds, wrapWithTop(8));
        final int[] levels = {40, 70, 100};
        final String[] names = {"低速", "中速", "高速"};
        speedButtons = new Button[3];
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Button b = smallButton(names[i]);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    speedLevel = levels[idx];
                    refreshSpeedButtons();
                }
            });
            applyPressFeedback(b);
            speeds.addView(b, new LinearLayout.LayoutParams(dp(92), dp(42)));
            speedButtons[i] = b;
        }
        refreshSpeedButtons();

        // 连接与清故障
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(actions, wrapWithTop(12));

        btnConnect = actionButton("连接蓝牙");
        applyPressFeedback(btnConnect);
        btnConnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onConnectClicked();
            }
        });
        actions.addView(btnConnect, new LinearLayout.LayoutParams(0, dp(48), 1f));

        btnClearFault = actionButton("清故障");
        applyPressFeedback(btnClearFault);
        btnClearFault.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                haptic(v);
                if (!link.isConnected()) {
                    showNotConnectedDialog();
                    return;
                }
                showConfirmClearFaultDialog();
            }
        });
        actions.addView(btnClearFault, new LinearLayout.LayoutParams(0, dp(48), 1f));

        tvFooter = text(configSummary + " · 等待连接", 11, C_MUTE, false);
        tvFooter.setGravity(Gravity.CENTER);
        root.addView(tvFooter, wrapWithTop(14));

        return scroll;
    }

    private DriveCommand commandFor(Direction direction, int speed) {
        switch (direction) {
            case FORWARD:
                return DriveCommand.forward(speed);
            case BACK:
                return DriveCommand.back(speed);
            case LEFT:
                return DriveCommand.left(speed);      // 原地左转
            case RIGHT:
                return DriveCommand.right(speed);     // 原地右转
            case FORWARD_LEFT:
                return DriveCommand.forwardLeft(speed);
            case FORWARD_RIGHT:
                return DriveCommand.forwardRight(speed);
            case BACK_LEFT:
                return DriveCommand.backLeft(speed);
            case BACK_RIGHT:
                return DriveCommand.backRight(speed);
            default:
                return DriveCommand.stop();
        }
    }

    private void onConnectClicked() {
        if (link.isConnected()) {
            link.disconnect();
            return;
        }
        if (!BleLink.hasPermissions(this)) {
            if (Build.VERSION.SDK_INT >= 31) {
                requestPermissions(new String[]{
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_CONNECT
                }, REQ_PERMISSIONS);
            } else {
                requestPermissions(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }, REQ_PERMISSIONS);
            }
            return;
        }
        if (!BleLink.isBluetoothReady(this)) {
            try {
                startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), REQ_ENABLE_BT);
            } catch (Exception e) {
                tvMessage.setText("无法请求开启蓝牙，请在系统设置中手动开启");
            }
            return;
        }
        link.connect();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_PERMISSIONS) return;
        boolean granted = grantResults.length > 0;
        for (int r : grantResults) {
            if (r != android.content.pm.PackageManager.PERMISSION_GRANTED) granted = false;
        }
        if (granted) {
            if (!BleLink.isBluetoothReady(this)) {
                tvMessage.setText("权限已授予，请开启手机蓝牙（Android 11 及以下还需开启定位服务）");
                return;
            }
            link.connect();
        } else {
            tvMessage.setText("蓝牙权限被拒绝，无法扫描开发板");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_ENABLE_BT) {
            if (resultCode == RESULT_OK && BleLink.isBluetoothReady(this)) {
                link.connect();
            } else {
                tvMessage.setText("蓝牙未开启，无法连接开发板");
            }
        }
    }

    /* ---------------- BleLink.Callback ---------------- */

    @Override
    public void onStatus(BleLink.Status status, String message) {
        switch (status) {
            case SCANNING:
                tvStatus.setText("搜索中…");
                tvStatus.setBackground(rounded(C_SURFACE_2, 48));
                break;
            case CONNECTING:
                tvStatus.setText("连接中…");
                tvStatus.setBackground(rounded(C_SURFACE_2, 48));
                break;
            case CONNECTED:
                tvStatus.setText("已连接");
                tvStatus.setBackground(rounded(C_ACCENT, 48));
                tvStatus.setTextColor(C_ON_ACCENT);
                break;
            case ERROR:
                tvStatus.setText("出错");
                tvStatus.setBackground(rounded(C_DANGER, 48));
                tvStatus.setTextColor(C_ON_ACCENT);
                break;
            default:
                tvStatus.setText("未连接");
                tvStatus.setBackground(rounded(C_SURFACE_2, 48));
                tvStatus.setTextColor(C_DIM);
                break;
        }
        if (!TextUtils.isEmpty(message)) {
            tvMessage.setText(message);
        }
        btnConnect.setText(status == BleLink.Status.CONNECTED ? "断开蓝牙" : "连接蓝牙");
        // 清故障按钮保持可点：未连接时点击会明确提示原因，避免“点了没反应”。
    }

    @Override
    public void onInfo(Protocol.Info info, String warning) {
        if (info == null) {
            tvInfo.setText("设备信息不可读 · 按协议 v1 兼容模式运行");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("固件 ").append(info.fw)
                .append(" · 轮径 ").append(info.wheelDia).append("mm")
                .append(" · CPR ").append(info.cpr)
                .append(" · 协议 v").append(info.protoVer);
        if (info.ina219) sb.append(" · INA219");
        tvInfo.setText(sb.toString());
        if (!TextUtils.isEmpty(warning)) tvMessage.setText(warning);
    }

    @Override
    public void onConfig(Protocol.Config config, String warning) {
        if (config == null) {
            configSummary = "A103 参数不可读";
        } else {
            configSummary = String.format("双路差速 · %drpm/%drpm·%d%% Kp%.1f Ki%.1f",
                    config.maxRpm, config.accRpm, config.pwmCap, config.kp, config.ki);
        }
        tvFooter.setText(configSummary);
        if (!TextUtils.isEmpty(warning)) tvMessage.setText(warning);
    }

    @Override
    public void onTelemetry(Protocol.Telemetry t) {
        double wheel = link.getInfo() == null ? 62 : link.getInfo().wheelDia;
        double left = Protocol.rpmToCmS(t.rpmL, wheel);
        double right = Protocol.rpmToCmS(t.rpmR, wheel);
        tvLeft.setText(String.format("%.1f cm/s", left));
        tvRight.setText(String.format("%.1f cm/s", right));
        tvBattery.setText(String.format("%.2f V%s", t.vbat, t.lowbat ? " 低压" : ""));
        tvFlags.setText(flag("运行", t.running) + flag("编码器", t.encOk)
                + flag("ToF", t.tofOk) + flag("摄像头", t.camOk) + flag("IMU", t.imuOk)
                + flag("堵转", t.stall) + flag("超时", t.linkLost)
                + flag("急停", t.estop));
        tvFooter.setText(configSummary + " · seq " + t.seq);
    }

    private void updateDiagnostics() {
        if (tvDiag == null || link == null) return;
        BleLink.Diagnostics d = link.getDiagnostics();
        StringBuilder sb = new StringBuilder();
        sb.append("链路诊断：").append(d.stage).append("\n");
        sb.append("服务").append(mark(d.serviceFound))
                .append(" A101").append(mark(d.ctrlFound))
                .append(" 通知").append(mark(d.notifyEnabled))
                .append(" A104").append(mark(d.infoRead))
                .append(" A103").append(mark(d.configRead)).append("\n");
        sb.append("遥测 ").append(d.telemetryFrames).append(" 帧");
        if (d.telemetryAgeMs >= 0) sb.append(" · ").append(d.telemetryAgeMs).append("ms 前");
        sb.append(" · 丢帧 ").append(d.telemetryGaps)
                .append(" · CRC错 ").append(d.telemetryCrcErrors).append("\n");
        sb.append("控制写 ").append(d.ctrlWriteAttempts)
                .append(" · GATT接受 ").append(d.ctrlWriteAccepted)
                .append(" · 忙 ").append(d.ctrlWriteBusy)
                .append(" · 回调 ").append(d.ctrlWriteCallbacks);
        if (d.ctrlWriteFailures > 0) sb.append(" · 失败 ").append(d.ctrlWriteFailures);
        if (d.lastCtrlMode >= 0) {
            sb.append("\n末帧 mode=").append(d.lastCtrlMode)
                    .append(" thr=").append(d.lastCtrlThrottle)
                    .append(" steer=").append(d.lastCtrlSteer);
        }
        if (d.lastTelemetryLinkLost) sb.append("\n固件报 linkLost=1：A101 帧可能未到达或未被接受");
        if (d.lastTelemetryEstop) sb.append("\n固件报 estop=1：请清故障");
        if (!TextUtils.isEmpty(d.lastError)) sb.append("\n诊断错误：").append(d.lastError);
        tvDiag.setText(sb.toString());

        int color = C_MUTE;
        if (link.isConnected()) {
            if (d.telemetryFrames == 0) {
                color = C_WARN;
            } else if (d.ctrlWriteAttempts > 0 && d.ctrlWriteAccepted == 0) {
                color = C_DANGER;
            } else if (d.lastTelemetryLinkLost) {
                color = C_WARN;
            } else {
                color = C_TEXT;
            }
        }
        tvDiag.setTextColor(color);
    }

    private String mark(boolean ok) {
        return ok ? "✓" : "○";
    }

    private String flag(String name, boolean on) {
        return " " + name + (on ? " ●" : " ○");
    }

    private void refreshSpeedButtons() {
        for (int i = 0; i < speedButtons.length; i++) {
            int level = i == 0 ? 40 : (i == 1 ? 70 : 100);
            boolean on = level == speedLevel;
            speedButtons[i].setBackground(rounded(on ? C_ACCENT : C_SURFACE_2, 48));
            speedButtons[i].setTextColor(on ? C_ON_ACCENT : C_DIM);
        }
    }

    @Override
    protected void onPause() {
        // 小米 HyperOS 会快速把退到后台的 App 冻结；离开前台前先发停车帧，防止小车失控。
        if (link != null) link.release();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        diagHandler.removeCallbacks(diagTick);
        if (link != null) link.destroy();
        super.onDestroy();
    }

    /* ---------------- UI 辅助 ---------------- */

    private TextView metric(LinearLayout parent, String label, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(C_SURFACE, 24));
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(0, 0, dp(8), 0);
        parent.addView(card, lp);

        card.addView(text(label, 11, C_MUTE, false));
        TextView v = text(value, 16, C_TEXT, true);
        v.setMaxLines(1);
        card.addView(v, wrapWithTop(5));
        return v;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(size);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        return tv;
    }

    private Button actionButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setBackground(rounded(C_SURFACE_2, 48));
        b.setTextColor(C_TEXT);
        return b;
    }

    private Button smallButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(12);
        b.setAllCaps(false);
        b.setPadding(0, 0, 0, 0);
        return b;
    }

    private void showNotConnectedDialog() {
        final AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("尚未连接蓝牙")
                .setMessage("请先点击“连接蓝牙”，连接成功后再清除故障。")
                .setPositiveButton("知道了", null)
                .create();
        attachDialogButtonFeedback(dialog);
        dialog.show();
    }

    private void showConfirmClearFaultDialog() {
        final AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("确认清除故障？")
                .setMessage("清除故障会解除急停锁存并允许重新控制。请确认小车周围无人、轮子未受阻，再继续。")
                .setNegativeButton("取消", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        tvMessage.setText("已取消清故障");
                        Toast.makeText(MainActivity.this, "已取消清故障", Toast.LENGTH_SHORT).show();
                    }
                })
                .setPositiveButton("确认清除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        haptic(btnClearFault);
                        link.clearFault();
                        tvMessage.setText("故障已清除，可继续控制");
                        Toast.makeText(MainActivity.this, "故障已清除，可继续控制", Toast.LENGTH_SHORT).show();
                        btnClearFault.removeCallbacks(restoreClearFaultLabel);
                        btnClearFault.setText("已清除 ✓");
                        btnClearFault.postDelayed(restoreClearFaultLabel, 1500);
                    }
                })
                .create();
        attachDialogButtonFeedback(dialog);
        dialog.show();
    }

    private void attachDialogButtonFeedback(final AlertDialog dialog) {
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                Button negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
                if (positive != null) applyPressFeedback(positive);
                if (negative != null) applyPressFeedback(negative);
            }
        });
    }

    /** 统一触感反馈：遵循系统“触摸反馈”设置，不额外申请 VIBRATE 权限。 */
    private void haptic(View v) {
        if (v != null) {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        }
    }

    /** 按钮按下时变白 + 文字转黑 + 轻震动，抬起后恢复原样式。 */
    private void applyPressFeedback(final Button b) {
        b.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    PressState state = new PressState();
                    state.background = v.getBackground();
                    state.textColors = ((Button) v).getTextColors();
                    v.setTag(state);
                    v.setBackground(rounded(C_ACCENT, 48));
                    ((Button) v).setTextColor(C_ON_ACCENT);
                    haptic(v);
                    return false;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    Object base = v.getTag();
                    if (base instanceof PressState) {
                        PressState state = (PressState) base;
                        v.setBackground(state.background);
                        ((Button) v).setTextColor(state.textColors);
                    }
                    return false;
                }
                return false;
            }
        });
    }

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams wrapWithTop(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(topDp), 0, 0);
        return lp;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
