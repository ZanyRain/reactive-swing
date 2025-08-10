package com.thoyee.swing.app.ui;

import com.thoyee.swing.app.utils.HttpUtil;
import com.thoyee.swing.reactive.ReactiveComponent;
import com.thoyee.swing.reactive.ReactiveStore;
import com.thoyee.swing.reactive.SimpleTextDocumentListener;
import com.thoyee.swing.reactive.TaskResult;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class MainComponent extends ReactiveComponent {

    private final JLabel input_label = new JLabel("AV/BV号");
    private final JTextField input_text = new JTextField();
    private final JButton bv_btn = new JButton("获取视频信息");

    private final JLabel av_label = new JLabel("AV号");
    private final JTextField av_text = new JTextField("");
    private final JLabel bv_label = new JLabel("BV号");
    private final JTextField bv_text = new JTextField("");
    private final JLabel title_label = new JLabel("标题");
    private final JTextField title_text = new JTextField("");
    private final JLabel author_label = new JLabel("UP主");
    private final JTextField author_text = new JTextField("");
    private final JLabel author_id_label = new JLabel("个人空间");
    private final JTextField author_id_text = new JTextField("");
    private final JLabel author_pic_label = new JLabel("UP主头像");
    private final JTextField author_pic_text = new JTextField("");
    private final JLabel cover_pic_label = new JLabel("封面图");
    private final JTextField cover_pic_text = new JTextField("");
    private final JLabel description_label = new JLabel("描述");
    private final JTextArea description_text = new JTextArea("");
    private final JLabel create_label = new JLabel("上传日期");
    private final JTextField create_text = new JTextField("");
    private final JLabel play_num_label = new JLabel("播放量");
    private final JTextField play_num_text = new JTextField("");
    private final JLabel like_num_label = new JLabel("点赞量");
    private final JTextField like_num_text = new JTextField("");
    private final JLabel fav_num_label = new JLabel("收藏量");
    private final JTextField fav_num_text = new JTextField("");
    private final JLabel coin_num_label = new JLabel("投币量");
    private final JTextField coin_num_text = new JTextField("");
    private final JLabel share_num_label = new JLabel("分享量");
    private final JTextField share_num_text = new JTextField("");
    private final JLabel comment_num_label = new JLabel("评论量");
    private final JTextField comment_num_text = new JTextField("");
    private final JLabel danmaku_num_label = new JLabel("弹幕量");
    private final JTextField danmaku_num_text = new JTextField("");

    private JLabel alertLabel = new JLabel(" ");

    public MainComponent(ReactiveStore store, BiConsumer<String, Object> emits, JLabel alertLabel) {
        super(store, emits);
        this.alertLabel = alertLabel;
    }

    @Override
    protected void setup() {
        store.defineState("input_text","BV14xgtzvE1y");
        store.defineState("alert"," ");
        store.defineState("av","-");
        store.defineState("bv","-");
        store.defineState("title","-");
        store.defineState("author","-");
        store.defineState("author_id","-");
        store.defineState("author_pic","-");
        store.defineState("cover_pic","-");
        store.defineState("description","-");
        store.defineState("create","-");
        store.defineState("play_num","-");
        store.defineState("like_num","-");
        store.defineState("fav_num","-");
        store.defineState("coin_num","-");
        store.defineState("share_num","-");
        store.defineState("comment_num","-");
        store.defineState("danmaku_num","-");
        store.defineDispatch("QUERY_VIDEO", o -> {
            TaskResult<JSONObject> taskResult = new TaskResult<>();
            try {
                if (o instanceof Map params) {
                    String s = HttpUtil.doGet("https://api.bilibili.com/x/web-interface/wbi/view", params);
                    if (s != null) {
                        JSONObject jsonObject = new JSONObject(s);
                        if (jsonObject.getInt("code") == 0) {
                            taskResult.setSuccess(true);
                            taskResult.setMsg(jsonObject.getString("message"));
                            taskResult.setData(jsonObject.getJSONObject("data"));
                        }else {
                            taskResult.setSuccess(false);
                            taskResult.setMsg(jsonObject.getString("message"));
                            taskResult.setData(jsonObject);
                        }
                    }
                }
            }catch (Exception e) {
                taskResult.setSuccess(false);
                taskResult.setMsg("查询视频信息失败");
                taskResult.setErr(e);
            }
            return taskResult;
        });
    }

    @Override
    protected void created() {
        GridBagLayout gridBagLayout = new GridBagLayout();
        setLayout(gridBagLayout);
        GridBagConstraints gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.fill = GridBagConstraints.BOTH;

        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridx = 0;
        add(input_label,gridBagConstraints);

        gridBagConstraints.gridx = 1;
        input_text.setText((String) store.state("input_text").getValue());
        input_text.getDocument().addDocumentListener(new SimpleTextDocumentListener(s -> store.state("input_text").onNext(s)));
        add(input_text,gridBagConstraints);

        gridBagConstraints.gridx = 2;
        bv_btn.setVisible(true);
        bv_btn.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (store.containsState("input_text")) {
                    String inputText = (String) store.state("input_text").getValue();
                    String aid = null;
                    String bvid = null;
                    if (inputText != null && !inputText.isBlank()) {
                        if (inputText.startsWith("BV") || inputText.startsWith("bv")) {
                            bvid = inputText;
                        }else if (inputText.startsWith("AV") || inputText.startsWith("av")) {
                            inputText = inputText.substring(2);
                            if (StringUtils.isNumeric(inputText)) {
                                aid = inputText;
                            }
                        }else if (StringUtils.isNumeric(inputText)) {
                            aid = inputText;
                        }
                    }
                    if (aid != null || bvid != null) {
                        Map<String,Object> json = new HashMap<>();
                        json.put("aid",aid);
                        json.put("bvid",bvid);
                        store.dispatch("QUERY_VIDEO", json, (Consumer<List<TaskResult>>) taskResults -> {
                            if (taskResults == null || taskResults.isEmpty()) {
                                return;
                            }
                            TaskResult<JSONObject> taskResult = taskResults.getFirst();
                            if (taskResult.isSuccess() && taskResult.getData() != null) {
                                JSONObject response = taskResult.getData();
                                store.state("av").onNext(response.getLong("aid"));
                                store.state("bv").onNext(response.getString("bvid"));
                                store.state("title").onNext(response.getString("title"));
                                store.state("cover_pic").onNext(response.getString("pic"));
                                if (response.has("owner")) {
                                    JSONObject owner = response.getJSONObject("owner");
                                    if (owner != null) {
                                        store.state("author_id").onNext("https://space.bilibili.com/"+owner.getLong("mid"));
                                        store.state("author_pic").onNext(owner.getString("face"));
                                        store.state("author").onNext(owner.getString("name"));
                                    }
                                }
                                store.state("description").onNext(response.getString("desc"));
                                Date ctime = new Date(response.getLong("ctime") * 1000);
                                store.state("create").onNext(ctime.toInstant().atZone(ZoneId.systemDefault()).toString());
                                if (response.has("stat")) {
                                    JSONObject stat = response.getJSONObject("stat");
                                    store.state("play_num").onNext(stat.getLong("view"));
                                    store.state("like_num").onNext(stat.getLong("like"));
                                    store.state("fav_num").onNext(stat.getLong("favorite"));
                                    store.state("coin_num").onNext(stat.getLong("coin"));
                                    store.state("share_num").onNext(stat.getLong("share"));
                                    store.state("comment_num").onNext(stat.getLong("reply"));
                                    store.state("danmaku_num").onNext(stat.getLong("danmaku"));
                                }
                                store.state("alert").onNext("");
                            }else {
                                store.state("alert").onNext(taskResult.getMsg());
                            }
                        });
                        return;
                    }
                }
                store.state("alert").onNext("输入错误");
            }
        });
        add(bv_btn,gridBagConstraints);

        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridx = 1;
        this.alertLabel = new JLabel((String) store.state("alert").getValue());
        alertLabel.setForeground(Color.RED);
        alertLabel.setVisible(true);
        store.watch("alert", (key, behaviorSubject) -> {
            if (alertLabel != null) {
                alertLabel.setText(behaviorSubject.getValue().toString());
            }
        });
        add(alertLabel,gridBagConstraints);

        addNonEditComponent(av_label,av_text,"av",gridBagConstraints);
        addNonEditComponent(bv_label,bv_text,"bv",gridBagConstraints);
        addNonEditComponent(title_label,title_text,"title",gridBagConstraints);
        addNonEditComponent(create_label,create_text,"create",gridBagConstraints);
        addNonEditComponent(description_label,description_text,"description",gridBagConstraints);
        addNonEditComponent(cover_pic_label,cover_pic_text,"cover_pic",gridBagConstraints);
        addNonEditComponent(author_label,author_text,"author",gridBagConstraints);
        addNonEditComponent(author_id_label,author_id_text,"author_id",gridBagConstraints);
        addNonEditComponent(author_pic_label,author_pic_text,"author_pic",gridBagConstraints);
        addNonEditComponent(play_num_label,play_num_text,"play_num",gridBagConstraints);
        addNonEditComponent(comment_num_label,comment_num_text,"comment_num",gridBagConstraints);
        addNonEditComponent(danmaku_num_label,danmaku_num_text,"danmaku_num",gridBagConstraints);
        addNonEditComponent(like_num_label,like_num_text,"like_num",gridBagConstraints);
        addNonEditComponent(coin_num_label,coin_num_text,"coin_num",gridBagConstraints);
        addNonEditComponent(fav_num_label,fav_num_text,"fav_num",gridBagConstraints);
        addNonEditComponent(share_num_label,share_num_text,"share_num",gridBagConstraints);

        setVisible(true);
    }

    public MainComponent(ReactiveStore store, BiConsumer<String, Object> emits) {
        super(store, emits);
    }

    private void addNonEditComponent(JComponent label,JComponent value,String stateKey,GridBagConstraints gridBagConstraints) {
        gridBagConstraints.gridy += 1;
        gridBagConstraints.gridx = 0;
        label.setVisible(true);
        add(label,gridBagConstraints);
        gridBagConstraints.gridx = 1;
        String value1 = store.state(stateKey).getValue().toString();
        if (value instanceof JLabel) {
            ((JLabel) value).setText(value1);
        }else if (value instanceof JTextComponent) {
            ((JTextComponent) value).setText(value1);
        }
        store.watch(stateKey, (s, behaviorSubject) -> {
            if (value != null) {
                if (value instanceof JLabel) {
                    ((JLabel) value).setText(behaviorSubject.getValue().toString());
                }else if (value instanceof JTextComponent) {
                    ((JTextComponent) value).setText(behaviorSubject.getValue().toString());
                }
            }
        });
        value.setVisible(true);
        add(value,gridBagConstraints);

    }
}
