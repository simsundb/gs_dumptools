package com.example;

import com.example.datasource.DataSourceDialog;
import com.example.core.DataSourceStore;
import com.example.ssh.SshBackupDialog;
import com.example.ssh.SshProfileStore;
import com.example.utils.SvgIconUtils;
import com.example.utils.ThemeUtils;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * GaussDB 运维工具统一启动器
 * 提供 SSH 数据库备份 和 数据源配置 两个主功能入口
 */
public class Main {
    public static void main(String[] args) {
        // 先使用 JAR 同级 CONF 中的已有配置；仅在缺失时从 JAR 释放安全默认值。
        DataSourceStore.initializeDefaultConfig();
        SshProfileStore.initializeDefaultConfig();

        // 设置 FlatLaf 现代外观
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("资源管控中心 · GaussDB数据库备份工具");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(520, 360);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);

            // 主面板使用 BorderLayout，顶部标题、中间功能卡片
            JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
            mainPanel.setBackground(new Color(245, 247, 250));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

            // ===== 顶部标题区域 =====
            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            headerPanel.setOpaque(false);

            ImageIcon logoIcon = SvgIconUtils.get("database", 36, ThemeUtils.COLOR_PRIMARY);
            JLabel logoLabel = new JLabel(logoIcon);
            headerPanel.add(logoLabel);

            JLabel titleLabel = new JLabel("数据库运维工具");
            titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 22));
            titleLabel.setForeground(new Color(44, 62, 80));
            headerPanel.add(titleLabel);

            mainPanel.add(headerPanel, BorderLayout.NORTH);

            // ===== 功能卡片区域 =====
            JPanel cardPanel = new JPanel(new GridBagLayout());
            cardPanel.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 20, 10, 20);
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1.0;

            // 卡片一：SSH 数据库备份
            JPanel backupCard = createFeatureCard(
                    "backup",
                    "SSH 数据库备份",
                    "通过 SSH 远程备份 GaussDB，支持库级/模式级/表级导出",
                    e -> new SshBackupDialog(frame).setVisible(true)
            );
            gbc.gridy = 0;
            cardPanel.add(backupCard, gbc);

            // 卡片二：数据源配置
            JPanel dsCard = createFeatureCard(
                    "shujuyuanpeizhi",
                    "数据源配置",
                    "管理 GaussDB 数据源连接信息",
                    e -> new DataSourceDialog(frame).setVisible(true)
            );
            gbc.gridy = 1;
            cardPanel.add(dsCard, gbc);

            mainPanel.add(cardPanel, BorderLayout.CENTER);
            frame.add(mainPanel);
            frame.setVisible(true);
        });
    }

    /**
     * 创建一个功能卡片面板
     *
     * @param iconName    SVG 图标名称（不含 .svg）
     * @param title       功能标题
     * @param description 功能描述
     * @param action      点击时的动作
     * @return 卡片 JPanel
     */
    private static JPanel createFeatureCard(String iconName, String title, String description, java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 226), 1, true),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // 左侧图标
        ImageIcon icon = SvgIconUtils.get(iconName, 42, ThemeUtils.COLOR_PRIMARY);
        JLabel iconLabel = new JLabel(icon);
        card.add(iconLabel, BorderLayout.WEST);

        // 中间文字
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(titleLabel);

        textPanel.add(Box.createVerticalStrut(5));

        JLabel descLabel = new JLabel("<html><body style='width: 280px'>" + description + "</body></html>");
        descLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        descLabel.setForeground(new Color(127, 140, 153));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(descLabel);

        card.add(textPanel, BorderLayout.CENTER);

        // 右侧箭头图标（可选）
        ImageIcon arrowIcon = SvgIconUtils.get("bijiao", 20, new Color(180, 190, 200));
        JLabel arrowLabel = new JLabel(arrowIcon);
        card.add(arrowLabel, BorderLayout.EAST);

        // 鼠标悬停效果
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(235, 245, 255));
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeUtils.COLOR_PRIMARY, 1, true),
                        BorderFactory.createEmptyBorder(15, 20, 15, 20)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(210, 218, 226), 1, true),
                        BorderFactory.createEmptyBorder(15, 20, 15, 20)
                ));
            }
        });

        // 点击事件
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(null);
            }
        });

        return card;
    }
}
