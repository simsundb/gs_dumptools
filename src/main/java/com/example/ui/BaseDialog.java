package com.example.ui;

import com.example.utils.ThemeUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * 功能窗口基类 — 继承 JFrame（而非 JDialog）。
 * JDialog 在 Windows 上使用 WS_DLGFRAME 样式，标题栏只有关闭按钮；
 * JFrame 才由系统原生提供关闭/最大化/最小化三个按钮。
 * 所有功能窗口继承此类，统一管理窗口行为和外观。
 * 子类调用 super(owner, title, iconName) 设置标题和图标。
 */
public abstract class BaseDialog extends JFrame {
    protected JFrame owner;
    protected JPanel mainContentPanel;

    public BaseDialog(JFrame owner, String title) {
        this(owner, title, null);
    }

    public BaseDialog(JFrame owner, String title, String iconName) {
        super(title);
        this.owner = owner;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        buildRootPanel();
        initUI();                      // 子类构建界面
        applyAdaptiveSize();           // ★ 自适应屏幕尺寸 + 最小尺寸
        setLocationRelativeTo(owner);
    }

    private void buildRootPanel() {
        mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setBackground(ThemeUtils.COLOR_BG);
        mainContentPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(mainContentPanel);
    }

    // ---- 自适应屏幕尺寸 ----
    private void applyAdaptiveSize() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        double scale = getAdaptiveScale();
        int width = (int) (screen.width * scale);
        int height = (int) (screen.height * scale);
        setSize(width, height);
        // 设置最小尺寸，防止用户拖拽过小导致界面错乱
        setMinimumSize(new Dimension(900, 650));
    }

    /** 自适应尺寸占屏幕比例。子类可覆盖以获得更大（或更小）的窗口。 */
    protected double getAdaptiveScale() {
        return 0.8;
    }

    protected abstract void initUI();

    @Override
    public void setVisible(boolean visible) {
        if (visible) refresh();
        super.setVisible(visible);
    }

    public void refresh() {
        // 子类可重写
    }
}
