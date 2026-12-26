package org.telegram.ui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * A fully local preview of RuGram. It never initializes a Telegram/Gramsrv session
 * and all messages disappear when this activity is closed.
 */
public class RuGramDemoActivity extends Activity {
    private static final int BG = Color.rgb(245, 247, 250);
    private static final int TEXT = Color.rgb(28, 36, 46);
    private static final int MUTED = Color.rgb(122, 132, 145);
    private static final int BLUE = Color.rgb(40, 132, 220);

    private final List<DemoContact> contacts = new ArrayList<>();
    private LinearLayout root;
    private DemoContact activeChat;
    private boolean contactsTab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        seedDemoData();
        renderList(false);
    }

    private void seedDemoData() {
        DemoContact elena = new DemoContact("Елена", "Была недавно", "Привет! Как тебе RuGram?", "12:42", 0xffe6a4b8);
        elena.messages.add(new DemoMessage("Привет! Как тебе RuGram?", false));
        elena.messages.add(new DemoMessage("Пока осматриваюсь. Здесь будет мой мессенджер 🙂", true));
        elena.messages.add(new DemoMessage("Здорово! Это демонстрационный чат.", false));
        contacts.add(elena);

        DemoContact alex = new DemoContact("Алексей", "в сети", "Отправил тебе файл", "11:18", 0xff78a9d5);
        alex.messages.add(new DemoMessage("Привет, проверяю тестовый чат.", false));
        alex.messages.add(new DemoMessage("Сообщения здесь только демонстрационные.", true));
        contacts.add(alex);

        DemoContact news = new DemoContact("RuGram", "официальный канал", "Добро пожаловать!", "Вчера", 0xff7b8fe8);
        news.messages.add(new DemoMessage("Добро пожаловать в RuGram!", false));
        news.messages.add(new DemoMessage("Это локальный предпросмотр интерфейса. Сервер не используется.", false));
        contacts.add(news);

        contacts.add(new DemoContact("Мария", "была недавно", "Увидимся позже", "Пн", 0xff79b7a4));
    }

    private void renderList(boolean showContacts) {
        activeChat = null;
        contactsTab = showContacts;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        setContentView(root);

        root.addView(topBar("RuGram", false), new LinearLayout.LayoutParams(-1, dp(58)));
        root.addView(banner(), new LinearLayout.LayoutParams(-1, -2));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setPadding(dp(16), dp(8), dp(16), dp(8));
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.addView(tab("Чаты", !showContacts, () -> renderList(false)), new LinearLayout.LayoutParams(0, dp(42), 1));
        tabs.addView(tab("Контакты", showContacts, () -> renderList(true)), new LinearLayout.LayoutParams(0, dp(42), 1));
        root.addView(tabs);

        ScrollView scroll = new ScrollView(this);
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, dp(4), 0, dp(24));
        for (DemoContact contact : contacts) {
            if (!showContacts || !contact.name.equals("RuGram")) {
                rows.addView(contactRow(contact, showContacts), new LinearLayout.LayoutParams(-1, dp(76)));
            }
        }
        scroll.addView(rows);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private void openChat(DemoContact contact) {
        activeChat = contact;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        setContentView(root);
        root.addView(topBar(contact.name, true), new LinearLayout.LayoutParams(-1, dp(58)));
        root.addView(banner(), new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        LinearLayout messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(dp(12), dp(12), dp(12), dp(18));
        for (DemoMessage message : contact.messages) {
            addMessageBubble(messages, message);
        }
        scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout composer = new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(dp(10), dp(8), dp(10), dp(8));
        composer.setBackgroundColor(Color.WHITE);
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(15);
        input.setTextColor(TEXT);
        input.setHint("Сообщение");
        input.setBackground(roundRect(Color.rgb(244, 246, 249), dp(22)));
        input.setPadding(dp(14), 0, dp(14), 0);
        composer.addView(input, new LinearLayout.LayoutParams(0, dp(44), 1));
        TextView send = text("➤", 20, Color.WHITE, true);
        send.setGravity(Gravity.CENTER);
        send.setBackground(roundRect(BLUE, dp(22)));
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(dp(44), dp(44));
        sendParams.leftMargin = dp(8);
        composer.addView(send, sendParams);
        send.setOnClickListener(v -> {
            String value = input.getText().toString().trim();
            if (value.isEmpty()) return;
            contact.messages.add(new DemoMessage(value, true));
            openChat(contact);
        });
        root.addView(composer, new LinearLayout.LayoutParams(-1, dp(60)));
    }

    private void addMessageBubble(LinearLayout parent, DemoMessage message) {
        FrameLayout line = new FrameLayout(this);
        TextView bubble = text(message.text, 15, message.outgoing ? Color.WHITE : TEXT, false);
        bubble.setPadding(dp(13), dp(9), dp(13), dp(9));
        bubble.setMaxWidth(dp(290));
        bubble.setBackground(roundRect(message.outgoing ? BLUE : Color.WHITE, dp(16)));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2,
                message.outgoing ? Gravity.RIGHT : Gravity.LEFT);
        params.bottomMargin = dp(7);
        line.addView(bubble, params);
        parent.addView(line, new LinearLayout.LayoutParams(-1, -2));
    }

    private View contactRow(DemoContact contact, boolean showStatus) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(8), dp(16), dp(8));

        TextView avatar = text(contact.name.substring(0, 1), 21, Color.WHITE, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(roundRect(contact.color, dp(28)));
        row.addView(avatar, new LinearLayout.LayoutParams(dp(52), dp(52)));

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(12), 0, 0, 0);
        TextView name = text(contact.name, 16, TEXT, true);
        TextView sub = text(showStatus ? contact.status : contact.preview, 13, MUTED, false);
        details.addView(name);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(4);
        details.addView(sub, subParams);
        row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        if (!showStatus) {
            row.addView(text(contact.time, 11, MUTED, false));
        }
        row.setOnClickListener(v -> openChat(contact));
        return row;
    }

    private LinearLayout topBar(String title, boolean back) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(16), 0, dp(16), 0);
        bar.setBackgroundColor(Color.WHITE);
        if (back) {
            TextView arrow = text("‹", 32, BLUE, false);
            arrow.setGravity(Gravity.CENTER);
            bar.addView(arrow, new LinearLayout.LayoutParams(dp(36), -1));
            arrow.setOnClickListener(v -> renderList(false));
        }
        TextView label = text(title, 20, TEXT, true);
        bar.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        if (back) bar.addView(text("демо", 12, MUTED, false));
        return bar;
    }

    private View banner() {
        TextView label = text("ДЕМО-РЕЖИМ  ·  сообщения не отправляются на сервер", 11, MUTED, true);
        label.setGravity(Gravity.CENTER);
        label.setPadding(dp(8), dp(7), dp(8), dp(7));
        label.setBackgroundColor(Color.rgb(235, 240, 247));
        return label;
    }

    private View tab(String label, boolean selected, Runnable action) {
        TextView view = text(label, 14, selected ? Color.WHITE : BLUE, true);
        view.setGravity(Gravity.CENTER);
        view.setBackground(roundRect(selected ? BLUE : Color.WHITE, dp(18)));
        view.setOnClickListener(v -> action.run());
        return view;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable roundRect(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onBackPressed() {
        if (activeChat != null) {
            renderList(false);
        } else {
            super.onBackPressed();
        }
    }

    private static class DemoContact {
        final String name;
        final String status;
        final String preview;
        final String time;
        final int color;
        final List<DemoMessage> messages = new ArrayList<>();
        DemoContact(String name, String status, String preview, String time, int color) {
            this.name = name;
            this.status = status;
            this.preview = preview;
            this.time = time;
            this.color = color;
        }
    }

    private static class DemoMessage {
        final String text;
        final boolean outgoing;
        DemoMessage(String text, boolean outgoing) {
            this.text = text;
            this.outgoing = outgoing;
        }
    }
}
