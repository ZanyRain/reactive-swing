package com.thoyee.swing.app.ui;

import com.thoyee.swing.reactive.ReactiveStore;
import org.greenrobot.eventbus.EventBus;

import javax.swing.*;
import java.awt.*;
import java.net.URL;


public class MainFrame extends JFrame {
    private final EventBus eventBus;
    public MainFrame (EventBus eventBus) {
        this.eventBus = eventBus;
        setTitle("哔哩哔哩视频信息获取");
        URL resource = this.getClass().getClassLoader().getResource("bilibili.png");
        ImageIcon imageIcon = null;
        if (resource != null) {
            imageIcon = new ImageIcon(resource);
        }
        if (imageIcon != null) {
            setIconImage(imageIcon.getImage());
        }
        setSize(521*2,712);
        BorderLayout layout = new BorderLayout();
        setLayout(layout);
        ReactiveStore store = new ReactiveStore(eventBus);
        MainComponent mainComponent = new MainComponent(store,this::mainComponentEmit);
        mainComponent.init();
        mainComponent.setBounds(0,0,521*2,712);
        mainComponent.setVisible(true);
        add(mainComponent,BorderLayout.CENTER);
        setJMenuBar(addMenuBar());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void mainComponentEmit(String s, Object o) {
    }

    private JMenuBar addMenuBar() {
        JMenuBar jMenuBar = new JMenuBar();
        JMenu jMenu = new JMenu("关于");
        JMenuItem jMenuItem = new JMenuItem("清理内存");
        jMenuItem.setEnabled(true);
        jMenuItem.addActionListener(e -> {
            Runtime runtime = Runtime.getRuntime();
            System.out.printf("清理前总内存 %d M，剩余内存 %d M\n",runtime.totalMemory()/10000000,runtime.freeMemory()/10000000);
            runtime.gc();
            System.out.printf("清理后总内存 %d M，剩余内存 %d M\n",runtime.totalMemory()/10000000,runtime.freeMemory()/10000000);
        });
        jMenu.add(jMenuItem);
        jMenuBar.add(jMenu);
        return jMenuBar;
    }
 }
